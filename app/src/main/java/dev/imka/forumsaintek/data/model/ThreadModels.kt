package dev.imka.forumsaintek.data.model

import com.google.gson.annotations.SerializedName

data class ThreadCountDto(
    @SerializedName("comments") val comments: Int? = 0
)

data class ThreadDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("content") val content: String,
    @SerializedName("imageUrl") val imageUrl: String? = null,
    @SerializedName("isAnonymous") val isAnonymous: Boolean = false,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("author") val author: UserDto? = null,
    @SerializedName("subforum") val subforum: SubforumDto? = null,
    @SerializedName("voteCount") val voteCount: Int = 0,
    @SerializedName("userVote") val userVote: String? = null, // "UPVOTE", "DOWNVOTE", or null
    @SerializedName("_count") val count: ThreadCountDto? = null,
    @SerializedName("comments") val comments: List<CommentDto>? = null
)

data class ThreadDetailData(
    @SerializedName("thread") val thread: ThreadDto
)

data class CreateThreadRequest(
    @SerializedName("title") val title: String,
    @SerializedName("content") val content: String,
    @SerializedName("subforumSlug") val subforumSlug: String,
    @SerializedName("isAnonymous") val isAnonymous: Boolean = false,
    @SerializedName("imageUrl") val imageUrl: String? = null
)

data class CreateThreadResultDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String? = null
)
