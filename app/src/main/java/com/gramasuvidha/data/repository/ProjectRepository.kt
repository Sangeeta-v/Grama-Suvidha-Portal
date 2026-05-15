package com.gramasuvidha.data.repository

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.gramasuvidha.data.local.ProjectDao
import com.gramasuvidha.data.model.IssueReportEntity
import com.gramasuvidha.data.model.ProjectEntity
import com.gramasuvidha.data.model.RatingEntity
import kotlinx.coroutines.flow.Flow
import java.io.IOException

class ProjectRepository(private val projectDao: ProjectDao, private val context: Context) {

    val allProjects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()

    fun getProjectById(id: Int): Flow<ProjectEntity> {
        return projectDao.getProjectById(id)
    }

    suspend fun saveRating(projectId: Int, rating: Float) {
        projectDao.saveRating(RatingEntity(projectId = projectId, rating = rating))
    }

    fun getRatingForProject(projectId: Int): Flow<Float?> {
        return projectDao.getRatingForProject(projectId)
    }

    suspend fun saveIssueReport(projectId: Int, description: String) {
        projectDao.saveIssueReport(IssueReportEntity(projectId = projectId, description = description))
    }

    suspend fun loadInitialDataIfNeeded() {
        // Here we just load from JSON and insert into DB. OnConflictStrategy.REPLACE handles existing ones.
        // In a real app, we might check if DB is empty first.
        try {
            val jsonString = context.assets.open("projects.json").bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<ProjectDto>>() {}.type
            val projectsDto: List<ProjectDto> = Gson().fromJson(jsonString, listType)
            
            val entities = projectsDto.map { dto ->
                ProjectEntity(
                    id = dto.id,
                    name = dto.name,
                    status = dto.status,
                    progress = dto.progress,
                    budget = dto.budget,
                    currency = dto.currency,
                    startDate = dto.start_date,
                    expectedCompletion = dto.expected_completion,
                    description = dto.description,
                    beforePhotoUrl = dto.before_photo_url,
                    afterPhotoUrl = dto.after_photo_url,
                    contractor = dto.contractor,
                    panchayat = dto.panchayat
                )
            }
            projectDao.insertProjects(entities)
        } catch (ioException: IOException) {
            Log.e("ProjectRepository", "Error reading projects.json", ioException)
        }
    }
}

data class ProjectDto(
    val id: Int,
    val name: String,
    val status: String,
    val progress: Int,
    val budget: Long,
    val currency: String,
    val start_date: String,
    val expected_completion: String,
    val description: String,
    val before_photo_url: String,
    val after_photo_url: String,
    val contractor: String,
    val panchayat: String
)
