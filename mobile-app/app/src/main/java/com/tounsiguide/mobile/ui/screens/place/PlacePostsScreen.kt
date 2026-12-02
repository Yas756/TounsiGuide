package com.tounsiguide.mobile.ui.screens.place

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tounsiguide.mobile.R
import com.tounsiguide.mobile.model.Location
import com.tounsiguide.mobile.ui.AppViewModelProvider
import com.tounsiguide.mobile.ui.components.ErrorScreen
import com.tounsiguide.mobile.ui.components.LoadingScreen
import com.tounsiguide.mobile.ui.components.PostCard

@Composable
fun PlacePostsScreen(
    onPostClick: (Long) -> Unit,
    viewModel: PlacePostsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    when (val state = viewModel.uiState) {
        is PlacePostsUiState.Loading -> LoadingScreen()
        is PlacePostsUiState.Error -> ErrorScreen(R.string.network_error, onRetry = viewModel::loadPlace)
        is PlacePostsUiState.Success -> LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { PlaceHeader(state.location) }
            if (state.posts.isEmpty()) {
                item { Text(stringResource(R.string.no_posts_for_place)) }
            }
            items(items = state.posts, key = { post -> post.id }) { post ->
                PostCard(post = post, onClick = { onPostClick(post.id) })
            }
        }
    }
}

@Composable
fun PlaceHeader(location: Location, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(location.name, style = MaterialTheme.typography.headlineSmall)
            Text(listOfNotNull(location.city, location.category).joinToString(" · "))
            if (location.address != null) {
                Text(location.address, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
