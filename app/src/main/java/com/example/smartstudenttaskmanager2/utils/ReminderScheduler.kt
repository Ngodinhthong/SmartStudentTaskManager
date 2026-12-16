package com.example.smartstudenttaskmanager2.utils

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    private fun workName(taskId: Int): String = "task_reminder_$taskId"

    fun schedule(context: Context, taskId: Int, dueDateStr: String) {
        if (taskId <= 0) return

        val dueDate = DateUtils.parseDate(dueDateStr) ?: return
        val targetTime = Calendar.getInstance().apply {
            time = dueDate
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val now = System.currentTimeMillis()
        // Nếu 8:00 sáng ngày chọn đã qua (ví dụ tạo việc hạn hôm nay), hẹn sau 10 giây để nhận thông báo ngay
        val delayMillis = if (targetTime > now) {
            targetTime - now
        } else {
            10_000L
        }

        val inputData = Data.Builder()
            .putInt("TASK_ID", taskId)
            .build()

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            workName(taskId),
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancel(context: Context, taskId: Int) {
        if (taskId <= 0) return
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(workName(taskId))
    }
}