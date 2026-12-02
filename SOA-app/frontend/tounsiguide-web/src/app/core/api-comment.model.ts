import { ApiMedia } from './api-media.model';

/** Comment as returned by the Community Service (through the Gateway). */
export interface ApiComment {
  id: number;
  postId: number;
  content: string;
  authorId: string;
  authorName: string;
  /** At most one photo or video. Older backends may leave it out. */
  media?: ApiMedia[];
  createdAt: string;
  updatedAt: string;
  /** PUBLISHED, or RESTRICTED by an Admin (only Admins and the comment's author receive those). */
  publicationStatus?: 'PUBLISHED' | 'RESTRICTED';
  /** The comment this one replies to; null for a top-level comment. */
  parentId?: number | null;
  /** COMMENT, PRECISION_REQUEST (the post author asks the suggester) or PRECISION_RESPONSE (an answer to it). */
  kind?: CommentKind;
}

export type CommentKind = 'COMMENT' | 'PRECISION_REQUEST' | 'PRECISION_RESPONSE';

export const COMMENT_KIND_LABEL: Record<CommentKind, string | null> = {
  COMMENT: null,
  PRECISION_REQUEST: 'Demande de précision',
  PRECISION_RESPONSE: 'Réponse à la demande de précision',
};

/** Body for POST and PUT /api/v1/posts/{postId}/comments. */
export interface CommentRequest {
  content: string;
  /** Ids from POST /api/v1/media. Left out on update = keep the current media. */
  mediaIds?: string[];
  /** Reply to this comment (create only). */
  parentId?: number | null;
}
