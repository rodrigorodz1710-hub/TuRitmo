package com.example.turitmo

import com.example.turitmo.domain.model.DayOfWeek
import com.example.turitmo.domain.model.Routine
import com.example.turitmo.domain.model.RoutineCompletion
import com.example.turitmo.domain.model.RoutineSchedule
import com.example.turitmo.domain.usecase.StatsCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class StatsCalculatorTest {

    private val allDays = DayOfWeek.entries.toSet()
    private val startDate = LocalDate.of(2025, 2, 1)

    private fun createRoutine(id: Long, name: String): Routine {
        return Routine(
            id = id,
            userId = "test_user",
            name = name,
            createdAtDate = startDate,
            deletedAtDate = null,
            schedule = RoutineSchedule(
                id = id,
                routineId = id,
                daysOfWeek = allDays,
                time = LocalTime.of(9, 0),
                reminderEnabled = true
            )
        )
    }

    @Test
    fun `test weekly percentage calculation with 75 percent and 79 percent`() {
        val routines = (1L..4L).map { createRoutine(it, "Rutina $it") }
        val today = LocalDate.of(2025, 2, 7)
        val last7Days = (6 downTo 0).map { today.minusDays(it.toLong()) }
        val completionsPerDay = listOf(2, 3, 2, 4, 4, 4, 2)

        val completions = mutableListOf<RoutineCompletion>()
        last7Days.forEachIndexed { dayIndex, date ->
            val countToComplete = completionsPerDay[dayIndex]
            for (r in 1..countToComplete) {
                completions.add(
                    RoutineCompletion(
                        routineId = r.toLong(),
                        userId = "test_user",
                        date = date
                    )
                )
            }
        }

        val stats75 = StatsCalculator.calculateStats(routines, completions, today)
        assertEquals(21, stats75.weeklyStats.totalCompleted)
        assertEquals(28, stats75.weeklyStats.totalScheduled)
        assertEquals(75, stats75.weeklyStats.weeklyPercentage)

        // Complete 1 more routine on day 7 (today)
        completions.add(
            RoutineCompletion(
                routineId = 3L,
                userId = "test_user",
                date = today
            )
        )

        val stats79 = StatsCalculator.calculateStats(routines, completions, today)
        assertEquals(22, stats79.weeklyStats.totalCompleted)
        assertEquals(28, stats79.weeklyStats.totalScheduled)
        assertEquals(79, stats79.weeklyStats.weeklyPercentage)
    }

    @Test
    fun `test zero scheduled routines returns null percentage and false hasData`() {
        val today = LocalDate.of(2025, 2, 7)
        val stats = StatsCalculator.calculateStats(emptyList(), emptyList(), today)

        assertNull(stats.weeklyStats.weeklyPercentage)
        assertEquals(0, stats.weeklyStats.totalScheduled)
        assertEquals(0, stats.weeklyStats.totalCompleted)
        assertFalse(stats.hasData)
        assertEquals(0, stats.streakInfo.currentStreakDays)
    }

    @Test
    fun `test streak calculation with fully completed days`() {
        val routines = listOf(createRoutine(1L, "Caminar"))
        val today = LocalDate.of(2025, 2, 7)

        val completions = (0..2).map { offset ->
            RoutineCompletion(
                routineId = 1L,
                userId = "test_user",
                date = today.minusDays(offset.toLong())
            )
        }

        val streak = StatsCalculator.calculateStreak(routines, completions, today)
        assertEquals(3, streak)
    }

    @Test
    fun `test streak calculation where past incomplete day breaks streak`() {
        val routines = listOf(createRoutine(1L, "Caminar"))
        val today = LocalDate.of(2025, 2, 7)

        // Complete today and yesterday, but skip 2 days ago
        val completions = listOf(
            RoutineCompletion(routineId = 1L, userId = "test_user", date = today),
            RoutineCompletion(routineId = 1L, userId = "test_user", date = today.minusDays(1))
            // today.minusDays(2) is missing
        )

        val streak = StatsCalculator.calculateStreak(routines, completions, today)
        assertEquals(2, streak)
    }

    @Test
    fun `test routine schedule filtering respects start and delete date`() {
        val routine = Routine(
            id = 1L,
            userId = "test_user",
            name = "Lectura",
            createdAtDate = LocalDate.of(2025, 2, 5),
            deletedAtDate = LocalDate.of(2025, 2, 10),
            schedule = RoutineSchedule(
                id = 1L,
                routineId = 1L,
                daysOfWeek = allDays,
                time = LocalTime.of(9, 0),
                reminderEnabled = true
            )
        )

        assertFalse(routine.isScheduledOnDate(LocalDate.of(2025, 2, 4))) // Before creation
        assertTrue(routine.isScheduledOnDate(LocalDate.of(2025, 2, 5)))  // Created date
        assertTrue(routine.isScheduledOnDate(LocalDate.of(2025, 2, 9)))  // Active
        assertFalse(routine.isScheduledOnDate(LocalDate.of(2025, 2, 10))) // Soft deleted date
    }
}