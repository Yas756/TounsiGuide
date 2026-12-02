package com.tounsiguide.mobile.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tounsiguide.mobile.R
import com.tounsiguide.mobile.ui.components.LoadingScreen
import com.tounsiguide.mobile.ui.navigation.TounsiGuideDestinations
import com.tounsiguide.mobile.ui.screens.create.CreatePostScreen
import com.tounsiguide.mobile.ui.screens.detail.PostDetailScreen
import com.tounsiguide.mobile.ui.screens.feed.FeedScreen
import com.tounsiguide.mobile.ui.screens.login.LoginScreen
import com.tounsiguide.mobile.ui.screens.place.PlacePostsScreen
import com.tounsiguide.mobile.ui.screens.profile.ProfileScreen
import com.tounsiguide.mobile.ui.screens.search.SearchScreen
import com.tounsiguide.mobile.ui.theme.TounsiGuideTheme

/** One item of the bottom navigation bar. */
private data class BottomItem(val route: String, @StringRes val labelRes: Int, val icon: ImageVector)

private val bottomItems = listOf(
    BottomItem(TounsiGuideDestinations.FEED, R.string.feed, Icons.Filled.Home),
    BottomItem(TounsiGuideDestinations.SEARCH, R.string.search, Icons.Filled.Search),
    BottomItem(TounsiGuideDestinations.CREATE_POST, R.string.create_post, Icons.Filled.AddCircle)
)

/** Title shown in the top bar for each route. */
@StringRes
private fun titleFor(route: String?): Int = when (route) {
    TounsiGuideDestinations.SEARCH -> R.string.search
    TounsiGuideDestinations.CREATE_POST -> R.string.create_post
    TounsiGuideDestinations.PROFILE -> R.string.profile
    TounsiGuideDestinations.POST_DETAIL -> R.string.post_detail
    TounsiGuideDestinations.PLACE_POSTS -> R.string.place_posts
    else -> R.string.app_name
}

/**
 * Root composable: theme + Scaffold (top bar with overflow menu, bottom bar) + NavHost with every screen.
 */
@Composable
fun TounsiGuideApp(
    appViewModel: AppViewModel = viewModel(factory = AppViewModelProvider.Factory),
    navController: NavHostController = rememberNavController()
) {
    val appUiState by appViewModel.uiState.collectAsState()

    TounsiGuideTheme(darkTheme = appUiState.isDarkMode) {
        // Wait for the first DataStore read before choosing the start screen.
        if (!appUiState.isReady) {
            LoadingScreen()
            return@TounsiGuideTheme
        }

        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val isTopLevel = bottomItems.any { it.route == currentRoute } || currentRoute == TounsiGuideDestinations.PROFILE

        // Start screen chosen ONCE from DataStore: feed if a valid token is saved, login otherwise.
        val startDestination = remember {
            if (appUiState.isLoggedIn) TounsiGuideDestinations.FEED else TounsiGuideDestinations.LOGIN
        }

        // If the session ends (logout from the menu, or the server answered 401), go back to the login screen.
        LaunchedEffect(appUiState.isLoggedIn) {
            if (!appUiState.isLoggedIn && currentRoute != null && currentRoute != TounsiGuideDestinations.LOGIN) {
                navController.navigate(TounsiGuideDestinations.LOGIN) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
        }

        Scaffold(
            topBar = {
                if (currentRoute != TounsiGuideDestinations.LOGIN) {
                    TounsiGuideTopBar(
                        title = stringResource(titleFor(currentRoute)),
                        canNavigateBack = !isTopLevel && navController.previousBackStackEntry != null,
                        navigateUp = { navController.navigateUp() },
                        isDarkMode = appUiState.isDarkMode,
                        onProfileClick = { navController.navigate(TounsiGuideDestinations.PROFILE) { launchSingleTop = true } },
                        onDarkModeClick = { appViewModel.setDarkMode(!appUiState.isDarkMode) },
                        onLogoutClick = { appViewModel.logout() }
                    )
                }
            },
            bottomBar = {
                if (isTopLevel) {
                    NavigationBar {
                        bottomItems.forEach { item ->
                            NavigationBarItem(
                                selected = currentRoute == item.route,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(TounsiGuideDestinations.FEED)
                                        launchSingleTop = true
                                    }
                                },
                                icon = { Icon(item.icon, contentDescription = null) },
                                label = { Text(stringResource(item.labelRes)) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(route = TounsiGuideDestinations.LOGIN) {
                    LoginScreen(
                        onLoginSuccess = {
                            navController.navigate(TounsiGuideDestinations.FEED) {
                                popUpTo(TounsiGuideDestinations.LOGIN) { inclusive = true }
                            }
                        }
                    )
                }
                composable(route = TounsiGuideDestinations.FEED) {
                    FeedScreen(
                        onPostClick = { postId -> navController.navigate(TounsiGuideDestinations.postDetailRoute(postId)) }
                    )
                }
                composable(route = TounsiGuideDestinations.SEARCH) {
                    SearchScreen(
                        onLocationClick = { locationId ->
                            navController.navigate(TounsiGuideDestinations.placePostsRoute(locationId))
                        }
                    )
                }
                composable(route = TounsiGuideDestinations.CREATE_POST) {
                    CreatePostScreen(
                        onPostCreated = { postId ->
                            // Show the new post; the create screen is removed from the back stack.
                            navController.navigate(TounsiGuideDestinations.postDetailRoute(postId)) {
                                popUpTo(TounsiGuideDestinations.FEED)
                            }
                        }
                    )
                }
                composable(route = TounsiGuideDestinations.PROFILE) {
                    ProfileScreen(
                        isDarkMode = appUiState.isDarkMode,
                        onDarkModeChange = { appViewModel.setDarkMode(it) }
                    )
                }
                // Parameter passing: "post/{postId}" -> PostDetailViewModel reads postId from SavedStateHandle.
                composable(
                    route = TounsiGuideDestinations.POST_DETAIL,
                    arguments = listOf(navArgument(TounsiGuideDestinations.POST_ID_ARG) { type = NavType.LongType })
                ) {
                    PostDetailScreen(
                        onLocationClick = { locationId ->
                            navController.navigate(TounsiGuideDestinations.placePostsRoute(locationId))
                        }
                    )
                }
                composable(
                    route = TounsiGuideDestinations.PLACE_POSTS,
                    arguments = listOf(navArgument(TounsiGuideDestinations.LOCATION_ID_ARG) { type = NavType.LongType })
                ) {
                    PlacePostsScreen(
                        onPostClick = { postId -> navController.navigate(TounsiGuideDestinations.postDetailRoute(postId)) }
                    )
                }
            }
        }
    }
}

/** Top bar with a back arrow (on detail screens) and an overflow menu (⋮). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TounsiGuideTopBar(
    title: String,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    isDarkMode: Boolean,
    onProfileClick: () -> Unit,
    onDarkModeClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = { Text(title) },
        colors = TopAppBarDefaults.topAppBarColors(),
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                }
            }
        },
        actions = {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.more_options))
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.profile)) },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    onClick = {
                        menuExpanded = false
                        onProfileClick()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.dark_mode)) },
                    leadingIcon = { Icon(Icons.Filled.DarkMode, contentDescription = null) },
                    trailingIcon = { Checkbox(checked = isDarkMode, onCheckedChange = null) },
                    onClick = {
                        menuExpanded = false
                        onDarkModeClick()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.logout)) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                    onClick = {
                        menuExpanded = false
                        onLogoutClick()
                    }
                )
            }
        }
    )
}
