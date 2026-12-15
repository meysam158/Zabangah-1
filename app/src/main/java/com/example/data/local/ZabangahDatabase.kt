package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserAccountEntity::class,
        LessonProgressEntity::class,
        VocabularyMasteryEntity::class,
        PlacementHistoryEntity::class,
        StudySessionEntity::class,
        CommunityPostEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ZabangahDatabase : RoomDatabase() {
    abstract fun zabangahDao(): ZabangahDao

    companion object {
        @Volatile
        private var INSTANCE: ZabangahDatabase? = null

        fun getInstance(context: Context): ZabangahDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ZabangahDatabase::class.java,
                    "zabangah_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
