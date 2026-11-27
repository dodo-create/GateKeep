package com.example.gatekeep

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AssignSecurityActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var activeGuards: List<User> = emptyList()
    private var allBlocks: List<Block> = emptyList()

    private lateinit var spGuard: Spinner
    private lateinit var spBlock: Spinner
    private lateinit var tvSelectedDate: TextView
    private lateinit var btnPickDate: Button
    private lateinit var btnSaveAssignment: Button

    private val calendar = Calendar.getInstance()
    private var selectedDateStr: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assign_security)

        dbHelper = DatabaseHelper(this)

        spGuard = findViewById(R.id.spGuard)
        spBlock = findViewById(R.id.spBlock)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        btnPickDate = findViewById(R.id.btnPickDate)
        btnSaveAssignment = findViewById(R.id.btnSaveAssignment)

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        selectedDateStr = dateFormat.format(Date())
        tvSelectedDate.text = selectedDateStr

        loadSpinners()

        btnPickDate.setOnClickListener {
            val datePickerDialog = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(Calendar.YEAR, year)
                    calendar.set(Calendar.MONTH, month)
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    selectedDateStr = dateFormat.format(calendar.time)
                    tvSelectedDate.text = selectedDateStr
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.show()
        }

        btnSaveAssignment.setOnClickListener {
            val guardIndex = spGuard.selectedItemPosition
            val blockIndex = spBlock.selectedItemPosition

            if (guardIndex < 0 || guardIndex >= activeGuards.size) {
                Toast.makeText(this, "Please select a security guard", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (blockIndex < 0 || blockIndex >= allBlocks.size) {
                Toast.makeText(this, "Please select a block", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val guard = activeGuards[guardIndex]
            val block = allBlocks[blockIndex]

            if (!guard.isActive) {
                Toast.makeText(this, R.string.err_guard_inactive_assignment, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // Verify guard is not already assigned on selected date (1 block per guard per date rule)
            if (dbHelper.isGuardAssignedOnDate(guard.userId, selectedDateStr)) {
                Toast.makeText(this, R.string.err_duplicate_assignment, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val assignmentId = dbHelper.addAssignment(guard.userId, block.blockId, selectedDateStr)
            if (assignmentId != -1L) {
                Toast.makeText(this, R.string.msg_assignment_saved, Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Failed to save assignment.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadSpinners() {
        activeGuards = dbHelper.getUsersByRole("SECURITY").filter { it.isActive }
        val guardNames = activeGuards.map { "${it.name} (${it.email})" }
        val guardAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, guardNames)
        guardAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spGuard.adapter = guardAdapter

        allBlocks = dbHelper.getAllBlocks()
        val blockNames = allBlocks.map { it.blockName }
        val blockAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, blockNames)
        blockAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spBlock.adapter = blockAdapter
    }
}