package dev.imka.forumsaintek.data.repository

import dev.imka.forumsaintek.data.api.ForumApiService
import dev.imka.forumsaintek.data.local.dao.SubforumDao
import dev.imka.forumsaintek.data.local.entity.SubforumEntity
import dev.imka.forumsaintek.data.model.SubforumDto
import dev.imka.forumsaintek.domain.model.Subforum
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

class SubforumRepository(
    private val apiService: ForumApiService,
    private val subforumDao: SubforumDao
) {
    val cachedSubforumsFlow: Flow<List<Subforum>> = subforumDao.getAllSubforumsFlow().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun refreshSubforums(): Result<List<Subforum>> {
        return try {
            val response = apiService.getSubforums()
            if (response.isSuccessful && response.body()?.data != null) {
                val dtos = response.body()!!.data!!
                val subforums = dtos.map { dtoToDomain(it) }

                subforumDao.insertSubforums(subforums.map { SubforumEntity.fromDomain(it) })
                Result.success(subforums)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string()) ?: "Failed to load subforums"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSubforumBySlug(slug: String): Result<Subforum> {
        return try {
            val response = apiService.getSubforumBySlug(slug)
            if (response.isSuccessful && response.body()?.data?.subforum != null) {
                val subforumDto = response.body()!!.data!!.subforum!!
                val subforum = Subforum(
                    id = subforumDto.id ?: subforumDto.slug ?: slug,
                    name = subforumDto.name ?: subforumDto.slug ?: slug,
                    slug = subforumDto.slug ?: slug,
                    description = subforumDto.description ?: "",
                    threadCount = subforumDto.threads?.size ?: 0
                )
                Result.success(subforum)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string()) ?: "Subforum not found"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun dtoToDomain(dto: SubforumDto): Subforum {
        return Subforum(
            id = dto.id ?: dto.slug ?: "",
            name = dto.name ?: dto.slug ?: "",
            slug = dto.slug ?: "",
            description = dto.description ?: "",
            threadCount = dto.count?.threads ?: 0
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
