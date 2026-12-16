package com.example.smartstudenttaskmanager2.utils

import com.example.smartstudenttaskmanager2.database.Task
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {

    private val formatter = SimpleDateFormat("d/M/yyyy", Locale.getDefault()).apply {
        isLenient = false
    }

    // Chuyển chuỗi "5/3/2026" thành đối tượng Date
    fun parseDate(dateStr: String): Date? {
        return try {
            formatter.parse(dateStr.trim())
        } catch (e: Exception) {
            null
        }
    }

    // Lấy mốc 00:00:00 của ngày hôm nay để so sánh theo ngày
    fun startOfToday(): Date {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
    }
}

// Hàm mở rộng: cho phép gọi trực tiếp task.isOverdue() ở mọi nơi
fun Task.isOverdue(): Boolean {
    if (isCompleted) return false
    val due = DateUtils.parseDate(dueDate) ?: return false
    return due.before(DateUtils.startOfToday())
}