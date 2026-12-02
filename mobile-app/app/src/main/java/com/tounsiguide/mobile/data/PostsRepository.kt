package com.tounsiguide.mobile.data

import com.tounsiguide.mobile.model.Comment
import com.tounsiguide.mobile.model.CreateCommentRequest
import com.tounsiguide.mobile.model.CreatePostRequest
import com.tounsiguide.mobile.model.PageResponse
import com.tounsiguide.mobile.model.Post
import com.tounsiguide.mobile.network.TounsiGuideApiService

/**
 * Repository: the single source of post data for the ViewModels.
 * The ViewModels do not know Retrofit; they only call these functions (separation of concerns, Unit 5).
 */
interface PostsRepository {
    suspend fun getPosts(page: Int, size: Int): PageResponse<Post>
    suspend fun getPost(postId: Long): Post
    suspend fun getComments(postId: Long): List<Comment>
    suspend fun getPostsOfLocation(locationId: Long): List<Post>
    suspend fun createPost(content: String): Post
    suspend fun createComment(postId: Long, content: String): Comment
}

class NetworkPostsRepository(
    private val apiService: TounsiGuideApiService,
    private val userPreferencesRepository: UserPreferencesRepository
) : PostsRepository {

    override suspend fun getPosts(page: Int, size: Int): PageResponse<Post> = apiService.getPosts(page, size)

    override suspend fun getPost(postId: Long): Post = apiService.getPost(postId)

    override suspend fun getComments(postId: Long): List<Comment> = apiService.getComments(postId)

    /** Two calls: the place gives the ids of its posts, then we load those posts in one batch call. */
    override suspend fun getPostsOfLocation(locationId: Long): List<Post> {
        val ids = apiService.getPostIdsOfLocation(locationId).content
        if (ids.isEmpty()) return emptyList()
        return apiService.getPostsByIds(ids.joinToString(","))
    }

    override suspend fun createPost(content: String): Post =
        apiService.createPost(userPreferencesRepository.authorizationHeader(), CreatePostRequest(content))

    override suspend fun createComment(postId: Long, content: String): Comment =
        apiService.createComment(
            userPreferencesRepository.authorizationHeader(),
            postId,
            CreateCommentRequest(content)
        )
}
