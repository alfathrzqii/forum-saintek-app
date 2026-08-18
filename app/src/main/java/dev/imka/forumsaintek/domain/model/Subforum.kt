package dev.imka.forumsaintek.domain.model

data class Subforum(
    val id: String = "",
    val name: String = "",
    val slug: String = "",
    val description: String = "",
    val threadCount: Int = 0
)
