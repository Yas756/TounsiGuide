from fastapi.testclient import TestClient

from app import app

client = TestClient(app)


def test_health():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "UP"


def test_analyze_matches_name_and_alias_with_accents():
    payload = {
        "post": {
            "id": 10,
            "text": "Super cafe a Sidi Bou Said aujourd'hui !",
            "authorId": "user-1",
            "claimedLocationId": 7,
        },
        "comments": [{"id": 1, "text": "Oui, Cafe des Delices est top", "authorId": "user-2"}],
        "associations": [],
        "candidateLocations": [
            {
                "id": 7,
                "name": "Café des Délices",
                "aliases": ["Sidi Bou Saïd"],
                "city": "Tunis",
            }
        ],
        "trigger": "POST_CHANGED",
    }
    response = client.post("/api/v1/analyze", json=payload)
    assert response.status_code == 200
    body = response.json()
    assert body["provider"] == "remote"
    assert len(body["verdicts"]) == 1
    verdict = body["verdicts"][0]
    assert verdict["locationId"] == 7
    assert 0 <= verdict["supportScore"] <= 100
    assert verdict["supportScore"] > 50
    assert len(verdict["mentions"]) == 2


def test_analyze_competing_candidates():
    payload = {
        "post": {"id": 11, "text": "Je suis à Carthage Hannibal.", "authorId": "user-1"},
        "comments": [],
        "associations": [],
        "candidateLocations": [
            {"id": 1, "name": "Carthage Hannibal", "aliases": []},
            {"id": 2, "name": "La Marsa", "aliases": []},
        ],
        "trigger": "POST_CHANGED",
    }
    response = client.post("/api/v1/analyze", json=payload)
    assert response.status_code == 200
    verdicts = {v["locationId"]: v for v in response.json()["verdicts"]}
    assert verdicts[1]["supportScore"] > verdicts[2]["supportScore"]


def test_analyze_empty_candidates():
    payload = {
        "post": {"id": 12, "text": "Bonjour Tunisie", "authorId": "user-1"},
        "candidateLocations": [],
    }
    response = client.post("/api/v1/analyze", json=payload)
    assert response.status_code == 200
    body = response.json()
    assert body["verdicts"] == []
    assert body["provider"] == "remote"


def test_prometheus_metrics_endpoint():
    client.get("/health")
    response = client.get("/actuator/prometheus")
    assert response.status_code == 200
    assert "matching_http_requests_total" in response.text
