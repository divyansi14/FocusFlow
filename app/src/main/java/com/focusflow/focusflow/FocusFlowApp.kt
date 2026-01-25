package com.focusflow.focusflow

import android.app.Application
import com.focusflow.focusflow.utils.NotificationHelper

class FocusFlowApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
    }
}
