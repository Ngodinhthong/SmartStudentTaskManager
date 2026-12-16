package com.example.smartstudenttaskmanager2.utils

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.example.smartstudenttaskmanager2.database.Task

object TaskCardFactory {

    private fun Context.dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    fun priorityColor(priority: String): Int = when (priority) {
        "Cao" -> Color.rgb(220, 38, 38)
        "Trung bình" -> Color.rgb(229, 138, 32)
        else -> Color.rgb(22, 163, 74)
    }

    fun create(context: Context, task: Task, onClick: () -> Unit): LinearLayout {
        val overdue = task.isOverdue()

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(context.dp(16), context.dp(14), context.dp(16), context.dp(14))
            background = GradientDrawable().apply {
                if (overdue) {
                    setColor(Color.rgb(254, 242, 242)) // Nền đỏ nhạt
                    setStroke(context.dp(2), Color.rgb(220, 38, 38)) // Viền đỏ
                } else {
                    setColor(Color.WHITE)
                }
                cornerRadius = context.dp(12).toFloat()
            }

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = context.dp(10) }

            setOnClickListener { onClick() }
        }

        // Nhãn cảnh báo nếu quá hạn
        if (overdue) {
            card.addView(TextView(context).apply {
                text = "⚠ QUÁ HẠN"
                textSize = 12f
                setTextColor(Color.rgb(220, 38, 38))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, 0, 0, context.dp(4))
            })
        }

        // Tên công việc
        card.addView(TextView(context).apply {
            text = task.title
            textSize = 17f
            setTextColor(Color.rgb(37, 62, 139))
            setTypeface(null, Typeface.BOLD)
            if (task.isCompleted) {
                paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                alpha = 0.6f
            }
        })

        // Ngày hạn
        card.addView(TextView(context).apply {
            text = "Hạn: ${task.dueDate}"
            textSize = 14f
            setTextColor(
                if (overdue) Color.rgb(220, 38, 38) else Color.rgb(100, 116, 139)
            )
            setPadding(0, context.dp(8), 0, 0)
        })

        // Mức ưu tiên
        card.addView(TextView(context).apply {
            text = "Độ ưu tiên: ${task.priority}"
            textSize = 14f
            setTextColor(priorityColor(task.priority))
            setPadding(0, context.dp(4), 0, 0)
        })

        // Trạng thái
        card.addView(TextView(context).apply {
            text = when {
                task.isCompleted -> "Trạng thái: Đã hoàn thành"
                overdue -> "Trạng thái: Quá hạn"
                else -> "Trạng thái: Chưa hoàn thành"
            }
            textSize = 14f
            setTextColor(
                when {
                    task.isCompleted -> Color.rgb(22, 163, 74)
                    overdue -> Color.rgb(220, 38, 38)
                    else -> Color.rgb(229, 138, 32)
                }
            )
            setPadding(0, context.dp(4), 0, 0)
        })

        return card
    }

    fun emptyView(context: Context, message: String): TextView =
        TextView(context).apply {
            text = message
            textSize = 15f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(context.dp(8), context.dp(24), context.dp(8), context.dp(24))
        }
}