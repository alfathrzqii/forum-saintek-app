package dev.imka.forumsaintek.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.imka.forumsaintek.data.local.entity.SubforumEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubforumDao {

    @Query("SELECT * FROM subforums ORDER BY name ASC")
    fun getAllSubforumsFlow(): Flow<List<SubforumEntity>>

    @Query("SELECT * FROM subforums WHERE slug = :slug LIMIT 1")
    suspend fun getSubforumBySlug(slug: String): SubforumEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubforums(subforums: List<SubforumEntity>)

    @Query("DELETE FROM subforums")
    suspend fun clearAllSubforums()
}
