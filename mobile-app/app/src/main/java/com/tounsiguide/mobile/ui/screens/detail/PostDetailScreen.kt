package com.tounsiguide.mobile.ui.screens.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tounsiguide.mobile.R
import com.tounsiguide.mobile.model.Comment
import com.tounsiguide.mobile.ui.AppViewModelProvider
import com.tounsiguide.mobile.ui.components.ErrorScreen
import com.tounsiguide.mobile.ui.components.LoadingScreen
import com.tounsiguide.mobile.ui.components.PostCard
import com.tounsiguide.mobile.ui.components.formatDate

@Composable
fun PostDetailScreen(
    onLocationClick: (Long) -> Unit,
    viewModel: PostDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    when (val state = viewModel.uiState) {
        is PostDetailUiState.Loading -> LoadingScreen()
        is PostDetailUiState.Error -> ErrorScreen(R.string.network_error, onRetry = viewModel::loadPost)
        is PostDetailUiState.Success -> Column(Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    PostCard(post = state.post, onClick = {}, maxLines = Int.MAX_VALUE)
                }
                // Clickable place chip: navigation with a parameter to the place screen.
                if (state.location != null) {
                    item {
                        AssistChip(
                            onClick = { onLocationClick(state.location.id) },
                            label = { Text("${state.location.name} · ${state.location.city ?: ""}") },
                            leadingIcon = { Icon(Icons.Filled.Place, contentDescription = stringResource(R.string.see_place)) }
                        )
                    }
                }
                item {
                    Text(
                        text = stringResource(R.string.comments) + " (${state.comments.size})",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                if (state.comments.isEmpty()) {
                    item { Text(stringResource(R.string.no_comments)) }
                }
                items(items = state.comments, key = { comment -> comment.id }) { comment ->
                    CommentItem(comment)
                }
            }
            HorizontalDivider()
            CommentInput(
                text = viewModel.commentText,
                onTextChange = viewModel::onCommentTextChange,
                onSend = viewModel::sendComment,
                isSending = viewModel.isSendingComment,
                errorRes = viewModel.commentErrorRes
            )
        }
    }
}

@Composable
fun CommentItem(comment: Comment, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row {
                Text(comment.authorName ?: "—", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.weight(1f))
                Text(formatDate(comment.createdAt), style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(4.dp))
            Text(comment.content, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun CommentInput(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    isSending: Boolean,
    errorRes: Int?,
    modifier: Modifier = Modifier
) {
    Column(modifier.padding(8.dp)) {
        if (errorRes != null) {
            Text(stringResource(errorRes), color = MaterialTheme.colorScheme.error)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                placeholder = { Text(stringResource(R.string.add_comment)) },
                modifier = Modifier.weight(1f),
                maxLines = 3
            )
            IconButton(onClick = onSend, enabled = !isSending && text.isNotBlank()) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = stringResource(R.string.send))
            }
        }
    }
}
