package com.tounsiguide.mobile.data

import com.tounsiguide.mobile.model.User
import com.tounsiguide.mobile.network.ApiConfig
import com.tounsiguide.mobile.network.KeycloakApiService
import com.tounsiguide.mobile.network.TounsiGuideApiService

/** Login, logout and current account. */
interface AuthRepository {
    suspend fun login(email: String, password: String)
    suspend fun getMe(): User
    suspend fun logout()
}

class NetworkAuthRepository(
    private val keycloakApiService: KeycloakApiService,
    private val apiService: TounsiGuideApiService,
    private val userPreferencesRepository: UserPreferencesRepository
) : AuthRepository {

    /** 1) ask Keycloak for a token, 2) save it in DataStore, 3) read the user's name through the gateway. */
    override suspend fun login(email: String, password: String) {
        val tokenResponse = keycloakApiService.login(
            realm = ApiConfig.REALM,
            clientId = ApiConfig.CLIENT_ID,
            grantType = "password",
            username = email,
            password = password
        )
        userPreferencesRepository.saveSession(tokenResponse.accessToken, tokenResponse.expiresIn, email)
        try {
            userPreferencesRepository.saveDisplayName(getMe().displayName)
        } catch (e: Exception) {
            // The name is only cosmetic: if /users/me fails we keep the e-mail as name.
        }
    }

    override suspend fun getMe(): User =
        apiService.getMe(userPreferencesRepository.authorizationHeader())

    override suspend fun logout() = userPreferencesRepository.clearSession()
}
