package dev.imka.forumsaintek.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.imka.forumsaintek.domain.model.Subforum

@Entity(tableName = "subforums")
data class SubforumEntity(
    @PrimaryKey val id: String,
    val name: String,
    val slug: String,
    val description: String,
    val threadCount: Int,
    val cachedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): Subforum = Subforum(
        id = id,
        name = name,
        slug = slug,
        description = description,
        threadCount = threadCount
    )

    companion object {
        fun fromDomain(subforum: Subforum): SubforumEntity = SubforumEntity(
            id = subforum.id,
            name = subforum.name,
            slug = subforum.slug,
            description = subforum.description,
            threadCount = subforum.threadCount
        )
    }
}
