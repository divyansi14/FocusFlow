package com.focusflow.focusflow.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.focusflow.focusflow.data.FirestoreRepository
import com.focusflow.focusflow.model.Habit
import com.focusflow.focusflow.utils.AlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HabitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FirestoreRepository = FirestoreRepository()
    private val alarmScheduler: AlarmScheduler = AlarmScheduler(application)

    // Holds list of habits for the UI
    private val _habits = MutableStateFlow<List<Habit>>(emptyList())
    val habits: StateFlow<List<Habit>> = _habits

    // Load all habits from Firestore
    fun fetchHabits() {
        viewModelScope.launch {
            try {
                _habits.value = repository.getHabits()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Add new habit
    fun addHabit(habit: Habit) {
        viewModelScope.launch {
            repository.addHabit(habit)
            alarmScheduler.schedule(habit) // Schedule the alarm
            fetchHabits()  // refresh list
        }
    }

    // Update habit
    fun updateHabit(habit: Habit) {
        viewModelScope.launch {
            repository.updateHabit(habit)
            alarmScheduler.schedule(habit) // Re-schedule with new time if needed
            fetchHabits()
        }
    }

    // Delete habit
    fun deleteHabit(id: String) {
        viewModelScope.launch {
            // First, find the habit to cancel its alarm
            val habitToCancel = _habits.value.find { it.id == id }
            if (habitToCancel != null) {
                alarmScheduler.cancel(habitToCancel)
            }
            repository.deleteHabit(id)
            fetchHabits()
        }
    }
}
