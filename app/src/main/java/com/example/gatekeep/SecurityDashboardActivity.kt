package com.example.gatekeep

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SecurityDashboardActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var guardId: Long = -1L

    private lateinit var tvGuardWelcome: TextView
    private lateinit var tvShiftDate: TextView
    private lateinit var tvAssignedBlocks: TextView
    private lateinit var cardNoShiftWarning: View
    private lateinit var btnAddVisitor: Button
    private lateinit var btnViewVisitorLogs: Button
    private lateinit var btnLogout: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_security_dashboard)

        dbHelper = DatabaseHelper(this)
        guardId = intent.getLongExtra("USER_ID", -1L)

        val guardUser = dbHelper.getUserById(guardId)
        if (guardUser == null || guardUser.role.uppercase() != "SECURITY" || !guardUser.isActive) {
            Toast.makeText(this, "Unauthorized access", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        tvGuardWelcome = findViewById(R.id.tvGuardWelcome)
        tvShiftDate = findViewById(R.id.tvShiftDate)
        tvAssignedBlocks = findViewById(R.id.tvAssignedBlocks)
        cardNoShiftWarning = findViewById(R.id.cardNoShiftWarning)
        btnAddVisitor = findViewById(R.id.btnAddVisitor)
        btnViewVisitorLogs = findViewById(R.id.btnViewVisitorLogs)
        btnLogout = findViewById(R.id.btnLogout)

        tvGuardWelcome.text = "${getString(R.string.lbl_welcome)} ${guardUser.name}"

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = dateFormat.format(Date())
        tvShiftDate.text = "Date: $todayStr"

        loadTodayAssignment(todayStr)

        btnAddVisitor.setOnClickListener {
            val intent = Intent(this, AddVisitorActivity::class.java)
            intent.putExtra("USER_ID", guardId)
            startActivity(intent)
        }

        btnViewVisitorLogs.setOnClickListener {
            val intent = Intent(this, SecurityLogsActivity::class.java)
            intent.putExtra("USER_ID", guardId)
            startActivity(intent)
        }

        btnLogout.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        val guardUser = dbHelper.getUserById(guardId)
        if (guardUser == null || !guardUser.isActive) {
            Toast.makeText(this, "Account no longer exists or is inactive", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = dateFormat.format(Date())
        loadTodayAssignment(todayStr)
    }

    private fun loadTodayAssignment(todayStr: String) {
        val assignedBlocks = dbHelper.getGuardAssignedBlocksForDate(guardId, todayStr)
        if (assignedBlocks.isEmpty()) {
            tvAssignedBlocks.text = "${getString(R.string.lbl_todays_assignment)} None"
            cardNoShiftWarning.visibility = View.VISIBLE
            btnAddVisitor.isEnabled = false
            btnAddVisitor.alpha = 0.5f
        } else {
            val blockNames = assignedBlocks.joinToString(", ") { it.blockName }
            tvAssignedBlocks.text = "${getString(R.string.lbl_todays_assignment)} $blockNames"
            cardNoShiftWarning.visibility = View.GONE
            btnAddVisitor.isEnabled = true
            btnAddVisitor.alpha = 1.0f
        }
    }
}