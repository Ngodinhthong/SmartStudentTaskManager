package com.example.smartstudenttaskmanager2.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,
    val description: String,
    val dueDate: String,            // lưu dạng d/M/yyyy, ví dụ 5/3/2026
    val priority: String,           // "Thấp" | "Trung bình" | "Cao"
    val isCompleted: Boolean = false,

    @ColumnInfo(defaultValue = "0")
    val reminderEnabled: Boolean = false
)