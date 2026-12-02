package com.tounsiguide.mobile.model

import kotlinx.serialization.Serializable

/** One page of results, as the backend sends it for paginated lists. Generic: PageResponse<Post>, PageResponse<Long>. */
@Serializable
data class PageResponse<T>(
    val content: List<T>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int
)
