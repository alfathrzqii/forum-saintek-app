package dev.imka.forumsaintek.data.model

import com.google.gson.annotations.SerializedName

data class VoteRequest(
    @SerializedName("type") val type: String, // "UPVOTE" or "DOWNVOTE"
    @SerializedName("threadId") val threadId: String? = null,
    @SerializedName("commentId") val commentId: String? = null
)
