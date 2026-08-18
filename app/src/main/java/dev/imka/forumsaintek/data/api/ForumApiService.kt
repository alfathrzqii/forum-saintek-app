package dev.imka.forumsaintek.data.api

import dev.imka.forumsaintek.data.model.ApiResponse
import dev.imka.forumsaintek.data.model.AuthTokensDto
import dev.imka.forumsaintek.data.model.CommentDto
import dev.imka.forumsaintek.data.model.CreateCommentRequest
import dev.imka.forumsaintek.data.model.CreateThreadRequest
import dev.imka.forumsaintek.data.model.CreateThreadResultDto
import dev.imka.forumsaintek.data.model.LoginRequest
import dev.imka.forumsaintek.data.model.RefreshTokenRequest
import dev.imka.forumsaintek.data.model.RegisterRequest
import dev.imka.forumsaintek.data.model.RegisterResultDto
import dev.imka.forumsaintek.data.model.SubforumDetailData
import dev.imka.forumsaintek.data.model.SubforumDto
import dev.imka.forumsaintek.data.model.ThreadDetailData
import dev.imka.forumsaintek.data.model.ThreadDto
import dev.imka.forumsaintek.data.model.UserProfileData
import dev.imka.forumsaintek.data.model.VoteRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ForumApiService {

    // --- Authentication ---
    @POST("authentications")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ApiResponse<AuthTokensDto>>

    @PUT("authentications")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<ApiResponse<AuthTokensDto>>

    @HTTP(method = "DELETE", path = "authentications", hasBody = true)
    suspend fun logout(
        @Body request: RefreshTokenRequest
    ): Response<ApiResponse<Unit>>

    // --- Users ---
    @POST("users")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<RegisterResultDto>>

    @GET("users/me")
    suspend fun getCurrentUser(): Response<ApiResponse<UserProfileData>>

    // --- Subforums ---
    @GET("subforums")
    suspend fun getSubforums(): Response<ApiResponse<List<SubforumDto>>>

    @GET("subforums/{slug}")
    suspend fun getSubforumBySlug(
        @Path("slug") slug: String
    ): Response<ApiResponse<SubforumDetailData>>

    // --- Threads ---
    @GET("threads")
    suspend fun getThreads(
        @Query("subforum") subforumSlug: String? = null,
        @Query("sort") sort: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<ThreadDto>>>

    @GET("threads/{id}")
    suspend fun getThreadById(
        @Path("id") threadId: String
    ): Response<ApiResponse<ThreadDetailData>>

    @POST("threads")
    suspend fun createThread(
        @Body request: CreateThreadRequest
    ): Response<ApiResponse<CreateThreadResultDto>>

    @DELETE("threads/{id}")
    suspend fun deleteThread(
        @Path("id") threadId: String
    ): Response<ApiResponse<Unit>>

    // --- Comments ---
    @POST("threads/{id}/comments")
    suspend fun addComment(
        @Path("id") threadId: String,
        @Body request: CreateCommentRequest
    ): Response<ApiResponse<CommentDto>>

    @DELETE("comments/{id}")
    suspend fun deleteComment(
        @Path("id") commentId: String
    ): Response<ApiResponse<Unit>>

    // --- Votes ---
    @POST("votes")
    suspend fun toggleVote(
        @Body request: VoteRequest
    ): Response<ApiResponse<Unit>>
}
