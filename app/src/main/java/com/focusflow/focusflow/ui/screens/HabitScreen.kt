package com.focusflow.focusflow.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.focusflow.focusflow.model.Habit
import com.focusflow.focusflow.viewmodel.HabitViewModel
import java.util.Calendar

@Composable
fun HabitScreen() {
    val context = LocalContext.current
    val viewModel: HabitViewModel = viewModel()

    val habits by viewModel.habits.collectAsState()
    var newHabitTitle by remember { mutableStateOf("") }
    var reminderTime by remember { mutableStateOf<Long?>(null) }

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
            calendar.set(Calendar.MINUTE, minute)
            calendar.set(Calendar.SECOND, 0)
            reminderTime = calendar.timeInMillis
        },
        Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
        Calendar.getInstance().get(Calendar.MINUTE),
        false
    )

    LaunchedEffect(Unit) { viewModel.fetchHabits() }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = newHabitTitle,
                onValueChange = { newHabitTitle = it },
                label = { Text("New Habit") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { timePickerDialog.show() }) {
                Text(text = if (reminderTime == null) "Set Reminder" else "Edit Reminder")
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(habits) { habit ->
                    HabitItem(
                        habit = habit,
                        onDelete = { viewModel.deleteHabit(habit.id) },
                        onCompletedChange = { isCompleted ->
                            viewModel.updateHabit(habit.copy(isCompleted = isCompleted))
                        }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                if (newHabitTitle.isNotBlank()) {
                    val habit = Habit(title = newHabitTitle, reminderMillis = reminderTime)
                    viewModel.addHabit(habit)
                    newHabitTitle = ""
                    reminderTime = null // Reset for the next habit
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) { Text("+") }
    }
}

@Composable
fun HabitItem(habit: Habit, onDelete: () -> Unit, onCompletedChange: (Boolean) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = habit.isCompleted,
                onCheckedChange = onCompletedChange
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = habit.title,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDelete) {
                Text("Delete")
            }
        }
    }
}
