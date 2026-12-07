package com.example.turitmo

import android.app.Application
import com.example.turitmo.di.AppContainer

class RitmoApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.reminderManager.createNotificationChannel()
    }
}