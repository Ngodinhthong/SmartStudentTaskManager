package com.example.smartstudenttaskmanager2.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.smartstudenttaskmanager2.TaskDetailActivity
import com.example.smartstudenttaskmanager2.database.TaskDatabase

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val taskId = inputData.getInt("TASK_ID", -1)
        if (taskId <= 0) return Result.failure()

        // Kiểm tra lại trong database: chỉ nhắc nếu việc còn tồn tại, chưa xong và đang bật nhắc
        val task = TaskDatabase.getDatabase(applicationContext)
            .taskDao()
            .getTaskById(taskId) ?: return Result.success()

        if (task.isCompleted || !task.reminderEnabled) {
            return Result.success()
        }

        showNotification(task.id, task.title, task.dueDate, task.priority)
        return Result.success()
    }

    private fun showNotification(taskId: Int, title: String, dueDate: String, priority: String) {
        val channelId = "task_reminder_channel"

        // Tạo kênh thông báo cho Android 8.0 (API 26) trở lên
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Nhắc nhở công việc",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Thông báo nhắc nhở công việc đến hạn"
            }
            val manager = applicationContext.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }

        // Bấm vào thông báo sẽ mở thẳng màn Chi tiết của công việc đó
        val intent = Intent(applicationContext, TaskDetailActivity::class.java).apply {
            putExtra("TASK_ID", taskId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            taskId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Nhắc nhở: $title")
            .setContentText("Hạn: $dueDate • Mức ưu tiên: $priority")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        // Kiểm tra quyền trên Android 13+ trước khi hiển thị
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        NotificationManagerCompat.from(applicationContext).notify(taskId, notification)
    }
}