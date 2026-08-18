package dev.imka.forumsaintek.domain.model

data class Thread(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val imageUrl: String? = null,
    val isAnonymous: Boolean = false,
    val createdAt: String = "",
    val author: User? = null,
    val subforum: Subforum? = null,
    val voteCount: Int = 0,
    val userVote: VoteType? = null,
    val commentCount: Int = 0
)
