package com.tounsiguide.mobile.ui.screens.create

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tounsiguide.mobile.R
import com.tounsiguide.mobile.data.AuthRepository
import com.tounsiguide.mobile.data.PostsRepository
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class CreatePostUiState(
    val content: String = "",
    val isSending: Boolean = false,
    @StringRes val errorRes: Int? = null
)

class CreatePostViewModel(
    private val postsRepository: PostsRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    var uiState by mutableStateOf(CreatePostUiState())
        private set

    fun onContentChange(value: String) {
        uiState = uiState.copy(content = value, errorRes = null)
    }

    /** Same rules as the backend (not blank, max 2000 characters), checked before sending. */
    fun publish(onSuccess: (Long) -> Unit) {
        val text = uiState.content.trim()
        when {
            text.isEmpty() -> uiState = uiState.copy(errorRes = R.string.content_required)
            text.length > MAX_LENGTH -> uiState = uiState.copy(errorRes = R.string.content_too_long)
            else -> {
                uiState = uiState.copy(isSending = true, errorRes = null)
                viewModelScope.launch {
                    uiState = try {
                        val post = postsRepository.createPost(text)
                        onSuccess(post.id)
                        CreatePostUiState()
                    } catch (e: HttpException) {
                        if (e.code() == 401) authRepository.logout()
                        uiState.copy(
                            isSending = false,
                            errorRes = if (e.code() == 401) R.string.session_expired else R.string.network_error
                        )
                    } catch (e: IOException) {
                        uiState.copy(isSending = false, errorRes = R.string.network_error)
                    }
                }
            }
        }
    }

    companion object {
        const val MAX_LENGTH = 2000
    }
}
