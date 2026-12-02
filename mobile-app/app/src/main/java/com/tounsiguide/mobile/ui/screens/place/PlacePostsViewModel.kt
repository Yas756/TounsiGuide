package com.tounsiguide.mobile.ui.screens.place

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tounsiguide.mobile.data.LocationsRepository
import com.tounsiguide.mobile.data.PostsRepository
import com.tounsiguide.mobile.model.Location
import com.tounsiguide.mobile.model.Post
import com.tounsiguide.mobile.ui.navigation.TounsiGuideDestinations
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface PlacePostsUiState {
    data class Success(val location: Location, val posts: List<Post>) : PlacePostsUiState
    object Error : PlacePostsUiState
    object Loading : PlacePostsUiState
}

/** A place and its confirmed posts. locationId comes from the route "place/{locationId}". */
class PlacePostsViewModel(
    savedStateHandle: SavedStateHandle,
    private val postsRepository: PostsRepository,
    private val locationsRepository: LocationsRepository
) : ViewModel() {

    private val locationId: Long = checkNotNull(savedStateHandle[TounsiGuideDestinations.LOCATION_ID_ARG])

    var uiState: PlacePostsUiState by mutableStateOf(PlacePostsUiState.Loading)
        private set

    init {
        loadPlace()
    }

    fun loadPlace() {
        viewModelScope.launch {
            uiState = PlacePostsUiState.Loading
            uiState = try {
                val location = locationsRepository.getLocation(locationId)
                val posts = postsRepository.getPostsOfLocation(locationId)
                PlacePostsUiState.Success(location, posts)
            } catch (e: IOException) {
                PlacePostsUiState.Error
            } catch (e: HttpException) {
                PlacePostsUiState.Error
            }
        }
    }
}
