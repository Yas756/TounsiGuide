-- Profile pictures: id of an AVATAR media stored by the community-service (GET /api/v1/media/{id}/file).
-- Null = no picture (the interface shows the initials).
ALTER TABLE `users`
  ADD COLUMN `avatar_media_id` varchar(36) COLLATE utf8mb4_unicode_ci DEFAULT NULL;
