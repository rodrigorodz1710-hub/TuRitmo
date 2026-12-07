package com.example.turitmo.domain.model

import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class RoutineSchedule(
    val id: Long = 0,
    val routineId: Long = 0,
    val daysOfWeek: Set<DayOfWeek>,
    val time: LocalTime,
    val reminderEnabled: Boolean
) {
    fun formattedTime(): String {
        return time.format(DateTimeFormatter.ofPattern("HH:mm"))
    }
}