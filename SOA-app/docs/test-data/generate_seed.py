#!/usr/bin/env python3
"""
Generates docs/test-data/01_wipe_and_seed.sql: wipes the 4 TounsiGuide databases and loads a consistent French test data
set (accounts per role, places, posts, comments, associations with real scores and histories, business pages, walls,
reports, modules).

Run:  python generate_seed.py                 -> 01_wipe_and_seed.sql  (real database names)
      python generate_seed.py --prefix tgseed_ -> same script for throwaway copies tgseed_identity, tgseed_community...

Association scores and histories are produced by a small simulator that applies the Location Service rules
(AssociationService / AssociationScorer, 2026-11-15): weights, prior 2, dispute threshold 75, competing claims at most
once per source, member dispute -> DISPUTED, author confirm, admin VALIDATE / FORCE / REMOVE.
"""
import argparse
import random
import re
import unicodedata
import uuid
from datetime import datetime, timedelta, timezone

NOW = datetime(2026, 11, 16, 8, 0, 0, tzinfo=timezone.utc)
PASSWORD = "Test1234!"
# BCrypt (strength 10) of PASSWORD, made and checked with Spring's BCryptPasswordEncoder (same encoder as identity).
PASSWORD_HASH = "$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52"

rnd = random.Random(20261116)


def ts(days_ago, minutes=0):
    return NOW - timedelta(days=days_ago) + timedelta(minutes=minutes)


def fmt(t):
    return t.strftime("%Y-%m-%d %H:%M:%S.000000") if t else None


def q(v):
    if v is None:
        return "NULL"
    if isinstance(v, bool):
        return "1" if v else "0"
    if isinstance(v, (int, float)):
        return repr(v)
    if isinstance(v, datetime):
        return "'" + fmt(v) + "'"
    return "'" + str(v).replace("\\", "\\\\").replace("'", "''") + "'"


def normalize(text):
    """Same as TextNormalizer: NFKD, no marks, lower case, non letters/digits -> single spaces."""
    if text is None:
        return None
    d = unicodedata.normalize("NFKD", text)
    d = "".join(c for c in d if not unicodedata.combining(c)).lower()
    return re.sub(r"[^0-9a-zÀ-￿]+", " ", "".join(c if c.isalnum() else " " for c in d)).strip()


# =====================================================================================================================
# Accounts
# =====================================================================================================================
class User:
    def __init__(self, key, email, name, roles, days_ago):
        self.key, self.email, self.name, self.roles = key, email, name, roles
        self.id = str(uuid.uuid5(uuid.NAMESPACE_URL, "tounsiguide-test:" + email))
        self.created = ts(days_ago)


USERS = {}


def user(key, email, name, roles=("MEMBER",), days_ago=60):
    USERS[key] = User(key, email, name, list(roles), days_ago)
    return USERS[key]


# Main test accounts (README) ----------------------------------------------------------------------------------------
user("admin", "admin@tounsiguide.test", "Admin TounsiGuide", ("MEMBER", "ADMIN"), 90)
user("moderatrice", "moderatrice@tounsiguide.test", "Salma Ayari", ("MEMBER", "ADMIN"), 85)
user("rep_cafe", "mehdi@tounsiguide.test", "Mehdi Ben Salah", ("MEMBER", "BUSINESS_REP"), 70)
user("rep_resto", "ines@tounsiguide.test", "Ines Trabelsi", ("MEMBER", "BUSINESS_REP"), 68)
user("pending", "karim@tounsiguide.test", "Karim Jaziri", ("MEMBER",), 40)
user("refuse", "nour@tounsiguide.test", "Nour Gharbi", ("MEMBER",), 45)
user("auteur", "sarra@tounsiguide.test", "Sarra Ben Ali", ("MEMBER",), 80)
user("suggest", "youssef@tounsiguide.test", "Youssef Mansour", ("MEMBER",), 75)
user("dispute", "amira@tounsiguide.test", "Amira Hamdi", ("MEMBER",), 72)
user("reporter", "hatem@tounsiguide.test", "Hatem Bouzid", ("MEMBER",), 66)
user("nouveau", "lina@tounsiguide.test", "Lina Chaabane", ("MEMBER",), 1)
user("restreint", "walid@tounsiguide.test", "Walid Kefi", ("MEMBER",), 50)
# Other page owners -----------------------------------------------------------------------------------------------------
user("rep_hotel", "fares@tounsiguide.test", "Fares Mejri", ("MEMBER", "BUSINESS_REP"), 64)
user("rep_mrabet", "rim@tounsiguide.test", "Rim Sassi", ("MEMBER", "BUSINESS_REP"), 62)
user("pending2", "anis@tounsiguide.test", "Anis Belhaj", ("MEMBER",), 35)
# Extra members to make the feed alive --------------------------------------------------------------------------------
EXTRA_NAMES = [
    ("Aymen Khelifi", "aymen"), ("Meriem Jlassi", "meriem"), ("Oussama Dridi", "oussama"), ("Yasmine Feki", "yasmine"),
    ("Bilel Ounis", "bilel"), ("Rania Mejdi", "rania"), ("Chaima Jendoubi", "chaima"), ("Skander Ben Amor", "skander"),
    ("Mariem Bouaziz", "mariem"), ("Achraf Hammami", "achraf"), ("Eya Mabrouk", "eya"), ("Hamza Zouari", "hamza"),
    ("Imen Baccar", "imen"), ("Ghassen Toumi", "ghassen"), ("Sirine Ladhari", "sirine"), ("Wassim Chebbi", "wassim"),
    ("Dorra Ellouze", "dorra"), ("Mohamed Aziz Rekik", "aziz"), ("Asma Guesmi", "asma"), ("Nizar Hadded", "nizar"),
    ("Olfa Karoui", "olfa"), ("Seif Eddine Mzali", "seif"), ("Hiba Sfar", "hiba"), ("Tarek Bahri", "tarek"),
]
EXTRAS = []
for i, (name, slug) in enumerate(EXTRA_NAMES):
    EXTRAS.append(user("x_" + slug, f"{slug}@tounsiguide.test", name, ("MEMBER",), 58 - i))


def U(key):
    return USERS[key]


def extra(i):
    return EXTRAS[i % len(EXTRAS)]


# =====================================================================================================================
# Places (Location Service directory)
# =====================================================================================================================
LOCATIONS = []


def loc(lid, name, city, address, lat, lng, category, aliases=()):
    LOCATIONS.append(dict(id=lid, name=name, city=city, address=address, lat=lat, lng=lng, category=category,
                          aliases=list(aliases)))


loc(1, "Café des Délices", "Sidi Bou Saïd", "Rue Hédi Zarrouk, Sidi Bou Saïd", 36.8697, 10.3497, "cafe", ["Les Délices"])
loc(2, "Café des Nattes", "Sidi Bou Saïd", "Place Sidi Bou Saïd", 36.8708, 10.3418, "cafe", ["Café Sidi Chabaane"])
loc(3, "Dar El Jeld", "Tunis", "5-10 Rue Dar El Jeld, Médina de Tunis", 36.7990, 10.1696, "restaurant")
loc(4, "Le Golfe", "La Marsa", "5 Rue Larbi Zarrouk, La Marsa", 36.8822, 10.3301, "restaurant", ["Restaurant Le Golfe"])
loc(5, "Café Saf Saf", "La Marsa", "Place Saf Saf, La Marsa", 36.8786, 10.3240, "cafe", ["Saf Saf"])
loc(6, "Café M'rabet", "Tunis", "Souk Ettrouk, Médina de Tunis", 36.7978, 10.1713, "cafe", ["Café Mrabet", "M'rabet"])
loc(7, "Restaurant El Ali", "Tunis", "45 Rue Jamaa Ezzitouna, Médina de Tunis", 36.7976, 10.1720, "restaurant", ["El Ali"])
loc(8, "Musée national du Bardo", "Tunis", "Le Bardo, Tunis", 36.8095, 10.1347, "museum", ["Bardo", "Musée du Bardo"])
loc(9, "Médina de Tunis", "Tunis", "Tunis", 36.7983, 10.1700, "attraction", ["Medina", "La Médina"])
loc(10, "Site archéologique de Carthage", "Carthage", "Carthage", 36.8529, 10.3233, "archaeological_site", ["Carthage"])
loc(11, "Plage de La Marsa", "La Marsa", "Corniche de La Marsa", 36.8890, 10.3260, "beach")
loc(12, "Plage de Gammarth", "Gammarth", "Gammarth", 36.9180, 10.2880, "beach")
loc(13, "Hôtel Dar Dhiafa", "Djerba", "Erriadh, Djerba", 33.8180, 10.8550, "hotel", ["Dar Dhiafa"])
loc(14, "Houmt Souk", "Djerba", "Djerba", 33.8750, 10.8570, "town", ["Djerba Houmt Souk"])
loc(15, "Plage de Sidi Mahrez", "Djerba", "Zone touristique, Djerba", 33.8350, 10.9850, "beach")
loc(16, "Médina de Sousse", "Sousse", "Sousse", 35.8256, 10.6390, "attraction", ["Sousse Medina"])
loc(17, "Restaurant Le Méditerranée", "Sousse", "Port El Kantaoui, Hammam Sousse", 35.8925, 10.5965, "restaurant")
loc(18, "Port El Kantaoui", "Sousse", "Hammam Sousse", 35.8920, 10.5960, "marina", ["El Kantaoui"])
loc(19, "Médina de Hammamet", "Hammamet", "Hammamet", 36.3990, 10.6170, "attraction")
loc(20, "Plage de Yasmine Hammamet", "Hammamet", "Yasmine Hammamet", 36.3700, 10.5450, "beach", ["Yasmine Hammamet"])
loc(21, "Café Sidi Bouhdid", "Hammamet", "Médina de Hammamet", 36.3985, 10.6180, "cafe")
loc(22, "Dar Chraïet", "Tozeur", "Zone touristique, Tozeur", 33.9190, 8.1280, "hotel", ["Dar Cheraït"])
loc(23, "Quartier Ouled El Hadef", "Tozeur", "Médina de Tozeur", 33.9200, 8.1330, "attraction", ["Médina de Tozeur"])
loc(24, "Chott el-Jérid", "Tozeur", "Route Tozeur - Kébili", 33.7000, 8.4000, "viewpoint", ["Chott el Djerid"])
loc(25, "Médina de Sfax", "Sfax", "Sfax", 34.7360, 10.7600, "attraction")
loc(26, "Restaurant Le Corail", "Sfax", "Route de la Corniche, Sfax", 34.7270, 10.7700, "restaurant")
loc(27, "Avenue Habib Bourguiba", "Tunis", "Tunis", 36.8000, 10.1860, "street", ["Avenue Bourguiba"])
loc(28, "Chez Slah", "Tunis", "Rue de Marseille, Tunis", 36.8010, 10.1820, "fast_food", ["Lablabi Chez Slah"])
loc(29, "Plan B Coworking Café", "Tunis", "Les Berges du Lac, Tunis", 36.8350, 10.2400, "cafe", ["Plan B"])
loc(30, "Amphithéâtre d'El Jem", "El Jem", "El Jem, Mahdia", 35.2965, 10.7069, "archaeological_site", ["Colisée d'El Jem"])
LOC = {l["id"]: l for l in LOCATIONS}

# =====================================================================================================================
# Topic modules (community)
# =====================================================================================================================
MODULES = [
    dict(id=1, slug="cafes-pour-travailler", name="Cafés pour travailler", icon="☕",
         description="Wi-Fi, prises, calme : les cafés où l'on peut travailler ou réviser des heures.",
         status="APPROVED", by="suggest", days=50, decided=49, reason=None),
    dict(id=2, slug="street-food", name="Street food", icon="🥙",
         description="Lablabi, fricassé, kafteji, brik… les meilleures adresses à petit prix.",
         status="APPROVED", by="auteur", days=48, decided=47, reason=None),
    dict(id=3, slug="plages", name="Plages", icon="🏖️",
         description="Plages publiques, criques et coins calmes, de Bizerte à Djerba.",
         status="APPROVED", by="x_meriem", days=46, decided=45, reason=None),
    dict(id=4, slug="patrimoine", name="Patrimoine", icon="🏛️",
         description="Médinas, musées et sites archéologiques : visites, horaires et conseils.",
         status="APPROVED", by="x_skander", days=44, decided=44, reason=None),
    dict(id=5, slug="sorties-en-famille", name="Sorties en famille", icon="🧸",
         description="Endroits adaptés aux enfants : espaces, accès poussette, activités.",
         status="APPROVED", by="x_imen", days=40, decided=39, reason=None),
    dict(id=6, slug="randonnee", name="Randonnée", icon="🥾",
         description="Sentiers, circuits et sorties nature (Zaghouan, Aïn Draham, Kroumirie…).",
         status="PROPOSED", by="suggest", days=3, decided=None, reason=None),
    dict(id=7, slug="bons-plans-shopping", name="Bons plans shopping", icon="🛍️",
         description="Tout ce qui s'achète moins cher.",
         status="REJECTED", by="x_bilel", days=20, decided=19,
         reason="Thème trop large : précisez (souks et artisanat, friperies…) puis proposez à nouveau."),
    dict(id=8, slug="ramadan-2026", name="Ramadan 2026", icon="🌙",
         description="Ftour, shour et soirées pendant le Ramadan 2026.",
         status="ARCHIVED", by="x_hamza", days=38, decided=12,
         reason="Période terminée : le module reste consultable dans les publications."),
]
MOD_BY_SLUG = {m["slug"]: m["id"] for m in MODULES}

# =====================================================================================================================
# Association simulator (Location Service rules)
# =====================================================================================================================
WEIGHTS = dict(AUTHOR_TAG=10, AUTHOR_CONFIRMED=10, PAGE_MENTION=6, MEMBER_SUGGESTION=3, TEXT_MENTION=2,
               COMPETING_CLAIM=2, MEMBER_DISPUTE=3, BUSINESS_DISPUTE=10)
OPPOSE = {"COMPETING_CLAIM", "MEMBER_DISPUTE", "BUSINESS_DISPUTE"}
COMPETES = {"MEMBER_SUGGESTION", "TEXT_MENTION", "PAGE_MENTION"}
THRESHOLD, PRIOR = 75, 2


class Assoc:
    def __init__(self, post, location_id, origin, status, created_by, at):
        self.post, self.location_id, self.origin, self.status = post, location_id, origin, status
        self.created_by = created_by  # User or None
        self.created_at = self.updated_at = at
        self.author_claim = False
        self.forced = False
        self.score = 0
        self.decided_by = self.decided_at = self.decision_reason = None
        self.evidence = []   # dicts
        self.decisions = []  # dicts
        self.post_deleted = False
        self.post_deleted_at = None

    def add_ev(self, type_, actor, comment_id, note, at):
        self.evidence.append(dict(type=type_, weight=WEIGHTS[type_], direction="OPPOSE" if type_ in OPPOSE else "SUPPORT",
                                  actor=actor, comment_id=comment_id, note=note, at=at))
        self.updated_at = at

    def move(self, to, actor, role, reason, at, by_person=True):
        self.decisions.append(dict(frm=self.status, to=to, actor=actor, role=role, reason=reason, at=at))
        self.status = to
        self.updated_at = at
        if by_person:
            self.decided_by, self.decided_at, self.decision_reason = actor, at, reason

    def created(self, actor, role, reason):
        self.decisions.append(dict(frm=None, to=self.status, actor=actor, role=role, reason=reason, at=self.created_at))

    def compute(self):
        s = sum(e["weight"] for e in self.evidence if e["direction"] == "SUPPORT")
        o = sum(e["weight"] for e in self.evidence if e["direction"] == "OPPOSE")
        p = 0 if self.origin == "AUTHOR" else PRIOR
        return 0 if s + o + p == 0 else int(round(100.0 * s / (s + o + p) + 1e-9))


def refresh(assocs, at):
    for a in assocs:
        before, after = a.score, a.compute()
        a.score = after
        if a.status == "CONFIRMED" and not a.forced and before >= THRESHOLD and after < THRESHOLD:
            a.move("DISPUTED", None, "SYSTEM", f"Score tombé à {after}, sous le seuil de contestation {THRESHOLD}",
                   at, by_person=False)


def add_evidence(assocs, a, type_, actor, comment_id, note, at):
    a.add_ev(type_, actor, comment_id, note, at)
    if type_ not in COMPETES:
        return
    for other in assocs:
        if other is a or other.status == "REJECTED":
            continue
        dup = any(e["type"] == "COMPETING_CLAIM" and (
            (comment_id is not None and e["comment_id"] == comment_id) or
            (comment_id is None and actor is not None and e["actor"] is actor and e["comment_id"] is None) or
            (comment_id is None and actor is None and e["actor"] is None and e["comment_id"] is None))
            for e in other.evidence)
        if not dup:
            other.add_ev("COMPETING_CLAIM", actor, comment_id,
                         f"Soutien à « {LOC[a.location_id]['name']} » sur la même publication", at)


def reject_other_confirmed(assocs, a, actor, role, at):
    for other in assocs:
        if other is not a and other.status == "CONFIRMED":
            other.forced = False
            other.move("REJECTED", actor, role, "Un autre lieu a été confirmé pour cette publication", at)


# =====================================================================================================================
# Posts, comments and their place events
# =====================================================================================================================
POSTS, COMMENTS, SCENARIOS = [], [], []
_post_id = [100]
_comment_id = [1000]


class Post:
    def __init__(self, author, days_ago, content, location_id=None, module=None, title=None):
        _post_id[0] += 1
        self.id = _post_id[0]
        self.author, self.content, self.location_id = author, content, location_id
        self.module_id = MOD_BY_SLUG[module] if module else None
        self.created = ts(days_ago)
        self.updated = self.created
        self.status = "PUBLISHED"
        self.deleted_at = self.deleted_by = None
        self.restricted_at = self.restricted_by = self.restriction_reason = None
        self.assocs = []
        self.title = title
        POSTS.append(self)
        if location_id is not None:  # author tag, as the Location Service records it after creation
            at = self.created + timedelta(seconds=5)
            a = Assoc(self, location_id, "AUTHOR", "CONFIRMED", author, at)
            reject_other_confirmed(self.assocs, a, author, "AUTHOR", at)
            a.created(author, "AUTHOR", "Lieu choisi par l'auteur")
            a.author_claim = True
            self.assocs.append(a)
            a.add_ev("AUTHOR_TAG", author, None, None, at)
            refresh(self.assocs, at)

    def comment(self, author, minutes, content, restricted=None):
        _comment_id[0] += 1
        c = dict(id=_comment_id[0], post=self, author=author, content=content,
                 at=self.created + timedelta(minutes=minutes), status="PUBLISHED", restricted=None)
        if restricted:
            c["status"] = "RESTRICTED"
            c["restricted"] = restricted  # (admin, reason, days_ago)
        COMMENTS.append(c)
        return c["id"]

    def assoc(self, location_id):
        return next(a for a in self.assocs if a.location_id == location_id)

    # --- events -------------------------------------------------------------------------------------------------
    def suggest(self, member, location_id, minutes, comment_id=None, note=None):
        at = self.created + timedelta(minutes=minutes)
        a = next((x for x in self.assocs if x.location_id == location_id), None)
        if a is None:
            a = Assoc(self, location_id, "MEMBER", "PROPOSED", member, at)
            a.created(member, "MEMBER", "Suggérée par un membre")
            self.assocs.append(a)
        add_evidence(self.assocs, a, "MEMBER_SUGGESTION", member, comment_id, note, at)
        refresh(self.assocs, at)
        return a

    def mention(self, location_id, minutes, comment_id=None, page=False):
        at = self.created + timedelta(minutes=minutes)
        a = next((x for x in self.assocs if x.location_id == location_id), None)
        if a is None:
            a = Assoc(self, location_id, "MENTION", "PROPOSED", None, at)
            a.created(None, "SYSTEM", "Lieu mentionné dans un commentaire" if comment_id else "Lieu mentionné dans la publication")
            self.assocs.append(a)
        name = LOC[location_id]["name"]
        add_evidence(self.assocs, a, "PAGE_MENTION" if page else "TEXT_MENTION", None, comment_id,
                     f"Mention trouvée : « {name} »", at)
        refresh(self.assocs, at)
        return a

    def confirm(self, location_id, minutes):
        at = self.created + timedelta(minutes=minutes)
        a = self.assoc(location_id)
        reject_other_confirmed(self.assocs, a, self.author, "AUTHOR", at)
        a.move("CONFIRMED", self.author, "AUTHOR", "Confirmée par l'auteur", at)
        a.add_ev("AUTHOR_CONFIRMED", self.author, None, None, at)
        refresh(self.assocs, at)

    def author_reject(self, location_id, minutes):
        at = self.created + timedelta(minutes=minutes)
        self.assoc(location_id).move("REJECTED", self.author, "AUTHOR", "Rejetée par l'auteur", at)

    def clarify(self, location_id, minutes, note):
        at = self.created + timedelta(minutes=minutes)
        self.assoc(location_id).move("PROPOSED", self.author, "AUTHOR", note, at, by_person=False)

    def dispute(self, member, location_id, minutes, note):
        at = self.created + timedelta(minutes=minutes)
        a = self.assoc(location_id)
        add_evidence(self.assocs, a, "MEMBER_DISPUTE", member, None, note, at)
        if a.status == "CONFIRMED" and not a.forced:
            a.move("DISPUTED", member, "MEMBER", note, at)
        refresh(self.assocs, at)

    def review(self, admin, location_id, minutes, decision, reason):
        at = self.created + timedelta(minutes=minutes)
        a = self.assoc(location_id)
        if decision in ("VALIDATE", "FORCE"):
            reject_other_confirmed(self.assocs, a, admin, "ADMIN", at)
            a.move("CONFIRMED", admin, "ADMIN", reason, at)
            a.forced = decision == "FORCE"
        else:
            a.forced = False
            a.move("REJECTED", admin, "ADMIN", reason, at)
        refresh(self.assocs, at)

    def edit(self, minutes):
        self.updated = self.created + timedelta(minutes=minutes)

    def delete(self, by, days_ago):
        self.status = "DELETED"
        self.deleted_at, self.deleted_by = ts(days_ago), by
        for a in self.assocs:
            a.post_deleted, a.post_deleted_at = True, ts(days_ago) + timedelta(seconds=3)

    def restrict(self, admin, reason, days_ago):
        self.status = "RESTRICTED"
        self.restricted_at, self.restricted_by, self.restriction_reason = ts(days_ago), admin, reason
        for a in self.assocs:  # the Location Service sees 404 and flags the post like a deleted one
            a.post_deleted, a.post_deleted_at = True, ts(days_ago) + timedelta(seconds=3)


def scenario(post, title, what):
    post.title = title
    SCENARIOS.append((post, title, what))
    return post


A, M = U("admin"), U("moderatrice")

# ---------------------------------------------------------------------------------------------------------------------
# Scenario posts (named in the README)
# ---------------------------------------------------------------------------------------------------------------------
p = scenario(Post(U("auteur"), 30, "Le thé aux pignons du Café des Délices, face à la mer au coucher du soleil… "
                  "Ça reste mon endroit préféré de Sidi Bou Saïd. Venez avant 18 h pour avoir une place en terrasse.",
                  1, "cafes-pour-travailler"),
             "Thé aux pignons (Café des Délices)",
             "Lieu choisi par l'auteur, CONFIRMÉ (100). Plus ancien que la page officielle du café : visible sur son mur.")
p.comment(extra(0), 40, "Totalement d'accord, la vue est incroyable.")
p.comment(extra(1), 95, "Petit conseil : le week-end il y a beaucoup de monde, préférez un mardi.")
p.comment(U("rep_cafe"), 300, "Merci Sarra ! Toute l'équipe du Café des Délices vous attend.")

p = scenario(Post(extra(2), 21, "Brik à l'œuf parfait et vue sur le golfe. Service un peu lent mais ça vaut le coup.", 1),
             "Brik et vue sur le golfe", "Confirmé par l'auteur, sur le mur du Café des Délices.")
p.comment(U("auteur"), 30, "Le brik y est excellent, oui !")

p = scenario(Post(extra(3), 4, "Nouvelle carte de jus frais au Café des Délices : citronnade à la menthe top 🍋", 1),
             "Nouvelle carte de jus (Café des Délices)", "Publication plus récente que la page : apparaît sur le mur.")

p = scenario(Post(U("restreint"), 6, "Venez tous au Café des Délices, promo -50 % avec le code WALID50 sur mon site "
                  "www.promo-walid.tn !!! Partagez !!!", 1),
             "Publicité déguisée (masquée sur le mur)",
             "Masquée sur le mur du Café des Délices par Mehdi (motif « Publicité »), toujours dans le fil général.")

p = scenario(Post(extra(4), 9, "Ambiance musicale le soir au Café des Délices, un peu trop forte à mon goût.", 1),
             "Musique trop forte (masquée puis réaffichée)",
             "Mehdi l'a masquée puis réaffichée : visible, avec les deux lignes dans l'historique du mur.")
p.comment(extra(5), 60, "Le jeudi soir c'est un groupe live, sinon c'est calme.")

# Disputed by two members (score 63) -> admin queue, still open
p = scenario(Post(U("auteur"), 12, "Couscous au poisson incroyable au Golfe, et le service est adorable.", 4, "street-food"),
             "Couscous au poisson (contesté)",
             "Lieu de l'auteur contesté par deux membres → CONTESTÉ, score 63, dans la file de révision admin.")
c1 = p.comment(U("dispute"), 50, "Je crois que tu confonds : le couscous au poisson c'est au Méditerranée à Sousse, pas au Golfe.")
p.dispute(U("dispute"), 4, 52, "Ce plat est servi au Méditerranée (Sousse), pas au Golfe.")
p.comment(extra(6), 180, "Non, il y en a aussi au Golfe le vendredi.")
p.dispute(extra(7), 4, 240, "La photo montre la terrasse d'un autre restaurant.")
p.comment(U("auteur"), 300, "J'y étais vendredi dernier, c'est bien au Golfe !")

# Disputed by one member (score 77 but DISPUTED by the member) -> queue
p = scenario(Post(extra(8), 15, "Les meilleures bambalouni de Sidi Bou Saïd sont au Café des Nattes !", 2, "street-food"),
             "Bambalouni au Café des Nattes (contesté une fois)",
             "Une seule contestation : statut CONTESTÉ, score 77 (le score reste au-dessus du seuil).")
p.dispute(U("dispute"), 2, 120, "Le vendeur de bambalouni est en bas de la rue, pas au Café des Nattes.")
p.comment(U("dispute"), 121, "Le vendeur est en bas de la rue, devant la pharmacie.")

# Suggestion pending (PROPOSED 60)
p = scenario(Post(U("auteur"), 8, "Un café calme avec du Wi-Fi rapide près du Lac ? J'ai trouvé un endroit génial mais j'ai oublié le nom…",
                  None, "cafes-pour-travailler"),
             "Café calme près du Lac (suggestion en attente)",
             "Pas de lieu choisi ; Youssef suggère « Plan B Coworking Café » → PROPOSÉ (60), en attente de l'auteur.")
cid = p.comment(U("suggest"), 30, "Ça ressemble beaucoup au Plan B, aux Berges du Lac !")
p.suggest(U("suggest"), 29, 31, cid, "Wi-Fi rapide et prises partout")

# Suggestion confirmed by the author (87)
p = scenario(Post(U("auteur"), 25, "Lablabi du matin dans une petite gargote près de la gare, 2,5 DT le bol. Le paradis.",
                  None, "street-food"),
             "Lablabi du matin (suggestion confirmée)",
             "Youssef suggère « Chez Slah », l'autrice confirme → CONFIRMÉ (87).")
cid = p.comment(U("suggest"), 45, "C'est Chez Slah, rue de Marseille, non ?")
p.suggest(U("suggest"), 28, 46, cid, None)
p.comment(U("auteur"), 90, "Oui exactement !")
p.confirm(28, 91)
for k in range(9):  # a long thread
    p.comment(extra(9 + k), 120 + 60 * k, [
        "Le meilleur lablabi de Tunis, sans discussion.", "Ajoutez un œuf et beaucoup de cumin.",
        "Il ouvre dès 6 h du matin.", "Les prix ont un peu augmenté mais ça reste correct.",
        "J'y vais avant chaque match, tradition !", "Attention, pas de place assise le dimanche.",
        "Le harissa maison est très fort 🔥", "Merci pour l'adresse, testé ce matin : validé.",
        "On peut aussi commander un fricassé à côté."][k])

# Suggestion rejected by the author
p = scenario(Post(extra(10), 19, "Superbe journée à la plage avec les enfants, eau claire et peu de monde.", None, "plages"),
             "Journée plage (suggestion rejetée)",
             "Une suggestion « Plage de Gammarth » a été rejetée par l'auteur ; la publication reste sans lieu.")
cid = p.comment(U("suggest"), 60, "Gammarth ?")
p.suggest(U("suggest"), 12, 61, cid, None)
p.comment(extra(10), 120, "Non, c'était à la Marsa en fait.")
p.author_reject(12, 121)

# Suggestion + author question (clarify)
p = scenario(Post(extra(11), 5, "Visite du musée ce matin, les mosaïques sont à couper le souffle.", None, "patrimoine"),
             "Visite du musée (question de l'auteur)",
             "Suggestion « Musée national du Bardo » ; l'auteur a demandé une précision → reste PROPOSÉ.")
cid = p.comment(extra(12), 20, "Le Bardo ? La salle de Virgile est magnifique.")
p.suggest(extra(12), 8, 21, cid, None)
p.clarify(8, 60, "Tu parles bien de la salle de Virgile au Bardo ?")

# Text mention found by the analyzer (50)
p = scenario(Post(extra(13), 3, "Quelqu'un sait si le Port El Kantaoui est agréable en novembre ? Je pense y aller ce week-end."),
             "Port El Kantaoui en novembre (mention détectée)",
             "Le texte mentionne un lieu de l'annuaire → proposition automatique « Mention » (50).")
p.mention(18, 1)

# Two competing suggestions
p = scenario(Post(extra(14), 7, "Ftour entre amis dans une maison traditionnelle de la Médina, cadre magnifique.", None),
             "Ftour dans la Médina (deux suggestions concurrentes)",
             "Deux membres suggèrent deux restaurants différents : propositions à 60 et 43 (preuve concurrente).")
c_a = p.comment(extra(15), 30, "C'était Dar El Jeld, j'y étais aussi !")
p.suggest(extra(15), 3, 31, c_a, None)
c_b = p.comment(extra(16), 70, "Je dirais plutôt Restaurant El Ali, la terrasse sur les toits.")
p.suggest(extra(16), 7, 71, c_b, None)

# Admin VALIDATE after dispute
p = scenario(Post(extra(17), 26, "Coucher de soleil sur le Chott el-Jérid, le désert devient rose. Inoubliable.", 24, "patrimoine"),
             "Coucher de soleil sur le Chott (validé par un admin)",
             "Contesté puis VALIDÉ par l'administrateur : badge « Validé par un administrateur ».")
p.dispute(U("dispute"), 24, 200, "On dirait plutôt les dunes de Ong Jemel.")
p.review(A, 24, 1440, "VALIDATE", "Photo vérifiée : c'est bien le Chott el-Jérid.")

# Admin FORCE
p = scenario(Post(extra(18), 27, "Le colisée le plus impressionnant que j'aie vu, mieux conservé que Rome !", None, "patrimoine"),
             "Le colisée (lieu fixé par un admin)",
             "Suggestion contestée puis FIXÉE par l'admin (forcée) : plus personne ne peut la contester.")
cid = p.comment(extra(19), 30, "El Jem bien sûr !")
p.suggest(extra(19), 30, 31, cid, None)
p.review(A, 30, 300, "FORCE", "Évident d'après le texte et la photo : Amphithéâtre d'El Jem.")

# Admin REMOVE
p = scenario(Post(extra(20), 18, "Soirée magnifique dans un riad avec piscine, je recommande !", 22),
             "Soirée dans un riad (lieu retiré par un admin)",
             "Le lieu de l'auteur a été contesté puis RETIRÉ par l'admin → lieu rejeté, publication sans lieu confirmé.")
p.dispute(U("dispute"), 22, 100, "Dar Chraïet n'a pas de piscine sur le toit, c'est un autre hôtel.")
p.dispute(extra(21), 22, 160, "Ce n'est pas à Tozeur, la photo est prise à Hammamet.")
p.review(M, 22, 900, "REMOVE", "Plusieurs preuves contraires, le lieu indiqué est faux.")

# No place at all
p = scenario(Post(extra(22), 2, "Vous avez des idées de sorties à faire avec des enfants de 5 et 8 ans ce week-end à Tunis ?",
                  None, "sorties-en-famille"),
             "Idées de sorties avec des enfants (sans lieu)", "Aucun lieu : « Lieu non résolu » dans le fil.")
p.comment(extra(23), 15, "Le parc du Belvédère, et le zoo juste à côté.")
p.comment(extra(0), 40, "Carthage Land est sympa pour les plus jeunes.")

p = scenario(Post(U("auteur"), 1, "Petite question : quel est votre plat tunisien préféré pour le ftour ? Moi c'est la chorba frik.", None),
             "Plat préféré (sans lieu, récent)", "Publication récente sans lieu, en haut du fil.")

# Edited post
p = scenario(Post(extra(1), 16, "Le Musée du Bardo est fermé le lundi. (Modifié : horaires d'été jusqu'à 17 h.)", 8, "patrimoine"),
             "Horaires du Bardo (publication modifiée)", "Publication modifiée par son auteur : mention « modifié ».")
p.edit(600)

# Soft-deleted post
p = scenario(Post(extra(2), 14, "Publication de test à supprimer, merci de ne pas en tenir compte.", 27),
             "Publication supprimée", "Supprimée par son auteur : invisible, sauf pour les administrateurs.")
p.delete(extra(2), 13)

# Restricted post (reports actioned)
p_restricted = scenario(Post(U("restreint"), 10, "ARNAQUE !!! Ce restaurant vole ses clients, les serveurs sont des voleurs, "
                             "n'y allez JAMAIS sinon vous le regretterez !!!", 26),
                        "Accusations sans preuve (RESTREINTE)",
                        "Signalée 3 fois puis RESTREINTE par la modératrice : retirée du fil et des murs ; Walid la voit avec un avertissement.")
p_restricted.restrict(M, "Propos diffamatoires sans aucun élément vérifiable.", 8)

# Post restricted then restored
p_restored = scenario(Post(extra(3), 20, "Prix des chambres très élevés pour ce qu'on a, mais le petit-déjeuner est excellent.", 13),
                      "Avis critique sur l'hôtel (restreint puis rétabli)",
                      "Restreinte par erreur puis RÉTABLIE : historique des décisions de modération visible.")

# Post with an open report from 3 members (SPAM / FALSE_INFO)
p_reported = scenario(Post(extra(5), 2, "GAGNEZ UN SÉJOUR À DJERBA !!! Likez et commentez pour participer, tirage demain !!!", 14),
                      "Faux concours (signalé 3 fois, en attente)",
                      "3 signalements ouverts (2 « Spam », 1 « Information fausse ») : en tête de la file « Signalements ».")

# Post with a dismissed report
p_dismissed = scenario(Post(extra(6), 11, "Le kafteji de Sfax est meilleur que celui de Tunis, débat ouvert 😄", 25, "street-food"),
                       "Kafteji Sfax vs Tunis (signalement rejeté)",
                       "Signalé comme « Contenu offensant », signalement REJETÉ : la publication reste visible.")
p_dismissed.comment(extra(7), 20, "Sfax, sans hésiter !")
p_dismissed.comment(extra(8), 25, "Hors de question, Tunis forever.")

# Comment reported (open) and comment restricted
p_comments = scenario(Post(extra(9), 6, "Que pensez-vous du nouveau marché de la Médina de Sousse ?", 16),
                      "Marché de Sousse (commentaire signalé et commentaire restreint)",
                      "Un commentaire insultant a été RESTREINT ; un autre est signalé (en attente).")
c_ok = p_comments.comment(extra(10), 30, "Très propre, beaucoup d'artisans.")
c_rude = p_comments.comment(U("restreint"), 50, "Seuls les idiots vont dans ce marché, vous êtes tous des pigeons.",
                            restricted=(M, "Insultes envers les membres.", 5))
c_spam = p_comments.comment(extra(11), 80, "Achetez vos souvenirs moins chers sur mon compte Instagram @souvenirs_pas_chers !")

# Pages: posts for the other official pages
p = scenario(Post(extra(12), 33, "Dîner à Dar El Jeld pour l'anniversaire de ma mère : cadre somptueux, couscous royal parfait.",
                  3, "patrimoine"),
             "Dîner à Dar El Jeld", "Mur de la page Dar El Jeld (publication plus ancienne que la page).")
p.comment(U("rep_resto"), 200, "Merci pour ce beau message, joyeux anniversaire à votre maman !")
p = scenario(Post(extra(13), 3, "Réservation conseillée le week-end à Dar El Jeld, c'est complet très vite.", 3),
             "Réserver à Dar El Jeld", "Mur de la page Dar El Jeld (récente).")
p = scenario(Post(extra(14), 22, "Chambre avec patio et petit-déjeuner djerbien au Dar Dhiafa, accueil chaleureux.", 13, "plages"),
             "Séjour au Dar Dhiafa", "Mur de la page Hôtel Dar Dhiafa.")
p = scenario(Post(extra(15), 9, "Thé à la menthe et chicha sur les nattes du Café M'rabet, au cœur des souks.", 6),
             "Thé au Café M'rabet", "Mur de la page Café M'rabet.")
p = scenario(Post(extra(16), 13, "Le Golfe : poisson grillé du jour, prix raisonnables pour la Marsa.", 4),
             "Poisson grillé au Golfe", "Mur de la page Le Golfe (gérée par Ines, Mehdi est éditeur).")
p = scenario(Post(U("pending"), 9, "Mon café préféré pour travailler à la Marsa : Saf Saf, sous le vieux puits.", 5,
                  "cafes-pour-travailler"),
             "Café Saf Saf (page en attente)", "Le lieu a une demande de page EN ATTENTE (Karim) : pas encore de mur.")

# ---------------------------------------------------------------------------------------------------------------------
# Filler posts (feed volume): realistic short posts, most with the author's place, some with a module
# ---------------------------------------------------------------------------------------------------------------------
FILLER = [
    (9, "Balade dans les souks de la Médina, les ruelles près de la Zitouna sont magnifiques le matin.", "patrimoine"),
    (10, "Les thermes d'Antonin à Carthage, à voir absolument avec un guide.", "patrimoine"),
    (11, "Plage de la Marsa bondée cet été mais super propre ce matin.", "plages"),
    (12, "Gammarth en semaine : sable fin, eau calme, parfait pour nager.", "plages"),
    (14, "Houmt Souk : achetez vos poteries à Guellala, juste à côté, c'est moins cher.", None),
    (15, "Sidi Mahrez, la plus belle plage de Djerba selon moi, eau turquoise.", "plages"),
    (16, "Les remparts de la Médina de Sousse au coucher du soleil, quelle vue !", "patrimoine"),
    (17, "Fruits de mer frais au port, service rapide et souriant.", None),
    (18, "Promenade sur le port de plaisance, plein de cafés et glaciers.", "sorties-en-famille"),
    (19, "La médina de Hammamet est petite mais charmante, et le fort offre une belle vue.", "patrimoine"),
    (20, "Yasmine Hammamet : idéal avec les enfants, attractions et plage au même endroit.", "sorties-en-famille"),
    (21, "Café Sidi Bouhdid, thé sur la plage au pied du fort, un classique.", "cafes-pour-travailler"),
    (23, "Les briques de Ouled El Hadef forment des motifs incroyables, à visiter tôt le matin.", "patrimoine"),
    (25, "Médina de Sfax très authentique, moins touristique que Tunis.", "patrimoine"),
    (26, "Le Corail à Sfax : poulpe grillé à tomber.", "street-food"),
    (27, "Avenue Bourguiba illuminée pour les fêtes, très belle ambiance le soir.", None),
    (29, "Plan B : Wi-Fi rapide, prises à chaque table, idéal pour travailler.", "cafes-pour-travailler"),
    (30, "El Jem en fin d'après-midi : presque personne et une lumière dorée.", "patrimoine"),
    (2, "Café des Nattes : on monte les escaliers, on s'assoit sur les nattes, on oublie tout.", None),
    (8, "Le Bardo avec des enfants : prévoir 2 h, ils ont adoré les mosaïques d'animaux.", "sorties-en-famille"),
    (7, "Restaurant El Ali : terrasse sur les toits de la Médina, vue sur la Zitouna.", None),
    (28, "Chez Slah toujours au top pour le lablabi, même à 7 h du matin.", "street-food"),
    (11, "Footing sur la corniche de la Marsa au lever du soleil, que du bonheur.", None),
    (16, "Visite de la Grande Mosquée de Sousse, tenue correcte exigée.", "patrimoine"),
    (20, "Parc d'attractions de Yasmine : trop de monde le samedi, venez le dimanche matin.", "sorties-en-famille"),
    (None, "Quelle appli utilisez-vous pour les louages entre Tunis et Sousse ?", None),
    (None, "Conseils pour un premier voyage dans le Sud : 3 jours suffisent pour Tozeur et Douz ?", None),
    (None, "Où trouver un bon makroudh à Tunis ? Je cherche une adresse comme à Kairouan.", "street-food"),
    (None, "Vous connaissez une plage calme près de Bizerte pour le week-end ?", "plages"),
    (None, "Recommandations de cafés ouverts tard le soir à La Marsa ?", "cafes-pour-travailler"),
    (None, "Un bon restaurant de poisson à Sfax pas trop cher ?", None),
    (None, "Activités pour un anniversaire d'enfant à Tunis ? Merci d'avance !", "sorties-en-famille"),
    (24, "Lever de soleil sur le Chott, prévoir une veste, il fait froid à 6 h.", None),
    (13, "Le patio du Dar Dhiafa est un vrai havre de paix.", None),
    (3, "Dar El Jeld : réservez une table près de la fontaine.", None),
    (6, "Café M'rabet : le café turc est servi avec une petite douceur, adorable.", None),
    (4, "Terrasse du Golfe à midi, ombre et brise marine.", None),
    (14, "Marché aux poissons de Houmt Souk le matin, les enchères sont un spectacle.", None),
    (18, "Croisière en bateau pirate depuis El Kantaoui, les enfants ont adoré.", "sorties-en-famille"),
    (9, "Les chéchias de Souk Echaouachine, un savoir-faire unique.", "patrimoine"),
]
FILLER_COMMENTS = ["Merci pour le partage !", "Je note pour mon prochain voyage.", "Super adresse, j'y suis allé aussi.",
                   "C'est ouvert le vendredi ?", "Prix raisonnables ?", "Magnifique 😍", "Je confirme, très bien.",
                   "Un peu cher à mon avis.", "Il faut réserver ?", "Accessible en transport en commun ?"]
for i, (lid, text, module) in enumerate(FILLER):
    days = 41 - i * (40 / len(FILLER)) - rnd.random()
    fp = Post(extra(i + 3), max(0.2, days), text, lid, module)
    for k in range(rnd.choice([0, 0, 1, 2, 3])):
        fp.comment(extra(i + 7 + k), 30 + 45 * k, rnd.choice(FILLER_COMMENTS))

# =====================================================================================================================
# Business pages (business service)
# =====================================================================================================================
PAGES = [
    dict(id=1, loc=1, owner="rep_cafe", editors=["x_rania"], days=12, name="Café des Délices",
         description="Café mythique perché sur les falaises de Sidi Bou Saïd depuis 1940. Thé aux pignons, "
                     "bambalouni et vue panoramique sur le golfe de Tunis.",
         hours="Tous les jours, 8 h – minuit", phone="+216 71 740 000", email="contact@cafedesdelices.test",
         website="https://cafedesdelices.test", address="Rue Hédi Zarrouk, Sidi Bou Saïd",
         evidence="Je suis le gérant du café depuis 2019. Registre de commerce n° B0123456 ; Facebook officiel géré par moi.",
         contact="+216 98 000 001"),
    dict(id=2, loc=3, owner="rep_resto", editors=[], days=20, name="Dar El Jeld",
         description="Restaurant gastronomique dans un palais du XVIIIe siècle au cœur de la Médina de Tunis. "
                     "Cuisine tunisienne traditionnelle.",
         hours="Lundi – samedi, 12 h – 15 h et 19 h 30 – 23 h", phone="+216 71 560 916", email="reservation@dareljeld.test",
         website="https://dareljeld.test", address="5-10 Rue Dar El Jeld, Médina de Tunis",
         evidence="Directrice de salle, mandat signé par le propriétaire (joint) ; e-mail professionnel @dareljeld.test.",
         contact="ines@dareljeld.test"),
    dict(id=3, loc=4, owner="rep_resto", editors=["rep_cafe"], days=16, name="Restaurant Le Golfe",
         description="Poissons et fruits de mer face à la mer à La Marsa.",
         hours="Tous les jours, 12 h – 23 h", phone="+216 71 748 219", email=None,
         website=None, address="5 Rue Larbi Zarrouk, La Marsa",
         evidence="Associée et gérante (statuts de la société joints).", contact=None),
    dict(id=4, loc=13, owner="rep_hotel", editors=[], days=25, name="Hôtel Dar Dhiafa",
         description="Maison d'hôtes de charme à Erriadh, 15 chambres autour de patios traditionnels djerbiens.",
         hours="Réception 24 h/24", phone="+216 75 671 166", email="bonjour@dardhiafa.test",
         website="https://dardhiafa.test", address="Erriadh, Djerba",
         evidence="Propriétaire ; licence de l'Office national du tourisme n° 2021-DJ-045.", contact="+216 98 000 004"),
    dict(id=5, loc=6, owner="rep_mrabet", editors=[], days=7, name="Café M'rabet",
         description="L'un des plus anciens cafés de la Médina, au-dessus du mausolée de Sidi M'rabet.",
         hours="Tous les jours, 9 h – 19 h", phone=None, email=None, website=None,
         address="Souk Ettrouk, Médina de Tunis",
         evidence="Fille du propriétaire, je gère le café au quotidien (attestation du propriétaire jointe).",
         contact="rim.sassi@example.test"),
]
REQUESTS_EXTRA = [
    dict(id=6, loc=5, requester="pending", status="PENDING", days=2, proposed="Café Saf Saf",
         evidence="Je gère le café depuis 3 ans, je peux envoyer le registre de commerce et une photo de l'enseigne.",
         contact="+216 98 000 006", reason=None),
    dict(id=7, loc=7, requester="pending2", status="PENDING", days=1, proposed="Restaurant El Ali",
         evidence="Chef et associé du restaurant ; site officiel restaurantelali.test (page « Équipe »).",
         contact="anis@restaurantelali.test", reason=None),
    dict(id=8, loc=22, requester="refuse", status="REJECTED", days=9, proposed="Dar Chraïet",
         evidence="J'ai travaillé là-bas l'été dernier.", contact=None,
         reason="Preuve insuffisante : un ancien emploi saisonnier ne donne pas le droit de représenter l'hôtel. "
                "Joignez un mandat de la direction."),
]


# =====================================================================================================================
# SQL output
# =====================================================================================================================
def build(prefix):
    db = {k: prefix + k for k in ("identity", "community", "location", "business")}
    out = []
    w = out.append
    w("-- TounsiGuide : effacement complet des 4 bases et jeu de test (généré par generate_seed.py, ne pas modifier à la main).")
    w(f"-- Mot de passe de tous les comptes : {PASSWORD}   (voir README.md)")
    w("-- Lancer APRES 00_backup.bat, services arrêtés.  mysql -uroot < 01_wipe_and_seed.sql")
    w("SET NAMES utf8mb4;")
    w("SET @OLD_FK = @@FOREIGN_KEY_CHECKS; SET FOREIGN_KEY_CHECKS = 0;")
    w("SET time_zone = '+00:00';")

    def insert(table, cols, rows, chunk=200):
        for i in range(0, len(rows), chunk):
            vals = ",\n".join("(" + ", ".join(q(v) for v in r) + ")" for r in rows[i:i + chunk])
            w(f"INSERT INTO {table} ({', '.join(cols)}) VALUES\n{vals};")

    # ------------------------------------------------------------------ identity
    w(f"\n-- =========================== {db['identity']} ===========================")
    w(f"USE {db['identity']};")
    for t in ("refresh_tokens", "user_roles", "users"):
        w(f"TRUNCATE TABLE {t};")
    insert("users", ["id", "created_at", "display_name", "email", "enabled", "password_hash"],
           [(u.id, u.created, u.name, u.email, 1, PASSWORD_HASH) for u in USERS.values()])
    insert("user_roles", ["user_id", "role"], [(u.id, r) for u in USERS.values() for r in u.roles])

    # ------------------------------------------------------------------ location
    w(f"\n-- =========================== {db['location']} ===========================")
    w(f"USE {db['location']};")
    for t in ("association_decisions", "association_evidence", "associations", "location_aliases", "locations"):
        w(f"TRUNCATE TABLE {t};")
    insert("locations", ["id", "address", "category", "city", "created_at", "created_by", "external_id", "latitude",
                         "longitude", "name", "normalized_city", "normalized_name", "source", "updated_at"],
           [(l["id"], l["address"], l["category"], l["city"], ts(90), A.id, None, l["lat"], l["lng"], l["name"],
             normalize(l["city"]), normalize(l["name"]), "DIRECTORY", ts(90)) for l in LOCATIONS])
    alias_rows, aid = [], 0
    for l in LOCATIONS:
        for a in l["aliases"]:
            aid += 1
            alias_rows.append((aid, a, normalize(a), l["id"]))
    insert("location_aliases", ["id", "alias", "normalized_alias", "location_id"], alias_rows)

    assoc_rows, ev_rows, dec_rows = [], [], []
    a_id = ev_id = d_id = 0
    for post in POSTS:
        for a in post.assocs:
            a_id += 1
            cb = a.created_by
            assoc_rows.append((a_id, None, a.author_claim, a.created_at, cb.id if cb else None, cb.name if cb else None,
                               a.decided_at, a.decided_by.id if a.decided_by else None, a.decision_reason, a.forced,
                               a.origin, post.author.id, a.post_deleted, post.id, a.score, a.status, a.updated_at,
                               a.location_id, a.post_deleted_at))
            for e in a.evidence:
                ev_id += 1
                ev_rows.append((ev_id, e["actor"].id if e["actor"] else None, e["actor"].name if e["actor"] else None,
                                e["comment_id"], e["at"], e["direction"], e["note"], e["type"], e["weight"], a_id))
            for d in a.decisions:
                d_id += 1
                dec_rows.append((d_id, d["actor"].id if d["actor"] else None, d["role"], d["at"], d["frm"], d["reason"],
                                 d["to"], a_id))
    insert("associations", ["id", "analysis", "author_claim", "created_at", "created_by", "created_by_name", "decided_at",
                            "decided_by", "decision_reason", "forced", "origin", "post_author_id", "post_deleted",
                            "post_id", "score", "status", "updated_at", "location_id", "post_deleted_at"], assoc_rows)
    insert("association_evidence", ["id", "actor_id", "actor_name", "comment_id", "created_at", "direction", "note",
                                    "type", "weight", "association_id"], ev_rows)
    insert("association_decisions", ["id", "actor_id", "actor_role", "created_at", "from_status", "reason", "to_status",
                                     "association_id"], dec_rows)

    # ------------------------------------------------------------------ community
    w(f"\n-- =========================== {db['community']} ===========================")
    w(f"USE {db['community']};")
    w("-- Les fichiers photo/vidéo déjà sur le disque (~/tounsiguide-media) ne sont plus référencés : le jeu de test n'a pas de média.")
    for t in ("media", "reports", "moderation_decisions", "comments", "posts", "topic_modules"):
        w(f"TRUNCATE TABLE {t};")
    insert("topic_modules", ["id", "created_at", "decided_at", "decided_by", "decided_by_name", "decision_reason",
                             "description", "icon", "name", "proposed_by", "proposed_by_name", "slug", "status"],
           [(m["id"], ts(m["days"]), ts(m["decided"]) if m["decided"] is not None else None,
             (A.id if m["decided"] is not None else None), (A.name if m["decided"] is not None else None), m["reason"],
             m["description"], m["icon"], m["name"], U(m["by"]).id, U(m["by"]).name, m["slug"], m["status"])
            for m in MODULES])
    insert("posts", ["id", "author_id", "author_name", "content", "created_at", "location_id", "updated_at",
                     "google_place_id", "latitude", "longitude", "place_address", "place_name", "deleted_at", "deleted_by",
                     "publication_status", "restricted_at", "restricted_by", "restriction_reason", "module_id"],
           [(p.id, p.author.id, p.author.name, p.content, p.created, p.location_id, p.updated, None, None, None, None, None,
             p.deleted_at, p.deleted_by.id if p.deleted_by else None, p.status, p.restricted_at,
             p.restricted_by.id if p.restricted_by else None, p.restriction_reason, p.module_id) for p in POSTS])
    insert("comments", ["id", "author_id", "author_name", "content", "created_at", "updated_at", "post_id",
                        "publication_status", "restricted_at", "restricted_by", "restriction_reason"],
           [(c["id"], c["author"].id, c["author"].name, c["content"], c["at"], c["at"], c["post"].id, c["status"],
             ts(c["restricted"][2]) if c["restricted"] else None, c["restricted"][0].id if c["restricted"] else None,
             c["restricted"][1] if c["restricted"] else None) for c in COMMENTS])

    reports, decisions = [], []
    r_id = [0]
    d_id = [0]

    def report(target_type, target_id, post, reporter, reason, detail, days, status="OPEN", decided=None):
        r_id[0] += 1
        dec_by = decided[0] if decided else None
        reports.append((r_id[0], ts(days), ts(decided[2]) if decided else None, dec_by.id if dec_by else None,
                        dec_by.name if dec_by else None, decided[1] if decided else None, detail, post.id, reason,
                        reporter.id, reporter.name, status, target_id, target_type))

    def decision(target_type, target_id, action, admin, reason, closed, days):
        d_id[0] += 1
        decisions.append((d_id[0], action, admin.id, admin.name, ts(days), reason, closed, target_id, target_type))

    # restricted post: 3 reports actioned
    rr = p_restricted.restriction_reason
    for who, reason, detail, d in ((U("reporter"), "OFFENSIVE", "Insultes envers le personnel.", 9.5),
                                   (extra(4), "FALSE_INFO", None, 9.2), (extra(8), "OFFENSIVE", "Diffamation.", 9.0)):
        report("POST", p_restricted.id, p_restricted, who, reason, detail, d, "ACTIONED", (M, rr, 8))
    decision("POST", p_restricted.id, "RESTRICT", M, rr, 3, 8)
    # restored post: restricted by mistake then restored
    report("POST", p_restored.id, p_restored, extra(20), "FALSE_INFO", "Les prix annoncés sont faux.", 18, "ACTIONED",
           (A, "Avis potentiellement faux, en attente de vérification.", 17))
    decision("POST", p_restored.id, "RESTRICT", A, "Avis potentiellement faux, en attente de vérification.", 1, 17)
    decision("POST", p_restored.id, "RESTORE", M, "Vérifié : avis client authentique, critique mais légitime.", 0, 16)
    # open reports: fake contest (3 reporters)
    report("POST", p_reported.id, p_reported, U("reporter"), "SPAM", "Faux concours pour collecter des likes.", 1.5)
    report("POST", p_reported.id, p_reported, extra(15), "SPAM", None, 1.2)
    report("POST", p_reported.id, p_reported, extra(17), "FALSE_INFO", "L'hôtel n'organise aucun concours.", 0.8)
    # dismissed report
    report("POST", p_dismissed.id, p_dismissed, extra(21), "OFFENSIVE", "Moquerie envers les Tunisois.", 10, "DISMISSED",
           (A, "Simple débat humoristique, rien d'offensant.", 9))
    decision("POST", p_dismissed.id, "DISMISS", A, "Simple débat humoristique, rien d'offensant.", 1, 9)
    # restricted comment
    report("COMMENT", c_rude, p_comments, extra(10), "OFFENSIVE", "Insulte les membres.", 5.5, "ACTIONED",
           (M, "Insultes envers les membres.", 5))
    report("COMMENT", c_rude, p_comments, U("reporter"), "OFFENSIVE", None, 5.3, "ACTIONED", (M, "Insultes envers les membres.", 5))
    decision("COMMENT", c_rude, "RESTRICT", M, "Insultes envers les membres.", 2, 5)
    # open comment report
    report("COMMENT", c_spam, p_comments, U("reporter"), "SPAM", "Publicité pour un compte Instagram.", 4)
    # open report on the hidden-on-wall advert (also visible in the feed)
    advert = next(p for p in POSTS if p.title == "Publicité déguisée (masquée sur le mur)")
    report("POST", advert.id, advert, U("reporter"), "SPAM", "Code promo et lien vers un site externe.", 5)
    insert("reports", ["id", "created_at", "decided_at", "decided_by", "decided_by_name", "decision_reason", "detail",
                       "post_id", "reason", "reporter_id", "reporter_name", "status", "target_id", "target_type"], reports)
    insert("moderation_decisions", ["id", "action", "actor_id", "actor_name", "created_at", "reason", "reports_closed",
                                    "target_id", "target_type"], decisions)

    # ------------------------------------------------------------------ business
    w(f"\n-- =========================== {db['business']} ===========================")
    w(f"USE {db['business']};")
    for t in ("business_audit", "wall_visibility_override", "page_member", "verification_request", "business_page"):
        w(f"TRUNCATE TABLE {t};")
    page_rows, member_rows, req_rows, audit = [], [], [], []
    m_id = 0

    def aud(action, page_id, request_id, post_id, actor, reason, at):
        audit.append((len(audit) + 1, action, actor.id, actor.name, at, page_id, post_id, reason, request_id))

    for pg in PAGES:
        owner = U(pg["owner"])
        submitted, verified = ts(pg["days"] + 2), ts(pg["days"])
        req_rows.append((pg["id"], pg["contact"], submitted, verified, A.id, A.name, None, pg["evidence"], pg["loc"],
                         pg["id"], pg["name"], owner.id, owner.name, "APPROVED"))
        page_rows.append((pg["id"], pg["loc"], pg["address"], verified, pg["description"], pg["email"], pg["loc"],
                          pg["name"], pg["hours"], pg["phone"], pg["id"], "ACTIVE", verified + timedelta(hours=3),
                          verified, A.id, pg["website"]))
        m_id += 1
        member_rows.append((m_id, verified, pg["id"], "OWNER", owner.id, owner.name))
        for ed in pg["editors"]:
            m_id += 1
            member_rows.append((m_id, verified + timedelta(days=1), pg["id"], "EDITOR", U(ed).id, U(ed).name))
        aud("REQUEST_SUBMITTED", None, pg["id"], None, owner, None, submitted)
        aud("REQUEST_APPROVED", pg["id"], pg["id"], None, A, None, verified)
        aud("PAGE_UPDATED", pg["id"], None, None, owner, None, verified + timedelta(hours=3))
    for r in REQUESTS_EXTRA:
        who = U(r["requester"])
        decided = r["status"] == "REJECTED"
        req_rows.append((r["id"], r["contact"], ts(r["days"]), ts(r["days"] - 1) if decided else None,
                         A.id if decided else None, A.name if decided else None, r["reason"], r["evidence"], r["loc"],
                         None, r["proposed"], who.id, who.name, r["status"]))
        aud("REQUEST_SUBMITTED", None, r["id"], None, who, None, ts(r["days"]))
        if decided:
            aud("REQUEST_REJECTED", None, r["id"], None, A, r["reason"], ts(r["days"] - 1))
    insert("verification_request", ["id", "contact", "created_at", "decided_at", "decided_by", "decided_by_name",
                                    "decision_reason", "evidence", "location_id", "page_id", "proposed_name",
                                    "requester_id", "requester_name", "status"], req_rows)
    insert("business_page", ["id", "active_location_id", "address", "created_at", "description", "email", "location_id",
                             "name", "opening_hours", "phone", "request_id", "status", "updated_at", "verified_at",
                             "verified_by", "website"], page_rows)
    insert("page_member", ["id", "added_at", "page_id", "role", "user_id", "user_name"], member_rows)

    # wall overrides on the Café des Délices page (page 1)
    advert_post = next(p for p in POSTS if p.title == "Publicité déguisée (masquée sur le mur)")
    music_post = next(p for p in POSTS if p.title == "Musique trop forte (masquée puis réaffichée)")
    dup_post = next(p for p in POSTS if p.title == "Bambalouni au Café des Nattes (contesté une fois)")
    mehdi = U("rep_cafe")
    overrides = [
        (1, mehdi.id, mehdi.name, ts(5), 1, 1, advert_post.id, "Publicité"),
        (2, mehdi.id, mehdi.name, ts(3), 0, 1, music_post.id, None),
    ]
    aud("POST_HIDDEN", 1, None, advert_post.id, mehdi, "Publicité", ts(5))
    aud("POST_HIDDEN", 1, None, music_post.id, mehdi, "Avis sur un autre soir, à vérifier", ts(4))
    aud("POST_UNHIDDEN", 1, None, music_post.id, mehdi, None, ts(3))
    insert("wall_visibility_override", ["id", "actor_id", "actor_name", "changed_at", "hidden", "page_id", "post_id",
                                        "reason"], overrides)
    insert("business_audit", ["id", "action", "actor_id", "actor_name", "created_at", "page_id", "post_id", "reason",
                              "request_id"], audit)

    w("\nSET FOREIGN_KEY_CHECKS = @OLD_FK;")
    w(f"-- Fin : {len(USERS)} comptes, {len(LOCATIONS)} lieux, {len(POSTS)} publications, {len(COMMENTS)} commentaires, "
      f"{a_id} associations, {len(PAGES)} pages, {len(reports)} signalements, {len(MODULES)} modules.")
    return "\n".join(out) + "\n"


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("--prefix", default="tounsiguide_")
    ap.add_argument("--out", default=None)
    args = ap.parse_args()
    import os
    here = os.path.dirname(os.path.abspath(__file__))
    out = args.out or os.path.join(here, "01_wipe_and_seed.sql")
    with open(out, "w", encoding="utf-8", newline="\n") as f:
        f.write(build(args.prefix))
    print(f"written {out}: {len(USERS)} users, {len(LOCATIONS)} places, {len(POSTS)} posts, {len(COMMENTS)} comments")
    for post in POSTS:
        for a in post.assocs:
            if post.title:
                print(f"  {post.id} {post.title[:45]:45} loc {a.location_id:>2} {a.origin:7} {a.status:9} score {a.score:>3}"
                      f"{' forced' if a.forced else ''}{' (post hidden)' if a.post_deleted else ''}")
