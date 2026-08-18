package dev.imka.forumsaintek.domain.model

data class User(
    val id: String = "",
    val username: String = "",
    val fullName: String = "",
    val email: String = "",
    val prodi: String = "",
    val role: String = "USER",
    val createdAt: String = ""
)
