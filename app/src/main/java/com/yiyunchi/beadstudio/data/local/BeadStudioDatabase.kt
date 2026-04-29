package com.yiyunchi.beadstudio.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ProjectEntity::class, ProjectCanvasEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BeadStudioDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao

    companion object {
        fun create(context: Context): BeadStudioDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                BeadStudioDatabase::class.java,
                DATABASE_NAME
            ).build()
        }

        private const val DATABASE_NAME = "bead-studio.db"
    }
}
