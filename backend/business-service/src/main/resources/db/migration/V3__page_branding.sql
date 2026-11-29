-- Official page customization: logo, cover banner and background (ids of community-service media uploaded with
-- ?purpose=PAGE_LOGO|PAGE_COVER|PAGE_BACKGROUND), theme and background colours (#RRGGBB) and a short tagline.
-- Every column is optional (null = default look).
ALTER TABLE `business_page`
  ADD COLUMN `logo_media_id` varchar(36) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  ADD COLUMN `cover_media_id` varchar(36) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  ADD COLUMN `background_media_id` varchar(36) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  ADD COLUMN `theme_color` varchar(7) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  ADD COLUMN `background_color` varchar(7) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  ADD COLUMN `tagline` varchar(160) COLLATE utf8mb4_unicode_ci DEFAULT NULL;

-- New history action for branding changes.
ALTER TABLE `business_audit`
  MODIFY COLUMN `action` enum('PAGE_BRANDING_UPDATED','PAGE_UPDATED','POST_HIDDEN','POST_UNHIDDEN','REQUEST_APPROVED',
    'REQUEST_REJECTED','REQUEST_SUBMITTED') COLLATE utf8mb4_unicode_ci NOT NULL;
