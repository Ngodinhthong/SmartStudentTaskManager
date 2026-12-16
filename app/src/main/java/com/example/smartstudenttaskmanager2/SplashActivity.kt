package com.example.smartstudenttaskmanager2

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.smartstudenttaskmanager2.utils.SessionManager

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({

            // Đã đăng nhập + có tick "Ghi nhớ" -> vào thẳng Home, còn lại -> Login
            val next = if (SessionManager(this).shouldAutoLogin()) {
                MainActivity::class.java
            } else {
                LoginActivity::class.java
            }

            startActivity(Intent(this, next))
            finish()

        }, 2500)
    }
}