package com.tounsiguide.mobile.ui.screens.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tounsiguide.mobile.R
import com.tounsiguide.mobile.model.Post
import com.tounsiguide.mobile.ui.AppViewModelProvider
import com.tounsiguide.mobile.ui.components.EmptyScreen
import com.tounsiguide.mobile.ui.components.ErrorScreen
import com.tounsiguide.mobile.ui.components.LoadingScreen
import com.tounsiguide.mobile.ui.components.PostCard

/** Feed screen: chooses what to draw from the UiState. */
@Composable
fun FeedScreen(
    onPostClick: (Long) -> Unit,
    viewModel: FeedViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    when (val state = viewModel.feedUiState) {
        is FeedUiState.Loading -> LoadingScreen()
        is FeedUiState.Error -> ErrorScreen(R.string.network_error, onRetry = viewModel::getPosts)
        is FeedUiState.Success ->
            if (state.posts.isEmpty()) {
                EmptyScreen(R.string.empty_list)
            } else {
                PostList(
                    posts = state.posts,
                    showLoadMore = !state.isLastPage,
                    isLoadingMore = state.isLoadingMore,
                    onPostClick = onPostClick,
                    onLoadMore = viewModel::loadMore,
                    onRefresh = viewModel::getPosts
                )
            }
    }
}

/** LazyColumn: only the visible cards are composed, so long lists stay fast (Unit 3). */
@Composable
fun PostList(
    posts: List<Post>,
    showLoadMore: Boolean,
    isLoadingMore: Boolean,
    onPostClick: (Long) -> Unit,
    onLoadMore: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Reloads the first page (e.g. to see a post we just published).
        item {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                TextButton(onClick = onRefresh) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Text(stringResource(R.string.refresh))
                }
            }
        }
        // key = id: Compose can follow each item when the list changes.
        items(items = posts, key = { post -> post.id }) { post ->
            PostCard(post = post, onClick = { onPostClick(post.id) })
        }
        if (showLoadMore) {
            item {
                Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                    if (isLoadingMore) {
                        CircularProgressIndicator()
                    } else {
                        OutlinedButton(onClick = onLoadMore) { Text(stringResource(R.string.load_more)) }
                    }
                }
            }
        }
    }
}
