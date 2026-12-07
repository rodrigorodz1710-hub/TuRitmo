package com.example.turitmo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val name: String,
    val description: String,
    val iconName: String,
    val colorHex: String,
    val createdAtDate: String, // ISO-8601 string "YYYY-MM-DD"
    val deletedAtDate: String? = null // ISO-8601 string "YYYY-MM-DD" if deleted
)