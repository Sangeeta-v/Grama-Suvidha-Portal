package com.gramasuvidha.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.gramasuvidha.data.model.IssueReportEntity
import com.gramasuvidha.data.model.ProjectEntity
import com.gramasuvidha.data.model.RatingEntity

@Database(entities = [ProjectEntity::class, RatingEntity::class, IssueReportEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun projectDao(): ProjectDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "grama_suvidha_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
