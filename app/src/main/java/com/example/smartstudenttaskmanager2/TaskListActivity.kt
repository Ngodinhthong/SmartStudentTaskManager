package com.example.smartstudenttaskmanager2

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.smartstudenttaskmanager2.database.Task
import com.example.smartstudenttaskmanager2.database.TaskDatabase
import com.example.smartstudenttaskmanager2.utils.TaskCardFactory
import com.example.smartstudenttaskmanager2.utils.isOverdue
import kotlinx.coroutines.launch

class TaskListActivity : AppCompatActivity() {

    private lateinit var layoutTaskList: LinearLayout

    private var allTasks: List<Task> = emptyList()
    private var searchKeyword = ""
    private var currentFilter = "all" // "all" | "pending" | "overdue" | "completed"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_list)

        // Nhận bộ lọc truyền từ màn khác (ví dụ bấm banner Quá hạn ở Home)
        currentFilter = intent.getStringExtra("FILTER") ?: "all"

        val edtSearch = findViewById<EditText>(R.id.edtSearchTask)
        val btnAll = findViewById<Button>(R.id.btnAll)
        val btnPending = findViewById<Button>(R.id.btnPending)
        val btnOverdue = findViewById<Button>(R.id.btnOverdue)
        val btnCompleted = findViewById<Button>(R.id.btnCompleted)
        val btnAddTask = findViewById<Button>(R.id.btnAddTask)
        layoutTaskList = findViewById(R.id.layoutTaskList)

        btnAddTask.setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }

        btnAll.setOnClickListener { currentFilter = "all"; displayTasks() }
        btnPending.setOnClickListener { currentFilter = "pending"; displayTasks() }
        btnOverdue.setOnClickListener { currentFilter = "overdue"; displayTasks() }
        btnCompleted.setOnClickListener { currentFilter = "completed"; displayTasks() }

        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchKeyword = s.toString().trim()
                displayTasks()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        val dao = TaskDatabase.getDatabase(this).taskDao()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.getAllTasks().collect { tasks ->
                    allTasks = tasks
                    displayTasks()
                }
            }
        }
    }

    private fun displayTasks() {
        layoutTaskList.removeAllViews()

        val filtered = allTasks.filter { task ->
            val matchesSearch = task.title.contains(searchKeyword, ignoreCase = true)

            val matchesFilter = when (currentFilter) {
                "pending" -> !task.isCompleted
                "overdue" -> task.isOverdue()
                "completed" -> task.isCompleted
                else -> true
            }

            matchesSearch && matchesFilter
        }

        if (filtered.isEmpty()) {
            val emptyMessage = if (currentFilter == "overdue") {
                "Không có công việc nào quá hạn"
            } else {
                "Chưa có công việc nào"
            }
            layoutTaskList.addView(TaskCardFactory.emptyView(this, emptyMessage))
            return
        }

        for (task in filtered) {
            layoutTaskList.addView(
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