package com.example.turitmo.domain.model

import java.time.LocalDate

data class RoutineCompletion(
    val id: Long = 0,
    val routineId: Long,
    val userId: String,
    val date: LocalDate,
    val completedAtTimestamp: Long = System.currentTimeMillis()
)