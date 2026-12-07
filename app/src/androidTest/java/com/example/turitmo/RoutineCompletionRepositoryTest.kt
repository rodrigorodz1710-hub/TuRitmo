package com.example.turitmo

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.turitmo.data.local.AppDatabase
import com.example.turitmo.data.repository.RoomRoutineRepository
import com.example.turitmo.domain.model.DayOfWeek
import com.example.turitmo.domain.model.Routine
import com.example.turitmo.domain.model.RoutineSchedule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class RoutineCompletionRepositoryTest {

    @Test
    fun toggleCompletionPersistsStateForSelectedDate() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext
        val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()

        try {
            val repository = RoomRoutineRepository(
                routineDao = database.routineDao(),
                completionDao = database.routineCompletionDao()
            )
            val userId = "user-${UUID.randomUUID()}"
            val date = LocalDate.now()

            val routineId = repository.saveRoutine(
                Routine(
                    userId = userId,
                    name = "Beber agua",
                    createdAtDate = date,
                    schedule = RoutineSchedule(
                        daysOfWeek = DayOfWeek.entries.toSet(),
                        time = LocalTime.of(9, 0),
                        reminderEnabled = false
                    )
                )
            )

            assertFalse(repository.isRoutineCompleted(userId, routineId, date))

            repository.toggleRoutineCompletion(routineId, userId, date, completed = true)
            assertTrue(repository.isRoutineCompleted(userId, routineId, date))

            repository.toggleRoutineCompletion(routineId, userId, date, completed = false)
            assertFalse(repository.isRoutineCompleted(userId, routineId, date))
            assertEquals(0, database.routineCompletionDao().getCompletionsForUserDirect(userId).size)
        } finally {
            database.close()
        }
    }

    private suspend fun RoomRoutineRepository.isRoutineCompleted(
        userId: String,
        routineId: Long,
        date: LocalDate
    ): Boolean {
        return getRoutinesForUserAndDate(userId, date)
            .first()
            .first { it.id == routineId }
            .isCompletedForDate
    }
}
