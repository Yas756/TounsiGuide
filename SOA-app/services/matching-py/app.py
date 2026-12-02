from __future__ import annotations

import logging
import os
import re
import time
import unicodedata
from contextlib import asynccontextmanager
from typing import Any, Literal

from fastapi import FastAPI, Request, Response
from prometheus_client import CONTENT_TYPE_LATEST, Counter, Histogram, generate_latest
from pydantic import BaseModel, Field

logger = logging.getLogger("matching-service")


def _normalize(value: str | None) -> str:
    if not value:
        return ""
    decomposed = unicodedata.normalize("NFKD", value)
    ascii_folded = "".join(ch for ch in decomposed if not unicodedata.combining(ch))
    return re.sub(r"\s+", " ", ascii_folded.lower()).strip()


def _contains_term(haystack_norm: str, term: str) -> bool:
    term_norm = _normalize(term)
    if len(term_norm) < 2:
        return False
    pattern = r"(?<![a-z0-9])" + re.escape(term_norm) + r"(?![a-z0-9])"
    return re.search(pattern, haystack_norm) is not None


def _token_similarity(text_a: str, text_b: str) -> float:
    tokens_a = {t for t in re.findall(r"[a-z0-9]{2,}", _normalize(text_a))}
    tokens_b = {t for t in re.findall(r"[a-z0-9]{2,}", _normalize(text_b))}
    if not tokens_a or not tokens_b:
        return 0.0
    overlap = len(tokens_a & tokens_b)
    return overlap / len(tokens_b)


class PostInfo(BaseModel):
    id: int = 0
    text: str = ""
    authorId: str = ""
    authorName: str | None = None
    createdAt: str | None = None
    claimedLocationId: int | None = None
    imageUrls: list[str] = Field(default_factory=list)
    metadata: dict[str, str] = Field(default_factory=dict)


class CommentInfo(BaseModel):
    id: int
    text: str = ""
    authorId: str = ""
    authorName: str | None = None
    createdAt: str | None = None


class EvidenceInfo(BaseModel):
    type: str
    direction: str
    weight: int = 0
    commentId: int | None = None
    note: str | None = None


class AssociationInfo(BaseModel):
    id: int
    locationId: int
    origin: str
    status: str
    score: int = 0
    evidence: list[EvidenceInfo] = Field(default_factory=list)


class CandidateLocation(BaseModel):
    id: int
    name: str
    aliases: list[str] = Field(default_factory=list)
    city: str | None = None
    latitude: float | None = None
    longitude: float | None = None
    category: str | None = None


class AnalysisRequest(BaseModel):
    post: PostInfo
    comments: list[CommentInfo] = Field(default_factory=list)
    associations: list[AssociationInfo] = Field(default_factory=list)
    candidateLocations: list[CandidateLocation] = Field(default_factory=list)
    previousAssociations: list[dict[str, Any]] = Field(default_factory=list)
    businessPages: list[dict[str, Any]] = Field(default_factory=list)
    trigger: str = "POST_CHANGED"


class FoundMention(BaseModel):
    text: str
    commentId: int | None = None
    type: Literal["TEXT_MENTION", "PAGE_MENTION"] = "TEXT_MENTION"


class LocationVerdict(BaseModel):
    locationId: int
    supportScore: int
    opposeScore: int
    mentions: list[FoundMention] = Field(default_factory=list)
    reasoning: str


class AnalysisResult(BaseModel):
    provider: str
    providerVersion: str
    verdicts: list[LocationVerdict]
    reasoning: str


@asynccontextmanager
async def lifespan(_app: FastAPI):
    eureka_enabled = os.getenv("EUREKA_ENABLED", "false").lower() == "true"
    eureka_client = None
    if eureka_enabled:
        import py_eureka_client.eureka_client as ec

        eureka_url = os.getenv("EUREKA_URL", "http://localhost:8761/eureka")
        port = int(os.getenv("PORT", "8090"))
        instance_host = os.getenv("EUREKA_INSTANCE_HOST", "matching")
        try:
            await ec.init_async(
                eureka_server=eureka_url,
                app_name="matching-service",
                instance_host=instance_host,
                instance_port=port,
            )
            eureka_client = ec
            logger.info("Registered matching-service with Eureka at %s", eureka_url)
        except Exception as exc:  # pragma: no cover - network dependent
            logger.warning("Failed to register with Eureka (%s): %s", eureka_url, exc)
    yield
    if eureka_client is not None:
        try:
            await eureka_client.stop_async()
        except Exception:  # pragma: no cover
            pass


app = FastAPI(
    title="TounsiGuide Matching Service",
    description="Python FastAPI text-similarity analyzer for post-to-location associations.",
    version="1.0.0",
    lifespan=lifespan,
)


# Prometheus metrics. Prometheus discovers this service through Eureka and scrapes the same
# path as the Spring services, so the metrics are served on /actuator/prometheus.
HTTP_REQUESTS = Counter(
    "matching_http_requests_total", "HTTP requests handled by matching-service", ["method", "path", "status"]
)
HTTP_LATENCY = Histogram(
    "matching_http_request_duration_seconds", "HTTP request latency of matching-service", ["method", "path"]
)


@app.middleware("http")
async def record_metrics(request: Request, call_next):
    start = time.perf_counter()
    response = await call_next(request)
    route = request.scope.get("route")
    path = getattr(route, "path", "unmatched")
    HTTP_LATENCY.labels(request.method, path).observe(time.perf_counter() - start)
    HTTP_REQUESTS.labels(request.method, path, str(response.status_code)).inc()
    return response


@app.get("/actuator/prometheus", include_in_schema=False)
def prometheus_metrics() -> Response:
    return Response(generate_latest(), media_type=CONTENT_TYPE_LATEST)


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "UP", "service": "matching-service"}


@app.post("/api/v1/analyze", response_model=AnalysisResult)
def analyze(request: AnalysisRequest) -> AnalysisResult:
    post_norm = _normalize(request.post.text)
    comment_norms = [(c.id, c.text, _normalize(c.text)) for c in request.comments]
    assoc_by_loc = {a.locationId: a for a in request.associations}

    mentions_by_loc: dict[int, list[FoundMention]] = {}
    sim_by_loc: dict[int, float] = {}

    for cand in request.candidateLocations:
        terms = [cand.name, *cand.aliases]
        found: list[FoundMention] = []
        matched_in_post = next((t for t in terms if _contains_term(post_norm, t)), None)
        if matched_in_post:
            found.append(FoundMention(text=matched_in_post, commentId=None, type="TEXT_MENTION"))
        for cid, _raw, c_norm in comment_norms:
            matched_c = next((t for t in terms if _contains_term(c_norm, t)), None)
            if matched_c:
                found.append(FoundMention(text=matched_c, commentId=cid, type="TEXT_MENTION"))
        mentions_by_loc[cand.id] = found
        all_text = " ".join([request.post.text, *(c.text for c in request.comments)])
        sim_by_loc[cand.id] = max((_token_similarity(all_text, t) for t in terms), default=0.0)

    verdicts: list[LocationVerdict] = []
    for cand in request.candidateLocations:
        assoc = assoc_by_loc.get(cand.id)
        found = mentions_by_loc.get(cand.id, [])
        similarity = sim_by_loc.get(cand.id, 0.0)

        support = 0
        oppose = 0
        if assoc:
            for ev in assoc.evidence:
                if ev.type in ("TEXT_MENTION", "COMPETING_CLAIM"):
                    continue
                if ev.direction == "SUPPORT":
                    support += ev.weight
                else:
                    oppose += ev.weight

        if request.post.claimedLocationId == cand.id and support == 0:
            support += 10
        support += len(found) * 2 + round(similarity * 4)

        other_signals = sum(
            len(mentions_by_loc[other.id])
            for other in request.candidateLocations
            if other.id != cand.id
        )
        oppose += other_signals * 2

        is_author = assoc is not None and assoc.origin == "AUTHOR"
        prior = 0 if is_author else 2
        total = support + oppose + prior
        support_score = 0 if total == 0 else max(0, min(100, round(support * 100 / total)))
        oppose_score = 0 if total == 0 else max(0, min(100, 100 - support_score))

        reasoning = (
            f"{cand.name}: {len(found)} mention(s), similarité {similarity:.0%}, "
            f"score={support_score}/100."
        )
        verdicts.append(
            LocationVerdict(
                locationId=cand.id,
                supportScore=support_score,
                opposeScore=oppose_score,
                mentions=found,
                reasoning=reasoning,
            )
        )

    summary = (
        f"Analyse Python ({len(verdicts)} lieu(x) évalué(s) pour la publication {request.post.id})."
        if verdicts
        else f"Aucun lieu candidat à évaluer pour la publication {request.post.id}."
    )
    return AnalysisResult(
        provider="remote",
        providerVersion="matching-py-1.0",
        verdicts=verdicts,
        reasoning=summary,
    )
