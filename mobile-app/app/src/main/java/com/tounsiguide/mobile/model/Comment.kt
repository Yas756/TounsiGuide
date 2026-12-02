package com.tounsiguide.mobile.model

import kotlinx.serialization.Serializable

/** A comment of a post (GET /api/v1/posts/{id}/comments). */
@Serializable
data class Comment(
    val id: Long,
    val postId: Long,
    val content: String,
    val authorName: String? = null,
    val createdAt: String? = null
)

/** Body of POST /api/v1/posts/{id}/comments. */
@Serializable
data class CreateCommentRequest(
    val content: String
)
