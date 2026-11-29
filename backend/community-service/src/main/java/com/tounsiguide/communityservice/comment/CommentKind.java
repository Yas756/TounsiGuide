package com.tounsiguide.communityservice.comment;

/** What a comment is in the discussion. */
public enum CommentKind {
    /** A normal comment or reply. */
    COMMENT,
    /** The post author asks for more precision about a suggested place (a reply under the suggestion comment). */
    PRECISION_REQUEST,
    /** A reply to a precision request (set by the server when the parent is a PRECISION_REQUEST). */
    PRECISION_RESPONSE
}
