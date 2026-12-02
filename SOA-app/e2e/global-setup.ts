import { seedTestDatabases } from './scripts/db.mjs';
import { KEYCLOAK_URL } from './scripts/config.mjs';

/** Removes BUSINESS_REP from lina@tounsiguide.test in Keycloak so repeated E2E runs start clean. */
async function resetKeycloakTestRoles() {
  const tokenRes = await fetch(`${KEYCLOAK_URL}/realms/tounsiguide/protocol/openid-connect/token`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: new URLSearchParams({
      grant_type: 'client_credentials',
      client_id: 'tounsiguide-backend',
      client_secret: process.env.KEYCLOAK_BACKEND_SECRET ?? 'dev-only-keycloak-backend-secret',
    }),
  });
  if (!tokenRes.ok) return;
  const { access_token: token } = (await tokenRes.json()) as { access_token: string };
  const headers = { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' };

  const usersRes = await fetch(`${KEYCLOAK_URL}/admin/realms/tounsiguide/users?email=lina@tounsiguide.test&exact=true`, { headers });
  if (!usersRes.ok) return;
  const users = (await usersRes.json()) as Array<{ id: string }>;
  const lina = users[0];
  if (!lina) return;

  const rolesRes = await fetch(`${KEYCLOAK_URL}/admin/realms/tounsiguide/users/${lina.id}/role-mappings/realm`, { headers });
  if (!rolesRes.ok) return;
  const roles = (await rolesRes.json()) as Array<{ id: string; name: string }>;
  const repRole = roles.find(r => r.name === 'BUSINESS_REP');
  if (!repRole) return;

  await fetch(`${KEYCLOAK_URL}/admin/realms/tounsiguide/users/${lina.id}/role-mappings/realm`, {
    method: 'DELETE',
    headers,
    body: JSON.stringify([repRole]),
  });
}

/** Runs once the services are up (Flyway has built the schemas): loads the Sprint 3 test data set. */
export default async function globalSetup() {
  seedTestDatabases();
  await resetKeycloakTestRoles();
}
