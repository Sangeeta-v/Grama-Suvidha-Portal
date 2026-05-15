package com.gramasuvidha

import android.app.Application
import com.gramasuvidha.data.local.AppDatabase
import com.gramasuvidha.data.repository.ProjectRepository

class GramaSuvidhaApp : Application() {

    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { ProjectRepository(database.projectDao(), this) }

    override fun onCreate() {
        super.onCreate()
        // Initialization if needed
    }
}
