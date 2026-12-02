package com.tounsiguide.mobile.network

import com.tounsiguide.mobile.model.TokenResponse
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Retrofit interface for Keycloak (port 8180), the identity provider of the backend.
 * Login = OAuth2 "password" grant: we send e-mail + password as a form, Keycloak answers with a JWT access token.
 */
interface KeycloakApiService {

    @FormUrlEncoded
    @POST("realms/{realm}/protocol/openid-connect/token")
    suspend fun login(
        @Path("realm") realm: String,
        @Field("client_id") clientId: String,
        @Field("grant_type") grantType: String,
        @Field("username") username: String,
        @Field("password") password: String
    ): TokenResponse
}
