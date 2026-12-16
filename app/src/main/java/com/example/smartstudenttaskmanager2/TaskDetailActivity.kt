package com.example.smartstudenttaskmanager2

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.smartstudenttaskmanager2.database.Task
import com.example.smartstudenttaskmanager2.database.TaskDatabase
import com.example.smartstudenttaskmanager2.utils.ReminderScheduler
import com.example.smartstudenttaskmanager2.utils.TaskCardFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TaskDetailActivity : AppCompatActivity() {

    private var taskId: Int = -1
    private var currentTask: Task? = null

    private lateinit var tvTitle: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvDescription: TextView
    private lateinit var tvDueDate: TextView
    private lateinit var tvPriority: TextView
    private lateinit var tvReminder: TextView
    private lateinit var btnToggleComplete: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_detail)

        taskId = intent.getIntExtra("TASK_ID", -1)
        if (taskId == -1) {
            Toast.makeText(this, "Không tìm thấy công việc", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        tvTitle = findViewById(R.id.tvDetailTitle)
        tvStatus = findViewById(R.id.tvDetailStatus)
        tvDescription = findViewById(R.id.tvDetailDescription)
        tvDueDate = findViewById(R.id.tvDetailDueDate)
        tvPriority = findViewById(R.id.tvDetailPriority)
        tvReminder = findViewById(R.id.tvDetailReminder)
        btnToggleComplete = findViewById(R.id.btnToggleComplete)

        val btnEdit = findViewById<Button>(R.id.btnEditTask)
        val btnDelete = findViewById<Button>(R.id.btnDeleteTask)
        val btnBack = findViewById<Button>(R.id.btnBackDetail)

        btnToggleComplete.setOnClickListener { toggleComplete() }

        btnEdit.setOnClickListener {
            val intent = Intent(this, AddTaskActivity::class.java)
            intent.putExtra("TASK_ID", taskId)
            startActivity(intent)
        }

        btnDelete.setOnClickListener { confirmDelete() }
        btnBack.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        loadTask()
    }

    private fun loadTask() {
        val dao = TaskDatabase.getDatabase(this).taskDao()
        lifecycleScope.launch {
            val task = withContext(Dispatchers.IO) {
                dao.getTaskById(taskId)
            }
            if (task == null) {
                Toast.makeText(this@TaskDetailActivity, "Công việc không tồn tại", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            currentTask = task
            bindTask(task)
        }
    }

    private fun bindTask(task: Task) {
        tvTitle.text = task.title
        tvDescription.text = task.description.ifEmpty { "Không có mô tả" }
        tvDueDate.text = task.dueDate
        tvPriority.text = task.priority
        tvPriority.setTextColor(TaskCardFactory.priorityColor(task.priority))
        tvReminder.text = if (task.reminderEnabled) "Đang bật" else "Tắt"

        if (task.isCompleted) {
            tvStatus.text = "Trạng thái: Đã hoàn thành"
            tvStatus.setTextColor(Color.rgb(22, 163, 74))
            btnToggleComplete.text = "Đánh dấu chưa hoàn thành"
        } else {
            tvStatus.text = "Trạng thái: Chưa hoàn thành"
            tvStatus.setTextColor(Color.rgb(229, 138, 32))
            btnToggleComplete.text = "Đánh dấu hoàn thành"
        }
    }

    private fun toggleComplete() {
        val task = currentTask ?: return
        val updated = task.copy(isCompleted = !task.isCompleted)
        val dao = TaskDatabase.getDatabase(this).taskDao()

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                dao.updateTask(updated)
            }

            // Hoàn thành thì hủy nhắc nhở; mở lại thì đặt lịch lại nếu đang bật
            if (updated.isCompleted) {
                ReminderScheduler.cancel(this@TaskDetailActivity, updated.id)
            } else if (updated.reminderEnabled) {
                ReminderScheduler.schedule(this@TaskDetailActivity, updated.id, updated.dueDate)
            }

            currentTask = updated
            bindTask(updated)
            Toast.makeText(
                this@TaskDetailActivity,
                if (updated.isCompleted) "Đã đánh dấu hoàn thành!" else "Đã chuyển về chưa hoàn thành",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun confirmDelete() {
        val task = currentTask ?: return
        AlertDialog.Builder(this)
            .setTitle("Xóa công việc")
            .setMessage("Bạn có chắc muốn xóa \"${task.title}\" không?")
            .setPositiveButton("Xóa") { _, _ ->
                val dao = TaskDatabase.getDatabase(this).taskDao()
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        dao.deleteTask(task)
                    }
                    ReminderScheduler.cancel(this@TaskDetailActivity, task.id)
                    Toast.makeText(this@TaskDetailActivity, "Đã xóa công việc", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}