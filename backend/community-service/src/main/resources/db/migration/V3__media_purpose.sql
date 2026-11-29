-- Profile pictures and official page images: a media uploaded with ?purpose=AVATAR|PAGE_LOGO|PAGE_COVER|PAGE_BACKGROUND.
-- Null = a photo or video of a post or comment (unchanged). Purpose media are never removed by the cleanup job
-- and can never be attached to a post or a comment.
ALTER TABLE `media`
  ADD COLUMN `purpose` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL;
