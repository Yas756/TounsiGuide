package com.tounsiguide.mobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tounsiguide.mobile.data.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** App-wide state read from DataStore: are we logged in, which theme, which name. */
data class AppUiState(
    val isReady: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isDarkMode: Boolean = false,
    val displayName: String = ""
)

/** ViewModel of the app shell (top bar, menu, theme). Turns the DataStore Flow into a StateFlow for Compose. */
class AppViewModel(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<AppUiState> = userPreferencesRepository.userPreferences
        .map { preferences ->
            AppUiState(
                isReady = true,
                isLoggedIn = preferences.isLoggedIn,
                isDarkMode = preferences.isDarkMode,
                displayName = preferences.displayName ?: ""
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppUiState()
        )

    fun setDarkMode(isDarkMode: Boolean) {
        viewModelScope.launch { userPreferencesRepository.saveDarkMode(isDarkMode) }
    }

    fun logout() {
        viewModelScope.launch { userPreferencesRepository.clearSession() }
    }
}
