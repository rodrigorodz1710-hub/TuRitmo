package com.example.turitmo.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import com.example.turitmo.data.local.entity.RoutineEntity
import com.example.turitmo.data.local.entity.RoutineScheduleEntity
import kotlinx.coroutines.flow.Flow

data class RoutineWithSchedule(
    @Embedded val routine: RoutineEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "routineId"
    )
    val schedule: RoutineScheduleEntity?
)

@Dao
interface RoutineDao {

    @Transaction
    @Query("SELECT * FROM routines WHERE userId = :userId ORDER BY id ASC")
    fun getRoutinesWithSchedules(userId: String): Flow<List<RoutineWithSchedule>>

    @Transaction
    @Query("SELECT * FROM routines WHERE userId = :userId")
    suspend fun getRoutinesWithSchedulesDirect(userId: String): List<RoutineWithSchedule>

    @Transaction
    @Query("SELECT * FROM routines WHERE id = :routineId LIMIT 1")
    suspend fun getRoutineWithScheduleById(routineId: Long): RoutineWithSchedule?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: RoutineEntity): Long

    @Update
    suspend fun updateRoutine(routine: RoutineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: RoutineScheduleEntity)

    @Update
    suspend fun updateSchedule(schedule: RoutineScheduleEntity)

    @Query("UPDATE routines SET deletedAtDate = :deletedAtDate WHERE id = :routineId")
    suspend fun softDeleteRoutine(routineId: Long, deletedAtDate: String)
}