package com.baghammai.rivatask.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.baghammai.rivatask.data.local.dao.SubtaskDao
import com.baghammai.rivatask.data.local.dao.TaskDao
import com.baghammai.rivatask.data.local.entity.SubtaskEntity
import com.baghammai.rivatask.data.local.entity.TaskEntity

@Database(
    entities = [
        TaskEntity::class,
        SubtaskEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RivaTaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun subtaskDao(): SubtaskDao

    companion object {
        private const val DATABASE_NAME = "rivatask.db"

        @Volatile
        private var INSTANCE: RivaTaskDatabase? = null

        fun getInstance(context: Context): RivaTaskDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RivaTaskDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
