package com.example.smartstudenttaskmanager2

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
import com.example.smartstudenttaskmanager2.database.User
import com.example.smartstudenttaskmanager2.utils.PasswordUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val edtFullName = findViewById<EditText>(R.id.edtFullName)
        val edtEmail = findViewById<EditText>(R.id.edtRegisterEmail)
        val edtPassword = findViewById<EditText>(R.id.edtRegisterPassword)
        val edtConfirm = findViewById<EditText>(R.id.edtConfirmPassword)
        val cbTerms = findViewById<CheckBox>(R.id.cbTerms)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val tvGoLogin = findViewById<TextView>(R.id.tvGoLogin)

        val database = TaskDatabase.getDatabase(this)

        // Quay lại màn Đăng nhập
        tvGoLogin.setOnClickListener { finish() }

        btnRegister.setOnClickListener {
            val fullName = edtFullName.text.toString().trim()
            val email = edtEmail.text.toString().trim().lowercase()
            val password = edtPassword.text.toString()
            val confirm = edtConfirm.text.toString()

            // ----- Kiểm tra dữ liệu nhập -----
            if (fullName.isEmpty()) {
                edtFullName.error = "Vui lòng nhập họ và tên"
                edtFullName.requestFocus()
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                edtEmail.error = "Email không hợp lệ"
                edtEmail.requestFocus()
                return@setOnClickListener
            }
            if (password.length < 6) {
                edtPassword.error = "Mật khẩu phải có ít nhất 6 ký tự"
                edtPassword.requestFocus()
                return@setOnClickListener
            }
            if (password != confirm) {
                edtConfirm.error = "Mật khẩu xác nhận không khớp"
                edtConfirm.requestFocus()
                return@setOnClickListener
            }
            if (!cbTerms.isChecked) {
                Toast.makeText(this, "Bạn cần đồng ý với điều khoản sử dụng", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ----- Lưu vào database (chạy ở luồng nền) -----
            btnRegister.isEnabled = false

            lifecycleScope.launch {
                val newId = withContext(Dispatchers.IO) {
                    val salt = PasswordUtils.generateSalt()
                    val user = User(
                        fullName = fullName,
                        email = email,
                        passwordHash = PasswordUtils.hash(password, salt),
                        salt = salt
                    )
                    database.userDao().insertUser(user)   // trả về -1 nếu trùng email
                }

                if (newId == -1L) {
                    btnRegister.isEnabled = true
                    edtEmail.error = "Email này đã được đăng ký"
                    edtEmail.requestFocus()
                    return@launch
                }

                Toast.makeText(
                    this@RegisterActivity,
                    "Đăng ký thành công! Hãy đăng nhập.",
                    Toast.LENGTH_LONG
                ).show()
                finish()   // quay về màn Đăng nhập
            }
        }
    }
}