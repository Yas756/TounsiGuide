package com.tounsiguide.communityservice.notification;

/** Why a member is notified. New features add a value here; the table stores the name. */
public enum NotificationType {
    /** The post author asks the member who suggested a place for more precision. */
    PRECISION_REQUEST,
    /** Someone answered the post author's precision request. */
    PRECISION_RESPONSE,
    /** Someone replied to the member's comment. */
    COMMENT_REPLY,
    /** Someone commented on the member's post. */
    POST_COMMENT
}
