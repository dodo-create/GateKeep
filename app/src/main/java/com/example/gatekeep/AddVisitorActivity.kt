package com.example.gatekeep

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddVisitorActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var guardId: Long = -1L
    private var assignedBlocks: List<Block> = emptyList()

    private lateinit var etVisitorName: TextInputEditText
    private lateinit var etVisitorContact: TextInputEditText
    private lateinit var etPurpose: TextInputEditText
    private lateinit var spBlock: Spinner
    private lateinit var etFlatNumber: TextInputEditText
    private lateinit var etRemarks: TextInputEditText
    private lateinit var btnSubmit: Button
    private lateinit var btnCancel: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_visitor)

        dbHelper = DatabaseHelper(this)
        guardId = intent.getLongExtra("USER_ID", -1L)

        etVisitorName = findViewById(R.id.etVisitorName)
        etVisitorContact = findViewById(R.id.etVisitorContact)
        etPurpose = findViewById(R.id.etPurpose)
        spBlock = findViewById(R.id.spBlock)
        etFlatNumber = findViewById(R.id.etFlatNumber)
        etRemarks = findViewById(R.id.etRemarks)
        btnSubmit = findViewById(R.id.btnSubmit)
        btnCancel = findViewById(R.id.btnCancel)

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = dateFormat.format(Date())

        assignedBlocks = dbHelper.getGuardAssignedBlocksForDate(guardId, todayStr)

        if (assignedBlocks.isEmpty()) {
            Toast.makeText(this, R.string.err_guard_not_assigned, Toast.LENGTH_LONG).show()
            finish()
            return
        }

        val blockNames = assignedBlocks.map { it.blockName }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, blockNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spBlock.adapter = adapter

        btnCancel.setOnClickListener { finish() }

        btnSubmit.setOnClickListener {
            val name = etVisitorName.text?.toString()?.trim() ?: ""
            val contact = etVisitorContact.text?.toString()?.trim() ?: ""
            val purpose = etPurpose.text?.toString()?.trim() ?: ""
            val flatNum = etFlatNumber.text?.toString()?.trim() ?: ""
            val remarks = etRemarks.text?.toString()?.trim() ?: ""

            if (name.isEmpty()) {
                etVisitorName.error = getString(R.string.err_empty_visitor_name)
                etVisitorName.requestFocus()
                return@setOnClickListener
            }

            if (contact.isEmpty()) {
                etVisitorContact.error = getString(R.string.err_empty_visitor_contact)
                etVisitorContact.requestFocus()
                return@setOnClickListener
            }

            if (contact.length < 10) {
                etVisitorContact.error = getString(R.string.err_invalid_visitor_contact)
                etVisitorContact.requestFocus()
                return@setOnClickListener
            }

            if (purpose.isEmpty()) {
                etPurpose.error = getString(R.string.err_empty_purpose)
                etPurpose.requestFocus()
                return@setOnClickListener
            }

            if (flatNum.isEmpty()) {
                etFlatNumber.error = getString(R.string.err_empty_flat)
                etFlatNumber.requestFocus()
                return@setOnClickListener
            }

            val selectedBlockIndex = spBlock.selectedItemPosition
            if (selectedBlockIndex < 0 || selectedBlockIndex >= assignedBlocks.size) {
                Toast.makeText(this, R.string.err_no_block_selected, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedBlock = assignedBlocks[selectedBlockIndex]

            // Re-verify assignment on current date
            if (!dbHelper.isGuardAssignedToBlockOnDate(guardId, selectedBlock.blockId, todayStr)) {
                Toast.makeText(this, R.string.err_guard_not_assigned, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // Verify flat exists in selected block and has homeowner
            val flat = dbHelper.getFlatByBlockAndNumber(selectedBlock.blockId, flatNum)
            if (flat == null) {
                Toast.makeText(this, R.string.err_invalid_flat_association, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            btnSubmit.isEnabled = false

            val reqId = dbHelper.addVisitorRequest(
                visitorName = name,
                visitorContact = contact,
                purpose = purpose,
                remarks = remarks.ifEmpty { null },
                flatId = flat.flatId,
                blockId = selectedBlock.blockId,
                guardId = guardId,
                homeownerId = flat.homeownerId
            )

            if (reqId != -1L) {
                // Send local notification for homeowner
                NotificationHelper.sendVisitorNotification(
                    context = this,
                    visitorName = name,
                    purpose = purpose,
                    flatNumber = flat.flatNumber,
                    blockName = selectedBlock.blockName,
                    homeownerId = flat.homeownerId
                )

                Toast.makeText(this, R.string.msg_request_submitted, Toast.LENGTH_LONG).show()
                finish()
            } else {
                btnSubmit.isEnabled = true
                Toast.makeText(this, "Failed to submit request. Try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}