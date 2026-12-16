package com.example.smartstudenttaskmanager2

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.smartstudenttaskmanager2.database.TaskDatabase
import com.example.smartstudenttaskmanager2.utils.SessionManager
import com.example.smartstudenttaskmanager2.utils.isOverdue
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var tvGreeting: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvGreeting = findViewById(R.id.tvGreeting)
        val layoutOverdueBanner = findViewById<LinearLayout>(R.id.layoutOverdueBanner)
        val tvOverdueBanner = findViewById<TextView>(R.id.tvOverdueBanner)

        val name = SessionManager(this).fullName()
        tvGreeting.text = "Xin chào, $name! 👋"

        // Bấm vào banner đỏ -> mở thẳng danh sách lọc Quá hạn
        layoutOverdueBanner.setOnClickListener {
            val intent = Intent(this, TaskListActivity::class.java)
            intent.putExtra("FILTER", "overdue")
            startActivity(intent)
        }

        // Lắng nghe database để cập nhật banner quá hạn tự động
        val dao = TaskDatabase.getDatabase(this).taskDao()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.getAllTasks().collect { tasks ->
                    val overdueCount = tasks.count { it.isOverdue() }
                    if (overdueCount > 0) {
                        layoutOverdueBanner.visibility = View.VISIBLE
                        tvOverdueBanner.text = "⚠ Bạn có $overdueCount công việc đã quá hạn!"
                    } else {
                        layoutOverdueBanner.visibility = View.GONE
                    }
                }
            }
        }

        findViewById<Button>(R.id.btnAddTask).setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }
        findViewById<Button>(R.id.btnTaskList).setOnClickListener {
            startActivity(Intent(this, TaskListActivity::class.java))
        }
        findViewById<Button>(R.id.btnSchedule).setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
        }
        findViewById<Button>(R.id.btnStatistics).setOnClickListener {
            startActivity(Intent(this, StatisticsActivity::class.java))
        }
        findViewById<Button>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    // Tự động cập nhật lại lời chào khi từ màn Hồ sơ cá nhân quay về
    override fun onResume() {
        super.onResume()
        val name = SessionManager(this).fullName()
        tvGreeting.text = "Xin chào, $name! 👋"
    }
}