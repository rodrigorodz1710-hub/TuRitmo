package com.example.turitmo.domain.usecase

import com.example.turitmo.domain.model.DailyCompliance
import com.example.turitmo.domain.model.DayOfWeek
import com.example.turitmo.domain.model.ProgressStats
import com.example.turitmo.domain.model.Routine
import com.example.turitmo.domain.model.RoutineCompletion
import com.example.turitmo.domain.model.StreakInfo
import com.example.turitmo.domain.model.WeeklyStats
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

object StatsCalculator {

    /**
     * Calculates statistics for the past 7 days ending at [today].
     */
    fun calculateStats(
        routines: List<Routine>,
        completions: List<RoutineCompletion>,
        today: LocalDate = LocalDate.now()
    ): ProgressStats {
        val last7Days = (6 downTo 0).map { today.minusDays(it.toLong()) }
        
        val dailyList = last7Days.map { date ->
            val activeRoutinesOnDate = routines.filter { it.isScheduledOnDate(date) }
            val scheduledCount = activeRoutinesOnDate.size
            val activeRoutineIds = activeRoutinesOnDate.map { it.id }.toSet()
            
            val completedCount = completions.count { completion ->
                completion.date == date && activeRoutineIds.contains(completion.routineId)
            }
            
            val percentage = if (scheduledCount > 0) {
                ((completedCount.toDouble() / scheduledCount) * 100).roundToInt()
            } else {
                null
            }
            
            DailyCompliance(
                date = date,
                dayOfWeek = DayOfWeek.fromJavaDayOfWeek(date.dayOfWeek),
                scheduledCount = scheduledCount,
                completedCount = completedCount,
                percentage = percentage,
                isToday = (date == today)
            )
        }

        val totalScheduled = dailyList.sumOf { it.scheduledCount }
        val totalCompleted = dailyList.sumOf { it.completedCount }
        
        val weeklyPercentage = if (totalScheduled > 0) {
            ((totalCompleted.toDouble() / totalScheduled) * 100).roundToInt()
        } else {
            null
        }

        val dateFormatter = DateTimeFormatter.ofPattern("d 'de' MMM", Locale("es", "ES"))
        val startDateStr = last7Days.first().format(dateFormatter)
        val endDateStr = last7Days.last().format(dateFormatter)
        val dateRangeText = "$startDateStr - $endDateStr"

        val weeklyStats = WeeklyStats(
            dateRangeText = dateRangeText,
            totalScheduled = totalScheduled,
            totalCompleted = totalCompleted,
            weeklyPercentage = weeklyPercentage,
            dailyList = dailyList
        )

        val streakDays = calculateStreak(routines, completions, today)
        val streakInfo = StreakInfo(
            currentStreakDays = streakDays,
            descriptionText = if (streakDays > 0) {
                "¡Excelente constancia! Sigue así."
            } else {
                "Completa todas tus rutinas de un día para iniciar tu racha."
            }
        )

        val hasData = totalScheduled > 0

        return ProgressStats(
            weeklyStats = weeklyStats,
            streakInfo = streakInfo,
            hasData = hasData
        )
    }

    /**
     * Calculates the streak of consecutive fully completed days going backwards from [today].
     */
    fun calculateStreak(
        routines: List<Routine>,
        completions: List<RoutineCompletion>,
        today: LocalDate = LocalDate.now()
    ): Int {
        var streak = 0
        var currentDate = today

        // Check if today is completed or incomplete
        val todayScheduled = routines.filter { it.isScheduledOnDate(today) }
        val todayScheduledIds = todayScheduled.map { it.id }.toSet()
        val todayCompletedCount = completions.count { 
            it.date == today && todayScheduledIds.contains(it.routineId) 
        }

        val isTodayFullyCompleted = todayScheduled.isNotEmpty() && todayCompletedCount == todayScheduled.size

        if (isTodayFullyCompleted) {
            streak++
            currentDate = currentDate.minusDays(1)
        } else {
            // Today is incomplete. We start checking from yesterday without breaking streak yet.
            currentDate = currentDate.minusDays(1)
        }

        // Now iterate backwards up to 365 days
        for (i in 0 until 365) {
            val scheduledOnDate = routines.filter { it.isScheduledOnDate(currentDate) }
            if (scheduledOnDate.isEmpty()) {
                // Days without scheduled routines are neutral: don't increment, don't break
                currentDate = currentDate.minusDays(1)
                continue
            }

            val scheduledIds = scheduledOnDate.map { it.id }.toSet()
            val completedCount = completions.count { 
                it.date == currentDate && scheduledIds.contains(it.routineId) 
            }

            if (completedCount == scheduledOnDate.size) {
                streak++
                currentDate = currentDate.minusDays(1)
            } else {
                // Incomplete past day -> streak ends!
                break
            }
        }

        return streak
    }
}