package com.tounsiguide.mobile.ui.screens.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tounsiguide.mobile.R
import com.tounsiguide.mobile.data.AuthRepository
import com.tounsiguide.mobile.data.LocationsRepository
import com.tounsiguide.mobile.data.PostsRepository
import com.tounsiguide.mobile.model.Comment
import com.tounsiguide.mobile.model.Location
import com.tounsiguide.mobile.model.Post
import com.tounsiguide.mobile.ui.navigation.TounsiGuideDestinations
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface PostDetailUiState {
    data class Success(val post: Post, val location: Location?, val comments: List<Comment>) : PostDetailUiState
    object Error : PostDetailUiState
    object Loading : PostDetailUiState
}

/**
 * Detail of one post. The postId comes from the navigation route "post/{postId}":
 * Navigation Compose puts the route arguments in the SavedStateHandle of this ViewModel.
 */
class PostDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val postsRepository: PostsRepository,
    private val locationsRepository: LocationsRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val postId: Long = checkNotNull(savedStateHandle[TounsiGuideDestinations.POST_ID_ARG])

    var uiState: PostDetailUiState by mutableStateOf(PostDetailUiState.Loading)
        private set

    /** Text typed in the comment field. */
    var commentText by mutableStateOf("")
        private set

    var isSendingComment by mutableStateOf(false)
        private set

    /** String resource id of the error under the comment field, or null. */
    var commentErrorRes by mutableStateOf<Int?>(null)
        private set

    init {
        loadPost()
    }

    fun loadPost() {
        viewModelScope.launch {
            uiState = PostDetailUiState.Loading
            uiState = try {
                val post = postsRepository.getPost(postId)
                val comments = postsRepository.getComments(postId)
                // The post only stores the id of its place: we ask the location service for the name.
                val location = post.locationId?.let { locationsRepository.getLocation(it) }
                PostDetailUiState.Success(post, location, comments)
            } catch (e: IOException) {
                PostDetailUiState.Error
            } catch (e: HttpException) {
                PostDetailUiState.Error
            }
        }
    }

    fun onCommentTextChange(value: String) {
        commentText = value
        commentErrorRes = null
    }

    /** POST the comment with the JWT, then add it at the end of the list without reloading everything. */
    fun sendComment() {
        val current = uiState as? PostDetailUiState.Success ?: return
        val text = commentText.trim()
        if (text.isEmpty()) return
        if (text.length > 1000) {
            commentErrorRes = R.string.content_too_long
            return
        }
        isSendingComment = true
        viewModelScope.launch {
            try {
                val comment = postsRepository.createComment(postId, text)
                uiState = current.copy(comments = current.comments + comment)
                commentText = ""
            } catch (e: HttpException) {
                if (e.code() == 401) {
                    // Token expired or invalid: end the session, the app goes back to the login screen.
                    authRepository.logout()
                }
                commentErrorRes = if (e.code() == 401) R.string.session_expired else R.string.network_error
            } catch (e: IOException) {
                commentErrorRes = R.string.network_error
            }
            isSendingComment = false
        }
    }
}
