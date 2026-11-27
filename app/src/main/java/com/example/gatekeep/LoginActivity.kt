package com.example.gatekeep

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        dbHelper = DatabaseHelper(this)

        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val email = etEmail.text?.toString()?.trim() ?: ""
            val password = etPassword.text?.toString()?.trim() ?: ""

            if (email.isEmpty()) {
                etEmail.error = getString(R.string.err_empty_email)
                etEmail.requestFocus()
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = getString(R.string.err_invalid_email)
                etEmail.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                etPassword.error = getString(R.string.err_empty_password)
                etPassword.requestFocus()
                return@setOnClickListener
            }

            val user = dbHelper.loginUser(email, password)
            if (user == null) {
                Toast.makeText(this, R.string.err_invalid_credentials, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!user.isActive) {
                Toast.makeText(this, R.string.err_account_inactive, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // Authentication & Authorization successful
            Toast.makeText(this, "${getString(R.string.lbl_welcome)} ${user.name}", Toast.LENGTH_SHORT).show()

            val intent = when (user.role.uppercase()) {
                "SECURITY" -> Intent(this, SecurityDashboardActivity::class.java)
                "HOMEOWNER" -> Intent(this, HomeownerDashboardActivity::class.java)
                "ADMIN" -> Intent(this, AdminDashboardActivity::class.java)
                else -> Intent(this, LoginActivity::class.java)
            }

            intent.putExtra("USER_ID", user.userId)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}