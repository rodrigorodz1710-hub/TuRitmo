package com.example.turitmo.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.turitmo.RitmoApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val app = context.applicationContext as? RitmoApplication ?: return
            val container = app.container

            val currentUserId = container.authRepository.currentUserId ?: return

            CoroutineScope(Dispatchers.IO).launch {
                val routines = container.routineRepository.getRoutinesForUser(currentUserId)
                // Schedule active reminders for user
                routines.collect { list ->
                    list.filter { it.schedule.reminderEnabled && it.deletedAtDate == null }
                        .forEach { routine ->
                            container.reminderManager.scheduleReminder(routine)
                        }
                }
            }
        }
    }
}