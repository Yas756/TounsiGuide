-- Replies (comment hierarchy) and the kind of a comment: a normal comment, a precision request from the post
-- author on a suggested place, or an answer to such a request. Existing comments stay top-level COMMENTs.
ALTER TABLE `comments`
  ADD COLUMN `parent_id` bigint DEFAULT NULL,
  ADD COLUMN `kind` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'COMMENT',
  ADD KEY `idx_comments_parent` (`parent_id`),
  ADD CONSTRAINT `fk_comments_parent` FOREIGN KEY (`parent_id`) REFERENCES `comments` (`id`) ON DELETE CASCADE;
