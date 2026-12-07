package com.example.turitmo.domain.model

import java.time.LocalDate

data class Routine(
    val id: Long = 0,
    val userId: String,
    val name: String,
    val description: String = "",
    val iconName: String = "fitness",
    val colorHex: String = "#2864E8",
    val createdAtDate: LocalDate,
    val deletedAtDate: LocalDate? = null,
    val schedule: RoutineSchedule,
    val isCompletedForDate: Boolean = false
) {
    fun isScheduledOnDate(date: LocalDate): Boolean {
        if (date.isBefore(createdAtDate)) return false
        if (deletedAtDate != null && !date.isBefore(deletedAtDate)) return false
        val dayOfWeek = DayOfWeek.fromJavaDayOfWeek(date.dayOfWeek)
        return schedule.daysOfWeek.contains(dayOfWeek)
    }
}