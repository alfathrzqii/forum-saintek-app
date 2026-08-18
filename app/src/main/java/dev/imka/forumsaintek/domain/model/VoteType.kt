package dev.imka.forumsaintek.domain.model

enum class VoteType {
    UPVOTE,
    DOWNVOTE;

    companion object {
        fun fromString(value: String?): VoteType? = when (value?.uppercase()) {
            "UPVOTE" -> UPVOTE
            "DOWNVOTE" -> DOWNVOTE
            else -> null
        }
    }
}
