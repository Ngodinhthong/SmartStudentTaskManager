package com.example.smartstudenttaskmanager2.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    // Thêm công việc, trả về id vừa tạo
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    // Cập nhật công việc
    @Update
    suspend fun updateTask(task: Task)

    // Xóa công việc
    @Delete
    suspend fun deleteTask(task: Task)

    // Lấy toàn bộ công việc, mới nhất lên đầu
    @Query("SELECT * FROM tasks ORDER BY id DESC")
    fun getAllTasks(): Flow<List<Task>>

    // Lấy 1 công việc theo id
    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: Int): Task?
}