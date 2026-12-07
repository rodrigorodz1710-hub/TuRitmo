package com.example.turitmo.domain.model

import java.time.LocalDate

data class DailyCompliance(
    val date: LocalDate,
    val dayOfWeek: DayOfWeek,
    val scheduledCount: Int,
    val completedCount: Int,
    val percentage: Int?,
    val isToday: Boolean
)

data class WeeklyStats(
    val dateRangeText: String,
    val totalScheduled: Int,
    val totalCompleted: Int,
    val weeklyPercentage: Int?,
    val dailyList: List<DailyCompliance>
)

data class StreakInfo(
    val currentStreakDays: Int,
    val descriptionText: String
)

data class ProgressStats(
    val weeklyStats: WeeklyStats,
    val streakInfo: StreakInfo,
    val hasData: Boolean
)