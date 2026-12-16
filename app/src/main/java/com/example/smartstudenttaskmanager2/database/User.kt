package com.example.smartstudenttaskmanager2.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val fullName: String,
    val email: String,
    val passwordHash: String,   // không lưu mật khẩu gốc
    val salt: String
)