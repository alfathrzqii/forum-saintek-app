package dev.imka.forumsaintek.data.repository

import dev.imka.forumsaintek.data.api.ForumApiService
import dev.imka.forumsaintek.data.model.CommentDto
import dev.imka.forumsaintek.data.model.CreateCommentRequest
import dev.imka.forumsaintek.domain.model.Comment
import dev.imka.forumsaintek.domain.model.User
import dev.imka.forumsaintek.domain.model.VoteType
import org.json.JSONObject
import java.util.UUID

class CommentRepository(
    private val apiService: ForumApiService
) {
    suspend fun addComment(
        threadId: String,
        content: String,
        parentId: String? = null
    ): Result<Comment> {
        return try {
            val response = apiService.addComment(
                threadId = threadId,
                request = CreateCommentRequest(content = content, parentId = parentId)
            )

            if (response.isSuccessful && response.body()?.data != null) {
                val dto = response.body()!!.data!!
                Result.success(commentDtoToDomain(dto))
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string()) ?: "Failed to post comment"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteComment(commentId: String): Result<Unit> {
        return try {
            val response = apiService.deleteComment(commentId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string()) ?: "Failed to delete comment"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun commentDtoToDomain(dto: CommentDto): Comment {
        val author = dto.author?.let {
            User(
                id = it.id ?: "",
                username = it.username ?: "Anonymous",
                fullName = it.fullName ?: it.username ?: "Anonymous",
                email = it.email ?: "",
                prodi = it.prodi ?: "",
                role = it.role ?: "USER",
                createdAt = it.createdAt ?: ""
            )
        }

        val replies = (dto.replies ?: emptyList()).map { commentDtoToDomain(it) }

        return Comment(
            id = dto.id ?: UUID.randomUUID().toString(),
            content = dto.content ?: "",
            author = author,
            threadId = dto.threadId,
            parentId = dto.parentId,
            replies = replies,
            voteCount = dto.voteCount ?: 0,
            userVote = VoteType.fromString(dto.userVote),
            createdAt = dto.createdAt
        )
    }

    private fun parseErrorMessage(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null
        return try {
            val json = JSONObject(errorBody)
            json.optString("message").takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            null
        }
    }
}
