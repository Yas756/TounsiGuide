package com.tounsiguide.mobile.ui.screens.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tounsiguide.mobile.data.LocationsRepository
import com.tounsiguide.mobile.model.Location
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface SearchUiState {
    object Idle : SearchUiState
    object Loading : SearchUiState
    data class Success(val locations: List<Location>) : SearchUiState
    object Error : SearchUiState
}

class SearchViewModel(private val locationsRepository: LocationsRepository) : ViewModel() {

    var query by mutableStateOf("")
        private set

    var uiState: SearchUiState by mutableStateOf(SearchUiState.Idle)
        private set

    fun onQueryChange(value: String) {
        query = value
    }

    /** Searches the place directory (needs at least 2 characters). */
    fun search() {
        val text = query.trim()
        if (text.length < 2) return
        viewModelScope.launch {
            uiState = SearchUiState.Loading
            uiState = try {
                SearchUiState.Success(locationsRepository.searchLocations(text))
            } catch (e: IOException) {
                SearchUiState.Error
            } catch (e: HttpException) {
                SearchUiState.Error
            }
        }
    }
}
