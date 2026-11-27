package com.example.gatekeep

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var adminId: Long = -1L

    private lateinit var tvAdminWelcome: TextView
    private lateinit var btnLogout: Button
    private lateinit var btnManageSecurity: Button
    private lateinit var btnManageBlocks: Button
    private lateinit var btnManageHomeowners: Button
    private lateinit var btnAssignSecurity: Button
    private lateinit var btnViewAssignments: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        dbHelper = DatabaseHelper(this)
        adminId = intent.getLongExtra("USER_ID", -1L)

        val adminUser = dbHelper.getUserById(adminId)
        if (adminUser == null || adminUser.role.uppercase() != "ADMIN" || !adminUser.isActive) {
            Toast.makeText(this, "Unauthorized access", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        tvAdminWelcome = findViewById(R.id.tvAdminWelcome)
        btnLogout = findViewById(R.id.btnLogout)
        btnManageSecurity = findViewById(R.id.btnManageSecurity)
        btnManageBlocks = findViewById(R.id.btnManageBlocks)
        btnManageHomeowners = findViewById(R.id.btnManageHomeowners)
        btnAssignSecurity = findViewById(R.id.btnAssignSecurity)
        btnViewAssignments = findViewById(R.id.btnViewAssignments)

        tvAdminWelcome.text = "${getString(R.string.lbl_welcome)} ${adminUser.name}"

        btnManageSecurity.setOnClickListener {
            startActivity(Intent(this, ManageSecurityActivity::class.java))
        }

        btnManageBlocks.setOnClickListener {
            startActivity(Intent(this, ManageBlocksActivity::class.java))
        }

        btnManageHomeowners.setOnClickListener {
            startActivity(Intent(this, ManageHomeownersActivity::class.java))
        }

        btnAssignSecurity.setOnClickListener {
            startActivity(Intent(this, AssignSecurityActivity::class.java))
        }

        btnViewAssignments.setOnClickListener {
            startActivity(Intent(this, AssignmentLogsActivity::class.java))
        }

        btnLogout.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}