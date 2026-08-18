package dev.imka.forumsaintek.domain.model

data class Comment(
    val id: String = "",
    val content: String = "",
    val author: User? = null,
    val threadId: String? = null,
    val parentId: String? = null,
    val replies: List<Comment> = emptyList(),
    val voteCount: Int = 0,
    val userVote: VoteType? = null,
    val createdAt: String? = null
)
