package com.tounsiguide.mobile.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.tounsiguide.mobile.network.ApiConfig
import com.tounsiguide.mobile.network.KeycloakApiService
import com.tounsiguide.mobile.network.TounsiGuideApiService
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit

/**
 * Manual dependency injection (course Unit 5, "Add repository and Manual DI").
 * The container creates each object once and gives it to the classes that need it.
 */
interface AppContainer {
    val userPreferencesRepository: UserPreferencesRepository
    val authRepository: AuthRepository
    val postsRepository: PostsRepository
    val locationsRepository: LocationsRepository
}

class DefaultAppContainer(dataStore: DataStore<Preferences>) : AppContainer {

    /** The backend sends more fields than we use: unknown keys are ignored instead of failing. */
    private val json = Json { ignoreUnknownKeys = true }

    private val gatewayRetrofit: Retrofit = Retrofit.Builder()
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .baseUrl(ApiConfig.GATEWAY_URL)
        .build()

    private val keycloakRetrofit: Retrofit = Retrofit.Builder()
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .baseUrl(ApiConfig.KEYCLOAK_URL)
        .build()

    private val apiService: TounsiGuideApiService by lazy {
        gatewayRetrofit.create(TounsiGuideApiService::class.java)
    }

    private val keycloakApiService: KeycloakApiService by lazy {
        keycloakRetrofit.create(KeycloakApiService::class.java)
    }

    override val userPreferencesRepository: UserPreferencesRepository = UserPreferencesRepository(dataStore)

    override val authRepository: AuthRepository by lazy {
        NetworkAuthRepository(keycloakApiService, apiService, userPreferencesRepository)
    }

    override val postsRepository: PostsRepository by lazy {
        NetworkPostsRepository(apiService, userPreferencesRepository)
    }

    override val locationsRepository: LocationsRepository by lazy {
        NetworkLocationsRepository(apiService)
    }
}
