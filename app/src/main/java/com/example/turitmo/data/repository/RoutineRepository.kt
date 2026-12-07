package com.example.turitmo.data.repository

import com.example.turitmo.data.local.dao.RoutineCompletionDao
import com.example.turitmo.data.local.dao.RoutineDao
import com.example.turitmo.data.local.dao.RoutineWithSchedule
import com.example.turitmo.data.local.entity.RoutineCompletionEntity
import com.example.turitmo.data.local.entity.RoutineEntity
import com.example.turitmo.data.local.entity.RoutineScheduleEntity
import com.example.turitmo.domain.model.DayOfWeek
import com.example.turitmo.domain.model.Routine
import com.example.turitmo.domain.model.RoutineCompletion
import com.example.turitmo.domain.model.RoutineSchedule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

interface RoutineRepository {
    fun getRoutinesForUser(userId: String): Flow<List<Routine>>
    fun getRoutinesForUserAndDate(userId: String, date: LocalDate): Flow<List<Routine>>
    suspend fun getRoutineById(routineId: Long): Routine?
    suspend fun saveRoutine(routine: Routine): Long
    suspend fun softDeleteRoutine(routineId: Long, deletedAtDate: LocalDate = LocalDate.now())
    suspend fun toggleRoutineCompletion(routineId: Long, userId: String, date: LocalDate, completed: Boolean)
    fun getCompletionsForUser(userId: String): Flow<List<RoutineCompletion>>
}

class RoomRoutineRepository(
    private val routineDao: RoutineDao,
    private val completionDao: RoutineCompletionDao
) : RoutineRepository {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    override fun getRoutinesForUser(userId: String): Flow<List<Routine>> {
        val routinesFlow = routineDao.getRoutinesWithSchedules(userId)
        val completionsFlow = completionDao.getCompletionsForUser(userId)

        return combine(routinesFlow, completionsFlow) { rWithSList, completionsList ->
            val todayStr = LocalDate.now().format(dateFormatter)
            val completedRoutineIdsToday = completionsList
                .filter { it.date == todayStr }
                .map { it.routineId }
                .toSet()

            rWithSList.map { rWithS ->
                mapToDomainRoutine(
                    rWithS = rWithS,
                    isCompleted = completedRoutineIdsToday.contains(rWithS.routine.id)
                )
            }
        }
    }

    override fun getRoutinesForUserAndDate(userId: String, date: LocalDate): Flow<List<Routine>> {
        val dateStr = date.format(dateFormatter)
        val routinesFlow = routineDao.getRoutinesWithSchedules(userId)
        val completionsFlow = completionDao.getCompletionsForUser(userId)

        return combine(routinesFlow, completionsFlow) { rWithSList, completionsList ->
            val completedRoutineIdsForDate = completionsList
                .filter { it.date == dateStr }
                .map { it.routineId }
                .toSet()

            rWithSList
                .map { rWithS ->
                    mapToDomainRoutine(
                        rWithS = rWithS,
                        isCompleted = completedRoutineIdsForDate.contains(rWithS.routine.id)
                    )
                }
                .filter { routine -> routine.isScheduledOnDate(date) }
                .sortedBy { routine -> routine.schedule.time }
        }
    }

    override suspend fun getRoutineById(routineId: Long): Routine? {
        val rWithS = routineDao.getRoutineWithScheduleById(routineId) ?: return null
        return mapToDomainRoutine(rWithS, isCompleted = false)
    }

    override suspend fun saveRoutine(routine: Routine): Long {
        val routineEntity = RoutineEntity(
            id = routine.id,
            userId = routine.userId,
            name = routine.name.trim(),
            description = routine.description.trim(),
            iconName = routine.iconName,
            colorHex = routine.colorHex,
            createdAtDate = routine.createdAtDate.format(dateFormatter),
            deletedAtDate = routine.deletedAtDate?.format(dateFormatter)
        )

        val routineId = if (routine.id == 0L) {
            routineDao.insertRoutine(routineEntity)
        } else {
            routineDao.updateRoutine(routineEntity)
            routine.id
        }

        val daysCsv = routine.schedule.daysOfWeek.map { it.isoValue }.joinToString(",")
        val scheduleEntity = RoutineScheduleEntity(
            id = routine.schedule.id,
            routineId = routineId,
            daysOfWeekCsv = daysCsv,
            timeHour = routine.schedule.time.hour,
            timeMinute = routine.schedule.time.minute,
            reminderEnabled = routine.schedule.reminderEnabled
        )

        if (routine.schedule.id == 0L) {
            routineDao.insertSchedule(scheduleEntity)
        } else {
            routineDao.updateSchedule(scheduleEntity)
        }

        return routineId
    }

    override suspend fun softDeleteRoutine(routineId: Long, deletedAtDate: LocalDate) {
        routineDao.softDeleteRoutine(routineId, deletedAtDate.format(dateFormatter))
    }

    override suspend fun toggleRoutineCompletion(
        routineId: Long,
        userId: String,
        date: LocalDate,
        completed: Boolean
    ) {
        val dateStr = date.format(dateFormatter)
        if (completed) {
            val entity = RoutineCompletionEntity(
                routineId = routineId,
                userId = userId,
                date = dateStr,
                completedAtTimestamp = System.currentTimeMillis()
            )
            completionDao.insertCompletion(entity)
        } else {
            completionDao.deleteCompletion(routineId, dateStr)
        }
    }

    override fun getCompletionsForUser(userId: String): Flow<List<RoutineCompletion>> {
        return completionDao.getCompletionsForUser(userId).map { list ->
            list.map { entity ->
                RoutineCompletion(
                    id = entity.id,
                    routineId = entity.routineId,
                    userId = entity.userId,
                    date = LocalDate.parse(entity.date, dateFormatter),
                    completedAtTimestamp = entity.completedAtTimestamp
                )
            }
        }
    }

    private fun mapToDomainRoutine(
        rWithS: RoutineWithSchedule,
        isCompleted: Boolean
    ): Routine {
        val r = rWithS.routine
        val s = rWithS.schedule

        val daysSet = s?.daysOfWeekCsv
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.map { DayOfWeek.fromIsoValue(it) }
            ?.toSet() ?: emptySet()

        val schedule = RoutineSchedule(
            id = s?.id ?: 0L,
            routineId = r.id,
            daysOfWeek = daysSet,
            time = if (s != null) LocalTime.of(s.timeHour, s.timeMinute) else LocalTime.of(9, 0),
            reminderEnabled = s?.reminderEnabled ?: false
        )

        return Routine(
            id = r.id,
            userId = r.userId,
            name = r.name,
            description = r.description,
            iconName = r.iconName,
            colorHex = r.colorHex,
            createdAtDate = LocalDate.parse(r.createdAtDate, dateFormatter),
            deletedAtDate = r.deletedAtDate?.let { LocalDate.parse(it, dateFormatter) },
            schedule = schedule,
            isCompletedForDate = isCompleted
        )
    }
}