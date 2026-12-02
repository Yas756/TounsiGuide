#!/usr/bin/env python3
"""
Reads seeded users and roles from docs/test-data/01_wipe_and_seed.sql and updates
docker/keycloak/tounsiguide-realm.json so every test user in Keycloak has the exact
same UUID (sub) and realm roles as in tounsiguide_identity.

Usage:
  python docker/keycloak/generate_users.py
"""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SEED_SQL = ROOT / "docs" / "test-data" / "01_wipe_and_seed.sql"
REALM_JSON = Path(__file__).resolve().parent / "tounsiguide-realm.json"
DEFAULT_PASSWORD = "Test1234!"

USER_ROW_RE = re.compile(
    r"\('([0-9a-f-]+)',\s*'[^']*',\s*'((?:[^']|'')*)',\s*'([^']+)',\s*(\d+),\s*'[^']*'\)"
)
ROLE_ROW_RE = re.compile(
    r"\('([0-9a-f-]+)',\s*'([A-Z_]+)'\)"
)


def parse_seed(sql_text: str):
    users_section = sql_text.split("INSERT INTO users")[1].split("INSERT INTO user_roles")[0]
    roles_section = sql_text.split("INSERT INTO user_roles")[1].split("-- ===")[0]

    roles_by_user: dict[str, list[str]] = {}
    for uid, role in ROLE_ROW_RE.findall(roles_section):
        roles_by_user.setdefault(uid, []).append(role)

    users = []
    for uid, raw_name, email, enabled in USER_ROW_RE.findall(users_section):
        display_name = raw_name.replace("''", "'").strip()
        parts = display_name.split(" ", 1)
        first_name = parts[0]
        last_name = parts[1] if len(parts) > 1 else ""
        users.append({
            "id": uid,
            "username": email,
            "email": email,
            "emailVerified": True,
            "enabled": enabled == "1",
            "firstName": first_name,
            "lastName": last_name,
            "credentials": [
                {
                    "type": "password",
                    "value": DEFAULT_PASSWORD,
                    "temporary": False,
                }
            ],
            "realmRoles": roles_by_user.get(uid, ["MEMBER"]),
        })
    return users


def main():
    sql_text = SEED_SQL.read_text(encoding="utf-8")
    seed_users = parse_seed(sql_text)

    realm = json.loads(REALM_JSON.read_text(encoding="utf-8"))
    service_accounts = [
        u for u in realm.get("users", [])
        if u.get("serviceAccountClientId")
    ]
    realm["users"] = seed_users + service_accounts

    REALM_JSON.write_text(
        json.dumps(realm, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8",
    )
    print(f"Updated {REALM_JSON.name} with {len(seed_users)} seeded users and {len(service_accounts)} service account(s).")


if __name__ == "__main__":
    main()
