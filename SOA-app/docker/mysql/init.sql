-- TounsiGuide – MySQL init script (Phase 2 Docker stack)
-- Creates all four service databases on first container start.
-- The root password is set via MYSQL_ROOT_PASSWORD in docker-compose.yml.

CREATE DATABASE IF NOT EXISTS tounsiguide_identity  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS tounsiguide_community CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS tounsiguide_location  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS tounsiguide_business  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
