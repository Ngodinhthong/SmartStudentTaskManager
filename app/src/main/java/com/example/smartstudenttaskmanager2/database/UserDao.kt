package com.example.smartstudenttaskmanager2.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {

    // Trả về -1 nếu email đã tồn tại
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUser(user: User): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    // Cập nhật họ tên theo id tài khoản
    @Query("UPDATE users SET fullName = :fullName WHERE id = :userId")
    suspend fun updateFullName(userId: Int, fullName: String)
}