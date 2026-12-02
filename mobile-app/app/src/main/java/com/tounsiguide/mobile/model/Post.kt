package com.tounsiguide.mobile.model

import kotlinx.serialization.Serializable

/** A post as returned by GET /api/v1/posts (only the fields the app displays). */
@Serializable
data class Post(
    val id: Long,
    val content: String,
    val authorName: String? = null,
    val locationId: Long? = null,
    val createdAt: String? = null,
    val media: List<Media> = emptyList()
)

/** A photo or video attached to a post. `url` is a relative path on the gateway. */
@Serializable
data class Media(
    val id: String,
    val type: String,
    val url: String
)

/** Body of POST /api/v1/posts. */
@Serializable
data class CreatePostRequest(
    val content: String,
    val locationId: Long? = null
)
