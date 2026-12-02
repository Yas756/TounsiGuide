package com.tounsiguide.mobile.network

import com.tounsiguide.mobile.model.Comment
import com.tounsiguide.mobile.model.CreateCommentRequest
import com.tounsiguide.mobile.model.CreatePostRequest
import com.tounsiguide.mobile.model.Location
import com.tounsiguide.mobile.model.PageResponse
import com.tounsiguide.mobile.model.Post
import com.tounsiguide.mobile.model.User
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit interface for the API Gateway (port 8080).
 * Each function is a `suspend` function: it is called from a coroutine (viewModelScope) and never blocks the UI.
 * Protected endpoints receive the JWT through the `Authorization` header ("Bearer <token>").
 */
interface TounsiGuideApiService {

    /** Feed: one page of published posts, newest first. */
    @GET("api/v1/posts")
    suspend fun getPosts(
        @Query("page") page: Int,
        @Query("size") size: Int
    ): PageResponse<Post>

    /** One post (path parameter). */
    @GET("api/v1/posts/{postId}")
    suspend fun getPost(@Path("postId") postId: Long): Post

    /** Several posts at once, ids separated by commas ("3,1,2"). */
    @GET("api/v1/posts/batch")
    suspend fun getPostsByIds(@Query("ids") ids: String): List<Post>

    /** Comments of a post. */
    @GET("api/v1/posts/{postId}/comments")
    suspend fun getComments(@Path("postId") postId: Long): List<Comment>

    /** Create a post (needs a logged-in user). */
    @POST("api/v1/posts")
    suspend fun createPost(
        @Header("Authorization") authorization: String,
        @Body request: CreatePostRequest
    ): Post

    /** Add a comment (needs a logged-in user). */
    @POST("api/v1/posts/{postId}/comments")
    suspend fun createComment(
        @Header("Authorization") authorization: String,
        @Path("postId") postId: Long,
        @Body request: CreateCommentRequest
    ): Comment

    /** Search the place directory by name, alias or city. */
    @GET("api/v1/locations")
    suspend fun searchLocations(
        @Query("query") query: String,
        @Query("limit") limit: Int = 20
    ): List<Location>

    /** One place. */
    @GET("api/v1/locations/{locationId}")
    suspend fun getLocation(@Path("locationId") locationId: Long): Location

    /** Ids of the posts confirmed for a place (the place "wall"). */
    @GET("api/v1/locations/{locationId}/posts")
    suspend fun getPostIdsOfLocation(
        @Path("locationId") locationId: Long,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageResponse<Long>

    /** The logged-in user's account. */
    @GET("api/v1/users/me")
    suspend fun getMe(@Header("Authorization") authorization: String): User
}
