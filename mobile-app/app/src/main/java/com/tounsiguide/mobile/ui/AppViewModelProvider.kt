package com.tounsiguide.mobile.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tounsiguide.mobile.TounsiGuideApplication
import com.tounsiguide.mobile.ui.screens.create.CreatePostViewModel
import com.tounsiguide.mobile.ui.screens.detail.PostDetailViewModel
import com.tounsiguide.mobile.ui.screens.feed.FeedViewModel
import com.tounsiguide.mobile.ui.screens.login.LoginViewModel
import com.tounsiguide.mobile.ui.screens.place.PlacePostsViewModel
import com.tounsiguide.mobile.ui.screens.profile.ProfileViewModel
import com.tounsiguide.mobile.ui.screens.search.SearchViewModel

/**
 * Factory that builds every ViewModel with its repositories (same pattern as the course "Inventory" app).
 * A ViewModel cannot receive constructor parameters by itself: this factory takes them from the AppContainer.
 * createSavedStateHandle() gives the navigation arguments (postId, locationId) to the detail ViewModels.
 */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            AppViewModel(tounsiGuideApplication().container.userPreferencesRepository)
        }
        initializer {
            LoginViewModel(tounsiGuideApplication().container.authRepository)
        }
        initializer {
            FeedViewModel(tounsiGuideApplication().container.postsRepository)
        }
        initializer {
            PostDetailViewModel(
                createSavedStateHandle(),
                tounsiGuideApplication().container.postsRepository,
                tounsiGuideApplication().container.locationsRepository,
                tounsiGuideApplication().container.authRepository
            )
        }
        initializer {
            SearchViewModel(tounsiGuideApplication().container.locationsRepository)
        }
        initializer {
            PlacePostsViewModel(
                createSavedStateHandle(),
                tounsiGuideApplication().container.postsRepository,
                tounsiGuideApplication().container.locationsRepository
            )
        }
        initializer {
            CreatePostViewModel(
                tounsiGuideApplication().container.postsRepository,
                tounsiGuideApplication().container.authRepository
            )
        }
        initializer {
            ProfileViewModel(tounsiGuideApplication().container.authRepository)
        }
    }
}

/** Gets our Application object from the factory's CreationExtras. */
fun CreationExtras.tounsiGuideApplication(): TounsiGuideApplication =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as TounsiGuideApplication)
