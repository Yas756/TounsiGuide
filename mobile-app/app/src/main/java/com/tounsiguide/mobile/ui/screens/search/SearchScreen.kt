package com.tounsiguide.mobile.ui.screens.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tounsiguide.mobile.R
import com.tounsiguide.mobile.model.Location
import com.tounsiguide.mobile.ui.AppViewModelProvider
import com.tounsiguide.mobile.ui.components.EmptyScreen
import com.tounsiguide.mobile.ui.components.ErrorScreen
import com.tounsiguide.mobile.ui.components.LoadingScreen

@Composable
fun SearchScreen(
    onLocationClick: (Long) -> Unit,
    viewModel: SearchViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = viewModel.query,
            onValueChange = viewModel::onQueryChange,
            label = { Text(stringResource(R.string.search_hint)) },
            singleLine = true,
            trailingIcon = {
                IconButton(onClick = viewModel::search) {
                    Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.search))
                }
            },
            // The keyboard "search" key also starts the search.
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { viewModel.search() }),
            modifier = Modifier.fillMaxWidth().padding(12.dp)
        )
        when (val state = viewModel.uiState) {
            is SearchUiState.Idle -> EmptyScreen(R.string.search_prompt)
            is SearchUiState.Loading -> LoadingScreen()
            is SearchUiState.Error -> ErrorScreen(R.string.network_error, onRetry = viewModel::search)
            is SearchUiState.Success ->
                if (state.locations.isEmpty()) {
                    EmptyScreen(R.string.empty_list)
                } else {
                    LazyColumn {
                        items(items = state.locations, key = { location -> location.id }) { location ->
                            LocationItem(location = location, onClick = { onLocationClick(location.id) })
                            HorizontalDivider()
                        }
                    }
                }
        }
    }
}

@Composable
fun LocationItem(location: Location, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ListItem(
        headlineContent = { Text(location.name) },
        supportingContent = {
            Text(listOfNotNull(location.city, location.category).joinToString(" · "))
        },
        leadingContent = {
            Icon(Icons.Filled.Place, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        },
        modifier = modifier.clickable(onClick = onClick)
    )
}
