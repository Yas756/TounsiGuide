package com.tounsiguide.mobile.ui.screens.login

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tounsiguide.mobile.R
import com.tounsiguide.mobile.data.AuthRepository
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/** Everything the login screen shows. */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    @StringRes val errorRes: Int? = null
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onEmailChange(value: String) {
        uiState = uiState.copy(email = value, errorRes = null)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, errorRes = null)
    }

    fun login(onSuccess: () -> Unit) {
        if (uiState.email.isBlank() || uiState.password.isBlank()) {
            uiState = uiState.copy(errorRes = R.string.fields_required)
            return
        }
        uiState = uiState.copy(isLoading = true, errorRes = null)
        viewModelScope.launch {
            uiState = try {
                authRepository.login(uiState.email.trim(), uiState.password)
                onSuccess()
                uiState.copy(isLoading = false, password = "")
            } catch (e: HttpException) {
                // 401 from Keycloak = wrong e-mail or password.
                uiState.copy(isLoading = false, errorRes = R.string.login_failed)
            } catch (e: IOException) {
                // No answer at all = server unreachable (Wi-Fi, IP, firewall).
                uiState.copy(isLoading = false, errorRes = R.string.network_error)
            }
        }
    }
}
