package dev.imka.forumsaintek.data.repository

import dev.imka.forumsaintek.data.api.ForumApiService
import dev.imka.forumsaintek.data.local.dao.ThreadDao
import dev.imka.forumsaintek.data.local.entity.ThreadEntity
import dev.imka.forumsaintek.data.model.CommentDto
import dev.imka.forumsaintek.data.model.CreateThreadRequest
import dev.imka.forumsaintek.data.model.ThreadDto
import dev.imka.forumsaintek.domain.model.Comment
import dev.imka.forumsaintek.domain.model.Subforum
import dev.imka.forumsaintek.domain.model.Thread
import dev.imka.forumsaintek.domain.model.User
import dev.imka.forumsaintek.domain.model.VoteType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.util.UUID

class ThreadRepository(
    private val apiService: ForumApiService,
    private val threadDao: ThreadDao
) {
    fun getCachedThreadsFlow(): Flow<List<Thread>> {
        return threadDao.getAllThreadsFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getCachedAnonymousThreadsFlow(): Flow<List<Thread>> {
        return threadDao.getAnonymousThreadsFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getCachedSubforumThreadsFlow(subforumSlug: String): Flow<List<Thread>> {
        return threadDao.getThreadsBySubforumFlow(subforumSlug).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun refreshThreads(
        subforumSlug: String? = null,
        sort: String? = null,
        search: String? = null
    ): Result<List<Thread>> {
        return try {
            val response = apiService.getThreads(
                subforumSlug = subforumSlug,
                sort = sort,
                search = search
            )

            if (response.isSuccessful && response.body()?.data != null) {
                val dtos = response.body()!!.data!!
                val threads = dtos.map { dtoToDomain(it) }

                // Cache in Room if this is general list
                if (search.isNullOrBlank()) {
                    val entities = threads.map { ThreadEntity.fromDomain(it) }
                    threadDao.insertThreads(entities)
                }

                Result.success(threads)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string()) ?: "Failed to fetch threads"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getThreadDetail(threadId: String): Result<Pair<Thread, List<Comment>>> {
        return try {
            val threadResponse = apiService.getThreadById(threadId)
            if (threadResponse.isSuccessful && threadResponse.body()?.data != null) {
                val threadDto = threadResponse.body()!!.data!!
                val domainThread = dtoToDomain(threadDto)

                // Update single thread in room
                threadDao.insertThread(ThreadEntity.fromDomain(domainThread))

                // Fetch comments from /comments/thread/{threadId}
                val commentsResponse = apiService.getThreadComments(threadId)
                val domainComments = if (commentsResponse.isSuccessful && commentsResponse.body()?.data != null) {
                    commentsResponse.body()!!.data!!.map { commentDtoToDomain(it) }
                } else {
                    emptyList()
                }

                Result.success(Pair(domainThread, domainComments))
            } else {
                val errorMsg = parseErrorMessage(threadResponse.errorBody()?.string()) ?: "Thread tidak ditemukan"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createThread(
        title: String,
        content: String,
        subforumSlug: String,
        isAnonymous: Boolean = false,
        imageUrl: String? = null
    ): Result<String> {
        return try {
            val response = apiService.createThread(
                CreateThreadRequest(
                    title = title,
                    content = content,
                    subforumSlug = subforumSlug,
                    isAnonymous = isAnonymous,
                    imageUrl = imageUrl
                )
            )

            if (response.isSuccessful && response.body()?.data != null) {
                val newId = response.body()!!.data!!.id ?: UUID.randomUUID().toString()
                Result.success(newId)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string()) ?: "Failed to create thread"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteThread(threadId: String): Result<Unit> {
        return try {
            val response = apiService.deleteThread(threadId)
            if (response.isSuccessful) {
                threadDao.deleteThreadById(threadId)
                Result.success(Unit)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string()) ?: "Failed to delete thread"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun dtoToDomain(dto: ThreadDto): Thread {
        val author = dto.author?.let {
            User(
                id = it.id ?: dto.authorId ?: "",
                username = it.username ?: "Anonymous",
                fullName = it.fullName ?: it.username ?: "Anonymous",
                email = it.email ?: "",
                prodi = it.prodi ?: "",
                role = it.role ?: "USER",
                createdAt = it.createdAt ?: ""
            )
        }

        val subforum = dto.subforum?.let {
            Subforum(
                id = it.id ?: it.slug ?: "",
                name = it.name ?: it.slug ?: "",
                slug = it.slug ?: "",
                description = it.description ?: "",
                threadCount = it.count?.threads ?: 0
            )
        }

        val votes = dto.count?.votes ?: dto.voteCount ?: 0

        return Thread(
            id = dto.id ?: UUID.randomUUID().toString(),
            title = dto.title ?: "",
            content = dto.content ?: "",
            imageUrl = dto.imageUrl,
            isAnonymous = dto.isAnonymous ?: false,
            createdAt = dto.createdAt ?: "",
            author = author,
            subforum = subforum,
            voteCount = votes,
            userVote = VoteType.fromString(dto.userVote),
            commentCount = dto.count?.comments ?: (dto.comments?.size ?: 0)
        )
    }

    private fun commentDtoToDomain(dto: CommentDto): Comment {
        val author = dto.author?.let {
            User(
                id = it.id ?: dto.authorId ?: "",
                username = it.username ?: "Anonymous",
                fullName = it.fullName ?: it.username ?: "Anonymous",
                email = it.email ?: "",
                prodi = it.prodi ?: "",
                role = it.role ?: "USER",
                createdAt = it.createdAt ?: ""
            )
        }

        val replies = (dto.replies ?: emptyList()).map { commentDtoToDomain(it) }
        val votes = dto.count?.votes ?: dto.voteCount ?: 0

        return Comment(
            id = dto.id ?: UUID.randomUUID().toString(),
            content = dto.content ?: "",
            author = author,
            threadId = dto.threadId,
            parentId = dto.parentId,
            replies = replies,
            voteCount = votes,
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
