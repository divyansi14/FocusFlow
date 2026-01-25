package com.focusflow.focusflow.data

import com.focusflow.focusflow.model.Habit
import com.focusflow.focusflow.model.Project
import com.focusflow.focusflow.model.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun getUserCollection() = auth.currentUser?.uid?.let {
        userId -> db.collection("users").document(userId)
    }

    // --------- Project Operations ---------

    suspend fun addProject(project: Project) {
        db.collection("projects").document(project.id).set(project).await()
    }

    suspend fun getProjectsForUser(): List<Project> {
        val userId = auth.currentUser?.uid ?: return emptyList()
        val snapshot = db.collection("projects")
            .whereArrayContains("memberIds", userId)
            .get()
            .await()
        return snapshot.toObjects(Project::class.java)
    }

    suspend fun getProjectById(projectId: String): Project? {
        val snapshot = db.collection("projects").document(projectId).get().await()
        return snapshot.toObject(Project::class.java)
    }

    suspend fun getTasksForProject(projectId: String): List<Task> {
        val snapshot = db.collection("projects").document(projectId)
            .collection("tasks").get().await()
        return snapshot.toObjects(Task::class.java)
    }


    // --------- Habit Operations ---------

    suspend fun addHabit(habit: Habit) {
        getUserCollection()?.collection("habits")?.document(habit.id)?.set(habit)?.await()
    }

    suspend fun getHabits(): List<Habit> {
        val collection = getUserCollection()?.collection("habits") ?: return emptyList()
        val snapshot = collection.get().await()
        return snapshot.toObjects(Habit::class.java)
    }

    suspend fun updateHabit(habit: Habit) {
        getUserCollection()?.collection("habits")?.document(habit.id)?.set(habit)?.await()
    }

    suspend fun deleteHabit(id: String) {
        getUserCollection()?.collection("habits")?.document(id)?.delete()?.await()
    }

    // --------- Task Operations ---------

    suspend fun addTask(task: Task) {
        if (task.projectId != null) {
            // This is a project task, save it in the project's sub-collection
            db.collection("projects").document(task.projectId).collection("tasks")
                .document(task.id).set(task).await()
        } else {
            // This is a personal task
            getUserCollection()?.collection("tasks")?.document(task.id)?.set(task)?.await()
        }
    }

    suspend fun getTasks(): List<Task> {
        val collection = getUserCollection()?.collection("tasks") ?: return emptyList()
        val snapshot = collection.get().await()
        return snapshot.toObjects(Task::class.java)
    }

    suspend fun updateTask(task: Task) {
        if (task.projectId != null) {
            db.collection("projects").document(task.projectId).collection("tasks")
                .document(task.id).set(task).await()
        } else {
            getUserCollection()?.collection("tasks")?.document(task.id)?.set(task)?.await()
        }
    }

    suspend fun deleteTask(taskId: String, projectId: String? = null) {
        if (projectId != null) {
            // This is a project task, delete it from the project's sub-collection
            db.collection("projects").document(projectId).collection("tasks")
                .document(taskId).delete().await()
        } else {
            // This is a personal task
            getUserCollection()?.collection("tasks")?.document(taskId)?.delete()?.await()
        }
    }
}
