package com.focusflow.focusflow.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.focusflow.focusflow.data.FirestoreRepository
import com.focusflow.focusflow.model.Project
import com.focusflow.focusflow.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ProjectDetailState(
    val project: Project? = null,
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class ProjectDetailViewModel(private val projectId: String, private val repository: FirestoreRepository = FirestoreRepository()) : ViewModel() {

    private val _state = MutableStateFlow(ProjectDetailState())
    val state: StateFlow<ProjectDetailState> = _state

    init {
        fetchProjectDetails()
    }

    private fun fetchProjectDetails() {
        viewModelScope.launch {
            _state.value = ProjectDetailState(isLoading = true)
            try {
                val project = repository.getProjectById(projectId)
                val tasks = repository.getTasksForProject(projectId)
                _state.value = ProjectDetailState(project = project, tasks = tasks)
            } catch (e: Exception) {
                _state.value = ProjectDetailState(error = e.message)
            }
        }
    }

    fun addTaskToProject(title: String) {
        viewModelScope.launch {
            val task = Task(title = title, projectId = projectId)
            repository.addTask(task)
            fetchProjectDetails() // Refresh the list
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)
            fetchProjectDetails()
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(taskId, projectId)
            fetchProjectDetails()
        }
    }
}

// Factory to create the ViewModel with the projectId
class ProjectDetailViewModelFactory(private val projectId: String) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProjectDetailViewModel::class.java)) {
            return ProjectDetailViewModel(projectId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
