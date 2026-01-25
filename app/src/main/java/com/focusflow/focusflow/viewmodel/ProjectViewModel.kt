package com.focusflow.focusflow.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusflow.focusflow.data.FirestoreRepository
import com.focusflow.focusflow.model.Project
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProjectViewModel(
    private val repository: FirestoreRepository = FirestoreRepository()
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _projects = MutableStateFlow<List<Project>>(emptyList())
    val projects: StateFlow<List<Project>> = _projects

    fun fetchProjects() {
        viewModelScope.launch {
            try {
                _projects.value = repository.getProjectsForUser()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addProject(name: String, description: String?) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val project = Project(
                name = name,
                description = description,
                ownerId = userId,
                memberIds = listOf(userId) // The creator is the first member
            )
            repository.addProject(project)
            fetchProjects() // Refresh the list
        }
    }
}
