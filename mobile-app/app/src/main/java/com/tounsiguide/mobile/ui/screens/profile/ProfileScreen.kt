package com.tounsiguide.mobile.ui.screens.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tounsiguide.mobile.R
import com.tounsiguide.mobile.model.User
import com.tounsiguide.mobile.ui.AppViewModelProvider
import com.tounsiguide.mobile.ui.components.ErrorScreen
import com.tounsiguide.mobile.ui.components.LoadingScreen
import com.tounsiguide.mobile.ui.components.formatDate

/**
 * Profile + settings. The dark-mode value is hoisted: it comes from the AppViewModel (DataStore)
 * and the switch only sends the new value back up.
 */
@Composable
fun ProfileScreen(
    isDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    Column(Modifier.padding(16.dp)) {
        when (val state = viewModel.uiState) {
            is ProfileUiState.Loading -> LoadingScreen(Modifier.height(200.dp))
            is ProfileUiState.Error -> ErrorScreen(R.string.network_error, viewModel::loadProfile, Modifier.height(200.dp))
            is ProfileUiState.Success -> UserCard(state.user)
        }
        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Text(stringResource(R.string.dark_mode), modifier = Modifier.weight(1f))
            Switch(checked = isDarkMode, onCheckedChange = onDarkModeChange)
        }
    }
}

@Composable
fun UserCard(user: User, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.AccountCircle, contentDescription = null, modifier = Modifier.size(80.dp))
            Text(user.displayName, style = MaterialTheme.typography.headlineSmall)
            Text(user.email, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Text("${stringResource(R.string.roles)} : ${user.roles.joinToString(", ")}")
            Text("${stringResource(R.string.member_since)} : ${formatDate(user.createdAt).take(10)}")
        }
    }
}
