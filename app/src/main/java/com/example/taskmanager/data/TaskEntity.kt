package com.example.taskmanager.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val goal: String,
    val description: String,
    val position: Int,
    val completed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

