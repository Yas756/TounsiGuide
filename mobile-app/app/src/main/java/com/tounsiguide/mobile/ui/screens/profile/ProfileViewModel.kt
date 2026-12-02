package com.tounsiguide.mobile.ui.screens.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tounsiguide.mobile.data.AuthRepository
import com.tounsiguide.mobile.model.User
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface ProfileUiState {
    data class Success(val user: User) : ProfileUiState
    object Error : ProfileUiState
    object Loading : ProfileUiState
}

/** Reads the account of the logged-in user: GET /api/v1/users/me with the JWT. */
class ProfileViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var uiState: ProfileUiState by mutableStateOf(ProfileUiState.Loading)
        private set

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            uiState = ProfileUiState.Loading
            uiState = try {
                ProfileUiState.Success(authRepository.getMe())
            } catch (e: HttpException) {
                if (e.code() == 401) authRepository.logout()
                ProfileUiState.Error
            } catch (e: IOException) {
                ProfileUiState.Error
            }
        }
    }
}
