package com.example.smartstudenttaskmanager2

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.smartstudenttaskmanager2.database.TaskDatabase
import com.example.smartstudenttaskmanager2.utils.PasswordUtils
import com.example.smartstudenttaskmanager2.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val cbRemember = findViewById<CheckBox>(R.id.cbRemember)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvRegister = findViewById<TextView>(R.id.tvRegister)

        val database = TaskDatabase.getDatabase(this)
        val session = SessionManager(this)

        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        btnLogin.setOnClickListener {
            val email = edtEmail.text.toString().trim().lowercase()
            val password = edtPassword.text.toString()

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                edtEmail.error = "Email không hợp lệ"
                edtEmail.requestFocus()
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                edtPassword.error = "Vui lòng nhập mật khẩu"
                edtPassword.requestFocus()
                return@setOnClickListener
            }

            btnLogin.isEnabled = false

            lifecycleScope.launch {
                // Tìm tài khoản + kiểm tra mật khẩu ở luồng nền
                val user = withContext(Dispatchers.IO) {
                    val found = database.userDao().getUserByEmail(email)
                    if (found != null &&
                        PasswordUtils.verify(password, found.salt, found.passwordHash)
                    ) found else null
                }

                if (user == null) {
                    btnLogin.isEnabled = true
                    Toast.makeText(
                        this@LoginActivity,
                        "Email hoặc mật khẩu không đúng",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }

                session.saveLogin(user, cbRemember.isChecked)

                // Vào Home và xóa các màn cũ khỏi bộ nhớ Back
                val intent = Intent(this@LoginActivity, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
            }
        }
    }
}