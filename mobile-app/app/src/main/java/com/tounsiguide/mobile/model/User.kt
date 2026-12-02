package com.tounsiguide.mobile.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The logged-in account (GET /api/v1/users/me). */
@Serializable
data class User(
    val id: String,
    val email: String,
    val displayName: String,
    val roles: List<String> = emptyList(),
    val createdAt: String? = null
)

/** Keycloak answer to the login request. JSON names use snake_case, so we map them with @SerialName. */
@Serializable
data class TokenResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("expires_in") val expiresIn: Long,
    @SerialName("token_type") val tokenType: String = "Bearer"
)
