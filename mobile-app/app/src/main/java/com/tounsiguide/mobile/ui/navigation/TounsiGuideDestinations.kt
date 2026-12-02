package com.tounsiguide.mobile.ui.navigation

/**
 * All the routes of the app (Navigation Compose, Unit 4).
 * Routes with a parameter use the "name/{arg}" syntax; the helper functions build the real route, e.g. "post/12".
 */
object TounsiGuideDestinations {
    const val LOGIN = "login"
    const val FEED = "feed"
    const val SEARCH = "search"
    const val CREATE_POST = "create_post"
    const val PROFILE = "profile"

    const val POST_ID_ARG = "postId"
    const val POST_DETAIL = "post/{$POST_ID_ARG}"
    fun postDetailRoute(postId: Long) = "post/$postId"

    const val LOCATION_ID_ARG = "locationId"
    const val PLACE_POSTS = "place/{$LOCATION_ID_ARG}"
    fun placePostsRoute(locationId: Long) = "place/$locationId"
}
