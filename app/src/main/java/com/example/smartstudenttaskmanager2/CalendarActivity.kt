package com.example.smartstudenttaskmanager2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CalendarView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.smartstudenttaskmanager2.database.Task
import com.example.smartstudenttaskmanager2.database.TaskDatabase
import com.example.smartstudenttaskmanager2.utils.TaskCardFactory
import kotlinx.coroutines.launch
import java.util.Calendar

class CalendarActivity : AppCompatActivity() {

    private lateinit var tvSelectedDateTitle: TextView
    private lateinit var layoutCalendarTasks: LinearLayout

    private var allTasks: List<Task> = emptyList()
    private var selectedDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)

        val calendarView = findViewById<CalendarView>(R.id.calendarView)
        tvSelectedDateTitle = findViewById(R.id.tvSelectedDateTitle)
        layoutCalendarTasks = findViewById(R.id.layoutCalendarTasks)
        val btnAddForDate = findViewById<Button>(R.id.btnAddTaskForDate)
        val btnBack = findViewById<Button>(R.id.btnBackCalendar)

        // Mặc định chọn ngày hôm nay theo định dạng "d/M/yyyy" khớp với database
        val today = Calendar.getInstance()
        selectedDate = "${today.get(Calendar.DAY_OF_MONTH)}/${today.get(Calendar.MONTH) + 1}/${today.get(Calendar.YEAR)}"

        // Lắng nghe khi người dùng chạm vào một ngày khác trên lịch
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            // month tính từ 0 (tháng 1 là 0) nên phải + 1
            selectedDate = "$dayOfMonth/${month + 1}/$year"
            displayTasksForSelectedDate()
        }

        // Mở màn Thêm công việc và truyền kèm ngày đang chọn
        btnAddForDate.setOnClickListener {
            val intent = Intent(this, AddTaskActivity::class.java)
            intent.putExtra("SELECTED_DATE", selectedDate)
            startActivity(intent)
        }

        btnBack.setOnClickListener { finish() }

        // Lắng nghe dữ liệu từ Room
        val dao = TaskDatabase.getDatabase(this).taskDao()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.getAllTasks().collect { tasks ->
                    allTasks = tasks
                    displayTasksForSelectedDate()
                }
            }
        }
    }

    private fun displayTasksForSelectedDate() {
        layoutCalendarTasks.removeAllViews()

        val tasksOnDate = allTasks.filter { it.dueDate.trim() == selectedDate }
        tvSelectedDateTitle.text = "Công việc ngày $selectedDate (${tasksOnDate.size})"

        if (tasksOnDate.isEmpty()) {
            layoutCalendarTasks.addView(
                TaskCardFactory.emptyView(this, "Không có công việc nào trong ngày $selectedDate")
            )
            return
        }

        for (task in tasksOnDate) {
            layoutCalendarTasks.addView(
                TaskCardFactory.create(this, task) {
                    startActivity(
                        Intent(this, TaskDetailActivity::class.java)
                            .putExtra("TASK_ID", task.id)
                    )
                }
            )
        }
    }
}