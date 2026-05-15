package com.gramasuvidha.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gramasuvidha.data.model.IssueReportEntity
import com.gramasuvidha.data.model.ProjectEntity
import com.gramasuvidha.data.model.RatingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id")
    fun getProjectById(id: Int): Flow<ProjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(projects: List<ProjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveRating(rating: RatingEntity)

    @Query("SELECT rating FROM ratings WHERE projectId = :projectId LIMIT 1")
    fun getRatingForProject(projectId: Int): Flow<Float?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveIssueReport(issue: IssueReportEntity)
}
