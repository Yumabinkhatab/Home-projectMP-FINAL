package com.example.appyuma.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class StudyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        ReminderHelper.showNotification(context, isTest = false)
    }
}
