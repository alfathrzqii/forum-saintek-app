package dev.imka.forumsaintek.data.repository

import dev.imka.forumsaintek.data.api.ForumApiService
import dev.imka.forumsaintek.data.model.VoteRequest
import dev.imka.forumsaintek.domain.model.VoteType
import org.json.JSONObject

class VoteRepository(
    private val apiService: ForumApiService
) {
    suspend fun voteThread(threadId: String, voteType: VoteType): Result<Unit> {
        return try {
            val response = apiService.toggleVote(
                VoteRequest(
                    type = voteType.name,
                    threadId = threadId
                )
            )

            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string()) ?: "Failed to vote thread"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun voteComment(commentId: String, voteType: VoteType): Result<Unit> {
        return try {
            val response = apiService.toggleVote(
                VoteRequest(
                    type = voteType.name,
                    commentId = commentId
                )
            )

            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string()) ?: "Failed to vote comment"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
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
