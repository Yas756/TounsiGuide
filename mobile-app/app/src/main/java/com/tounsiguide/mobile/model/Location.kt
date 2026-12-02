package com.tounsiguide.mobile.model

import kotlinx.serialization.Serializable

/** A place of the directory (GET /api/v1/locations). */
@Serializable
data class Location(
    val id: Long,
    val name: String,
    val city: String? = null,
    val address: String? = null,
    val category: String? = null
)
