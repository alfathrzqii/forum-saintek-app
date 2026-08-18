package dev.imka.forumsaintek.data.model

import com.google.gson.annotations.SerializedName

data class ThreadCountDto(
    @SerializedName("comments") val comments: Int? = 0,
    @SerializedName("votes") val votes: Int? = 0
)

data class ThreadDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("content") val content: String? = null,
    @SerializedName("imageUrl") val imageUrl: String? = null,
    @SerializedName("isAnonymous") val isAnonymous: Boolean? = false,
    @SerializedName("authorId") val authorId: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("author") val author: UserDto? = null,
    @SerializedName("subforum") val subforum: SubforumDto? = null,
    @SerializedName("voteCount") val voteCount: Int? = 0,
    @SerializedName("userVote") val userVote: String? = null,
    @SerializedName("_count") val count: ThreadCountDto? = null,
    @SerializedName("comments") val comments: List<CommentDto>? = null
)

data class ThreadDetailData(
    @SerializedName("thread") val thread: ThreadDto? = null
)

data class CreateThreadRequest(
    @SerializedName("title") val title: String,
    @SerializedName("content") val content: String,
    @SerializedName("subforumSlug") val subforumSlug: String,
    @SerializedName("isAnonymous") val isAnonymous: Boolean = false,
    @SerializedName("imageUrl") val imageUrl: String? = null
)

data class CreateThreadResultDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("title") val title: String? = null
)
