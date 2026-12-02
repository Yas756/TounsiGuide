package com.tounsiguide.mobile.ui.screens.create

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tounsiguide.mobile.R
import com.tounsiguide.mobile.ui.AppViewModelProvider

@Composable
fun CreatePostScreen(
    onPostCreated: (Long) -> Unit,
    viewModel: CreatePostViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState = viewModel.uiState
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = uiState.content,
            onValueChange = viewModel::onContentChange,
            label = { Text(stringResource(R.string.post_content)) },
            supportingText = { Text("${uiState.content.length} / ${CreatePostViewModel.MAX_LENGTH}") },
            isError = uiState.errorRes != null,
            minLines = 5,
            modifier = Modifier.fillMaxWidth()
        )
        if (uiState.errorRes != null) {
            Text(stringResource(uiState.errorRes), color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { viewModel.publish(onPostCreated) },
            enabled = !uiState.isSending,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (uiState.isSending) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.create_post))
            }
        }
    }
}
