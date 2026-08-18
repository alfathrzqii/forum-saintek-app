package dev.imka.forumsaintek.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import dev.imka.forumsaintek.data.local.dao.SubforumDao
import dev.imka.forumsaintek.data.local.dao.ThreadDao
import dev.imka.forumsaintek.data.local.entity.SubforumEntity
import dev.imka.forumsaintek.data.local.entity.ThreadEntity

@Database(
    entities = [ThreadEntity::class, SubforumEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ForumDatabase : RoomDatabase() {
    abstract fun threadDao(): ThreadDao
    abstract fun subforumDao(): SubforumDao

    companion object {
        @Volatile
        private var INSTANCE: ForumDatabase? = null

        fun getInstance(context: Context): ForumDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ForumDatabase::class.java,
                    "forum_saintek.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
