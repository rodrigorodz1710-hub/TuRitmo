package com.example.turitmo.di

import android.content.Context
import com.example.turitmo.data.local.AppDatabase
import com.example.turitmo.data.local.UserPreferences
import com.example.turitmo.data.repository.AuthRepository
import com.example.turitmo.data.repository.LocalAuthRepository
import com.example.turitmo.data.repository.RoomRoutineRepository
import com.example.turitmo.data.repository.RoutineRepository
import com.example.turitmo.notification.ReminderManager

class AppContainer(private val context: Context) {

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context)
    }

    val authRepository: AuthRepository by lazy {
        LocalAuthRepository(context.applicationContext)
    }

    val routineRepository: RoutineRepository by lazy {
        RoomRoutineRepository(
            routineDao = database.routineDao(),
            completionDao = database.routineCompletionDao()
        )
    }

    val userPreferences: UserPreferences by lazy {
        UserPreferences(context)
    }

    val reminderManager: ReminderManager by lazy {
        ReminderManager(context)
    }
}