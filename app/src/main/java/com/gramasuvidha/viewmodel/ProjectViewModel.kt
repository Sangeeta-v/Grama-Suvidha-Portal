package com.gramasuvidha.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gramasuvidha.data.model.ProjectEntity
import com.gramasuvidha.data.repository.ProjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProjectViewModel(private val repository: ProjectRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _filterStatus = MutableStateFlow("All") // "All", "Ongoing", "Completed", "Delayed"

    val projects: StateFlow<List<ProjectEntity>> = combine(
        repository.allProjects,
        _searchQuery,
        _filterStatus
    ) { projects, query, filter ->
        projects.filter { project ->
            val matchesQuery = project.name.contains(query, ignoreCase = true) ||
                               project.panchayat.contains(query, ignoreCase = true)
            val matchesFilter = if (filter == "All") true else project.status.equals(filter, ignoreCase = true)
            matchesQuery && matchesFilter
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterStatus(status: String) {
        _filterStatus.value = status
    }

    fun refreshData() {
        viewModelScope.launch {
            repository.loadInitialDataIfNeeded()
        }
    }

    fun getProjectById(id: Int): StateFlow<ProjectEntity?> {
        return repository.getProjectById(id).stateIn(viewModelScope, SharingStarted.Lazily, null)
    }

    fun getRatingForProject(id: Int): StateFlow<Float?> {
        return repository.getRatingForProject(id).stateIn(viewModelScope, SharingStarted.Lazily, null)
    }

    fun saveRating(projectId: Int, rating: Float) {
        viewModelScope.launch {
            repository.saveRating(projectId, rating)
        }
    }

    fun saveIssueReport(projectId: Int, description: String) {
        viewModelScope.launch {
            repository.saveIssueReport(projectId, description)
        }
    }
}

class ProjectViewModelFactory(private val repository: ProjectRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProjectViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProjectViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
