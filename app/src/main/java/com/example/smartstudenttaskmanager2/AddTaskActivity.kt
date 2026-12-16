package com.example.smartstudenttaskmanager2

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.smartstudenttaskmanager2.database.Task
import com.example.smartstudenttaskmanager2.database.TaskDatabase
import com.example.smartstudenttaskmanager2.utils.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class AddTaskActivity : AppCompatActivity() {

    private var editingTask: Task? = null
    private lateinit var cbReminder: CheckBox

    // Hộp thoại xin quyền thông báo trên Android 13+
    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                cbReminder.isChecked = false
                Toast.makeText(
                    this,
                    "Bạn cần cấp quyền thông báo để bật nhắc nhở",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        val tvFormTitle = findViewById<TextView>(R.id.tvFormTitle)
        val edtTitle = findViewById<EditText>(R.id.edtTaskTitle)
        val edtDescription = findViewById<EditText>(R.id.edtTaskDescription)
        val edtDueDate = findViewById<EditText>(R.id.edtDueDate)
        val spPriority = findViewById<Spinner>(R.id.spPriority)
        cbReminder = findViewById(R.id.cbReminder)
        val btnSave = findViewById<Button>(R.id.btnSaveTask)
        val btnCancel = findViewById<Button>(R.id.btnCancelTask)
        val database = TaskDatabase.getDatabase(this)

        val priorities = arrayOf("Thấp", "Trung bình", "Cao")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, priorities)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spPriority.adapter = adapter

        // Xin quyền ngay khi người dùng tick vào "Bật nhắc nhở công việc"
        cbReminder.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

                if (!granted) {
                    requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }

        val editTaskId = intent.getIntExtra("TASK_ID", -1)
        if (editTaskId > 0) {
            tvFormTitle.text = "Chỉnh sửa công việc"
            btnSave.text = "Cập nhật công việc"
            btnSave.isEnabled = false

            lifecycleScope.launch {
                val task = withContext(Dispatchers.IO) {
                    database.taskDao().getTaskById(editTaskId)
                }
                if (task == null) {
                    Toast.makeText(
                        this@AddTaskActivity,
                        "Không tìm thấy công việc cần sửa",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                    return@launch
                }

                editingTask = task
                edtTitle.setText(task.title)
                edtDescription.setText(task.description)
                edtDueDate.setText(task.dueDate)
                cbReminder.isChecked = task.reminderEnabled

                val priorityIndex = priorities.indexOf(task.priority)
                if (priorityIndex >= 0) {
                    spPriority.setSelection(priorityIndex)
                }

                btnSave.isEnabled = true
            }
        } else {
            val preselectedDate = intent.getStringExtra("SELECTED_DATE")
            if (!preselectedDate.isNullOrEmpty()) {
                edtDueDate.setText(preselectedDate)
            }
        }

        edtDueDate.setOnClickListener {
            val calendar = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, day ->
                    edtDueDate.setText("$day/${month + 1}/$year")
                    edtDueDate.error = null
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        btnSave.setOnClickListener {
            val title = edtTitle.text.toString().trim()
            val description = edtDescription.text.toString().trim()
            val dueDate = edtDueDate.text.toString().trim()
            val priority = spPriority.selectedItem.toString()
            val reminderEnabled = cbReminder.isChecked

            if (title.isEmpty()) {
                edtTitle.error = "Vui lòng nhập tên công việc"
                edtTitle.requestFocus()
                return@setOnClickListener
            }
            if (dueDate.isEmpty()) {
                edtDueDate.error = "Vui lòng chọn ngày đến hạn"
                Toast.makeText(this, "Vui lòng chọn ngày đến hạn", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSave.isEnabled = false
            lifecycleScope.launch {
                try {
                    val existing = editingTask
                    if (existing == null) {
                        val newTask = Task(
                            title = title,
                            description = description,
                            dueDate = dueDate,
                            priority = priority,
                            reminderEnabled = reminderEnabled
                        )
                        val newId = withContext(Dispatchers.IO) {
                            database.taskDao().insertTask(newTask).toInt()
                        }

                        if (reminderEnabled) {
                            ReminderScheduler.schedule(this@AddTaskActivity, newId, dueDate)
                        }

                        Toast.makeText(
                            this@AddTaskActivity,
                            "Đã lưu công việc thành công!",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        val updatedTask = existing.copy(
                            title = title,
                            description = description,
                            dueDate = dueDate,
                            priority = priority,
                            reminderEnabled = reminderEnabled
                        )
                        withContext(Dispatchers.IO) {
                            database.taskDao().updateTask(updatedTask)
                        }

                        if (reminderEnabled && !updatedTask.isCompleted) {
                            ReminderScheduler.schedule(this@AddTaskActivity, updatedTask.id, dueDate)
                        } else {
                            ReminderScheduler.cancel(this@AddTaskActivity, updatedTask.id)
                        }

                        Toast.makeText(
                            this@AddTaskActivity,
                            "Đã cập nhật công việc!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    finish()
                } catch (e: Exception) {
                    btnSave.isEnabled = true
                    Toast.makeText(
                        this@AddTaskActivity,
                        "Lỗi khi lưu: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        btnCancel.setOnClickListener { finish() }
    }
}