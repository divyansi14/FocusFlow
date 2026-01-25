package com.focusflow.focusflow.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        val habitTitle = intent.getStringExtra("HABIT_TITLE") ?: return

        // Use the existing notification sender to display the notification
        sendHabitNotification(context, habitTitle)
    }
}
