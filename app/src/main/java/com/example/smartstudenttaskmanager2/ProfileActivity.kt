package com.example.smartstudenttaskmanager2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.smartstudenttaskmanager2.database.TaskDatabase
import com.example.smartstudenttaskmanager2.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val tvAvatarLetter = findViewById<TextView>(R.id.tvAvatarLetter)
        val tvProfileEmail = findViewById<TextView>(R.id.tvProfileEmail)
        val edtProfileName = findViewById<EditText>(R.id.edtProfileName)
        val btnUpdateProfile = findViewById<Button>(R.id.btnUpdateProfile)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        val btnBackProfile = findViewById<Button>(R.id.btnBackProfile)

        val session = SessionManager(this)
        val database = TaskDatabase.getDatabase(this)

        // Hiển thị thông tin tài khoản hiện tại
        val currentName = session.fullName()
        tvProfileEmail.text = session.email()
        edtProfileName.setText(currentName)
        tvAvatarLetter.text = currentName.firstOrNull()?.uppercase() ?: "U"

        // Cập nhật họ tên mới
        btnUpdateProfile.setOnClickListener {
            val newName = edtProfileName.text.toString().trim()
            if (newName.isEmpty()) {
                edtProfileName.error = "Họ và tên không được để trống"
                edtProfileName.requestFocus()
                return@setOnClickListener
            }

            val userId = session.userId()
            btnUpdateProfile.isEnabled = false

            lifecycleScope.launch {
                if (userId > 0) {
                    withContext(Dispatchers.IO) {
                        database.userDao().updateFullName(userId, newName)
                    }
                }
                session.updateName(newName)
                tvAvatarLetter.text = newName.firstOrNull()?.uppercase() ?: "U"
                btnUpdateProfile.isEnabled = true

                Toast.makeText(
                    this@ProfileActivity,
                    "Đã cập nhật họ tên!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Đăng xuất có hộp thoại xác nhận
        btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc muốn đăng xuất khỏi tài khoản này không?")
                .setPositiveButton("Đăng xuất") { _, _ ->
                    session.logout()
                    val intent = Intent(this, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        btnBackProfile.setOnClickListener { finish() }
    }
}