package dev.imka.forumsaintek.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.imka.forumsaintek.domain.model.Subforum
import dev.imka.forumsaintek.domain.model.Thread
import dev.imka.forumsaintek.domain.model.User
import dev.imka.forumsaintek.domain.model.VoteType

@Entity(tableName = "threads")
data class ThreadEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val imageUrl: String?,
    val isAnonymous: Boolean,
    val createdAt: String,
    val authorId: String?,
    val authorUsername: String?,
    val authorFullName: String?,
    val authorProdi: String?,
    val subforumId: String?,
    val subforumName: String?,
    val subforumSlug: String?,
    val voteCount: Int,
    val userVote: String?,
    val commentCount: Int,
    val cachedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): Thread {
        val author = if (authorId != null && authorUsername != null) {
            User(
                id = authorId,
                username = authorUsername,
                fullName = authorFullName ?: authorUsername,
                email = "",
                prodi = authorProdi ?: "",
                role = "USER",
                createdAt = ""
            )
        } else null

        val subforum = if (subforumId != null && subforumSlug != null) {
            Subforum(
                id = subforumId,
                name = subforumName ?: "",
                slug = subforumSlug,
                description = "",
                threadCount = 0
            )
        } else null

        return Thread(
            id = id,
            title = title,
            content = content,
            imageUrl = imageUrl,
            isAnonymous = isAnonymous,
            createdAt = createdAt,
            author = author,
            subforum = subforum,
            voteCount = voteCount,
            userVote = VoteType.fromString(userVote),
            commentCount = commentCount
        )
    }

    companion object {
        fun fromDomain(thread: Thread): ThreadEntity {
            return ThreadEntity(
                id = thread.id,
                title = thread.title,
                content = thread.content,
                imageUrl = thread.imageUrl,
                isAnonymous = thread.isAnonymous,
                createdAt = thread.createdAt,
                authorId = thread.author?.id,
                authorUsername = thread.author?.username,
                authorFullName = thread.author?.fullName,
                authorProdi = thread.author?.prodi,
                subforumId = thread.subforum?.id,
                subforumName = thread.subforum?.name,
                subforumSlug = thread.subforum?.slug,
                voteCount = thread.voteCount,
                userVote = thread.userVote?.name,
                commentCount = thread.commentCount
            )
        }
    }
}
