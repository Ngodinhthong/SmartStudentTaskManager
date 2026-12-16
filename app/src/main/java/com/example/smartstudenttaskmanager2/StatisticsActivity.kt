package com.example.smartstudenttaskmanager2

import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.smartstudenttaskmanager2.database.TaskDatabase
import com.example.smartstudenttaskmanager2.utils.isOverdue
import kotlinx.coroutines.launch

class StatisticsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistics)

        val tvCompletionRate = findViewById<TextView>(R.id.tvCompletionRate)
        val tvCompletionDetail = findViewById<TextView>(R.id.tvCompletionDetail)
        val progressCompletion = findViewById<ProgressBar>(R.id.progressCompletion)

        val tvStatTotal = findViewById<TextView>(R.id.tvStatTotal)
        val tvStatCompleted = findViewById<TextView>(R.id.tvStatCompleted)
        val tvStatPending = findViewById<TextView>(R.id.tvStatPending)
        val tvStatOverdue = findViewById<TextView>(R.id.tvStatOverdue)

        val tvStatHigh = findViewById<TextView>(R.id.tvStatHighPriority)
        val tvStatMedium = findViewById<TextView>(R.id.tvStatMediumPriority)
        val tvStatLow = findViewById<TextView>(R.id.tvStatLowPriority)

        findViewById<Button>(R.id.btnBackStatistics).setOnClickListener {
            finish()
        }

        val dao = TaskDatabase.getDatabase(this).taskDao()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.getAllTasks().collect { tasks ->
                    val total = tasks.size
                    val completed = tasks.count { it.isCompleted }
                    val pending = tasks.count { !it.isCompleted }
                    val overdue = tasks.count { it.isOverdue() }

                    val rate = if (total > 0) (completed * 100) / total else 0

                    tvCompletionRate.text = "$rate%"
                    progressCompletion.progress = rate
                    tvCompletionDetail.text = "$completed / $total công việc đã hoàn thành"

                    tvStatTotal.text = total.toString()
                    tvStatCompleted.text = completed.toString()
                    tvStatPending.text = pending.toString()
                    tvStatOverdue.text = overdue.toString()

                    val pendingTasks = tasks.filter { !it.isCompleted }
                    tvStatHigh.text = "${pendingTasks.count { it.priority == "Cao" }} việc"
                    tvStatMedium.text = "${pendingTasks.count { it.priority == "Trung bình" }} việc"
                    tvStatLow.text = "${pendingTasks.count { it.priority == "Thấp" }} việc"
                }
            }
        }
    }
}