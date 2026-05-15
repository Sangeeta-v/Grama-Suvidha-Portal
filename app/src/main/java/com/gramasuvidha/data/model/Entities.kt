package com.gramasuvidha.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val status: String,
    val progress: Int,
    val budget: Long,
    val currency: String,
    val startDate: String,
    val expectedCompletion: String,
    val description: String,
    val beforePhotoUrl: String,
    val afterPhotoUrl: String,
    val contractor: String,
    val panchayat: String
)

@Entity(tableName = "ratings")
data class RatingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val projectId: Int,
    val rating: Float
)

@Entity(tableName = "issues")
data class IssueReportEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val projectId: Int,
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)
