package dev.imka.forumsaintek.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.imka.forumsaintek.data.local.entity.ThreadEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ThreadDao {

    @Query("SELECT * FROM threads ORDER BY cachedAt DESC")
    fun getAllThreadsFlow(): Flow<List<ThreadEntity>>

    @Query("SELECT * FROM threads WHERE subforumSlug = :subforumSlug ORDER BY cachedAt DESC")
    fun getThreadsBySubforumFlow(subforumSlug: String): Flow<List<ThreadEntity>>

    @Query("SELECT * FROM threads WHERE isAnonymous = 1 ORDER BY cachedAt DESC")
    fun getAnonymousThreadsFlow(): Flow<List<ThreadEntity>>

    @Query("SELECT * FROM threads WHERE id = :id LIMIT 1")
    suspend fun getThreadById(id: String): ThreadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThreads(threads: List<ThreadEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThread(thread: ThreadEntity)

    @Query("DELETE FROM threads WHERE id = :id")
    suspend fun deleteThreadById(id: String)

    @Query("DELETE FROM threads")
    suspend fun clearAllThreads()
}
