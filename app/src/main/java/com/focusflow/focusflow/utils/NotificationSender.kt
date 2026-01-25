package com.focusflow.focusflow.utils

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.focusflow.focusflow.MainActivity
import com.focusflow.focusflow.R
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

fun sendHabitNotification(context: Context, habitTitle: String) {

    // Intent to open the app when the notification is tapped
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }
    val pendingIntent: PendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)

    val builder = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher) // Use the standard mipmap icon
        .setContentTitle("Habit Reminder")
        .setContentText("Don't forget: $habitTitle")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(pendingIntent) // Set the tap action
        .setAutoCancel(true)

    with(NotificationManagerCompat.from(context)) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // Cannot send notification, permission not granted
                return
            }
        }
        notify(habitTitle.hashCode(), builder.build())
    }
}
