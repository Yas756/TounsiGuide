package com.tounsiguide.mobile.ui.screens.feed

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tounsiguide.mobile.data.PostsRepository
import com.tounsiguide.mobile.model.Post
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/** The three states of a network screen (same idea as MarsUiState in the course). */
sealed interface FeedUiState {
    data class Success(
        val posts: List<Post>,
        val currentPage: Int,
        val isLastPage: Boolean,
        val isLoadingMore: Boolean = false
    ) : FeedUiState
    object Error : FeedUiState
    object Loading : FeedUiState
}

class FeedViewModel(private val postsRepository: PostsRepository) : ViewModel() {

    var feedUiState: FeedUiState by mutableStateOf(FeedUiState.Loading)
        private set

    /** Called as soon as the ViewModel is created, so the list loads when the screen opens. */
    init {
        getPosts()
    }

    /** Loads the first page (also used by "Refresh" and "Retry"). */
    fun getPosts() {
        viewModelScope.launch {
            feedUiState = FeedUiState.Loading
            feedUiState = try {
                val page = postsRepository.getPosts(page = 0, size = PAGE_SIZE)
                FeedUiState.Success(
                    posts = page.content,
                    currentPage = 0,
                    isLastPage = page.page + 1 >= page.totalPages
                )
            } catch (e: IOException) {
                FeedUiState.Error
            } catch (e: HttpException) {
                FeedUiState.Error
            }
        }
    }

    /** Loads the next page and adds it at the end of the list ("Load more" button). */
    fun loadMore() {
        val current = feedUiState as? FeedUiState.Success ?: return
        if (current.isLastPage || current.isLoadingMore) return
        feedUiState = current.copy(isLoadingMore = true)
        viewModelScope.launch {
            feedUiState = try {
                val nextPage = postsRepository.getPosts(page = current.currentPage + 1, size = PAGE_SIZE)
                current.copy(
                    posts = current.posts + nextPage.content,
                    currentPage = nextPage.page,
                    isLastPage = nextPage.page + 1 >= nextPage.totalPages,
                    isLoadingMore = false
                )
            } catch (e: IOException) {
                current.copy(isLoadingMore = false)
            } catch (e: HttpException) {
                current.copy(isLoadingMore = false)
            }
        }
    }

    private companion object {
        const val PAGE_SIZE = 10
    }
}
