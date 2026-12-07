package com.example.turitmo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.turitmo.data.local.entity.RoutineCompletionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineCompletionDao {

    @Query("SELECT * FROM routine_completions WHERE userId = :userId")
    fun getCompletionsForUser(userId: String): Flow<List<RoutineCompletionEntity>>

    @Query("SELECT * FROM routine_completions WHERE userId = :userId")
    suspend fun getCompletionsForUserDirect(userId: String): List<RoutineCompletionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: RoutineCompletionEntity)

    @Query("DELETE FROM routine_completions WHERE routineId = :routineId AND date = :date")
    suspend fun deleteCompletion(routineId: Long, date: String)

    @Query("DELETE FROM routine_completions WHERE routineId = :routineId")
    suspend fun deleteCompletionsForRoutine(routineId: Long)
}