package dev.imka.forumsaintek.data.model

import com.google.gson.annotations.SerializedName

data class CommentDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("content") val content: String? = null,
    @SerializedName("author") val author: UserDto? = null,
    @SerializedName("authorId") val authorId: String? = null,
    @SerializedName("threadId") val threadId: String? = null,
    @SerializedName("parentId") val parentId: String? = null,
    @SerializedName("replies") val replies: List<CommentDto>? = emptyList(),
    @SerializedName("voteCount") val voteCount: Int? = 0,
    @SerializedName("_count") val count: ThreadCountDto? = null,
    @SerializedName("userVote") val userVote: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null
)

data class CreateCommentRequest(
    @SerializedName("content") val content: String,
    @SerializedName("threadId") val threadId: String,
    @SerializedName("parentId") val parentId: String? = null
)
