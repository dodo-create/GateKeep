package com.example.gatekeep

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gatekeep.adapters.HomeownerAdapter
import com.google.android.material.textfield.TextInputEditText

class ManageHomeownersActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var allBlocks: List<Block> = emptyList()

    private lateinit var etHomeownerName: TextInputEditText
    private lateinit var etHomeownerEmail: TextInputEditText
    private lateinit var etHomeownerContact: TextInputEditText
    private lateinit var etHomeownerPassword: TextInputEditText
    private lateinit var spBlock: Spinner
    private lateinit var etFlatNumber: TextInputEditText
    private lateinit var btnRegisterHomeowner: Button
    private lateinit var tvEmptyHomeowners: TextView
    private lateinit var rvHomeowners: RecyclerView
    private lateinit var adapter: HomeownerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_homeowners)

        dbHelper = DatabaseHelper(this)

        etHomeownerName = findViewById(R.id.etHomeownerName)
        etHomeownerEmail = findViewById(R.id.etHomeownerEmail)
        etHomeownerContact = findViewById(R.id.etHomeownerContact)
        etHomeownerPassword = findViewById(R.id.etHomeownerPassword)
        spBlock = findViewById(R.id.spBlock)
        etFlatNumber = findViewById(R.id.etFlatNumber)
        btnRegisterHomeowner = findViewById(R.id.btnRegisterHomeowner)
        tvEmptyHomeowners = findViewById(R.id.tvEmptyHomeowners)
        rvHomeowners = findViewById(R.id.rvHomeowners)

        adapter = HomeownerAdapter(
            flats = emptyList(),
            onDeleteClick = { flat -> showDeleteConfirmationDialog(flat) }
        )
        rvHomeowners.layoutManager = LinearLayoutManager(this)
        rvHomeowners.adapter = adapter

        loadBlocksSpinner()

        btnRegisterHomeowner.setOnClickListener {
            val name = etHomeownerName.text?.toString()?.trim() ?: ""
            val email = etHomeownerEmail.text?.toString()?.trim() ?: ""
            val contact = etHomeownerContact.text?.toString()?.trim() ?: ""
            val password = etHomeownerPassword.text?.toString()?.trim() ?: ""
            val flatNum = etFlatNumber.text?.toString()?.trim() ?: ""

            if (name.isEmpty()) {
                etHomeownerName.error = "Name required"
                return@setOnClickListener
            }

            if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etHomeownerEmail.error = getString(R.string.err_invalid_email)
                return@setOnClickListener
            }

            if (contact.isEmpty()) {
                etHomeownerContact.error = "Contact required"
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                etHomeownerPassword.error = getString(R.string.err_empty_password)
                return@setOnClickListener
            }

            if (flatNum.isEmpty()) {
                etFlatNumber.error = getString(R.string.err_empty_flat)
                return@setOnClickListener
            }

            val selectedBlockIndex = spBlock.selectedItemPosition
            if (selectedBlockIndex < 0 || selectedBlockIndex >= allBlocks.size) {
                Toast.makeText(this, R.string.err_no_block_selected, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedBlock = allBlocks[selectedBlockIndex]

            // Check if flat already exists in selected block
            val existingFlat = dbHelper.getFlatByBlockAndNumber(selectedBlock.blockId, flatNum)
            if (existingFlat != null) {
                Toast.makeText(this, R.string.err_duplicate_flat, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // Create homeowner user account
            val userId = dbHelper.addUser(name, email, password, "HOMEOWNER", contact)
            if (userId == -1L) {
                Toast.makeText(this, R.string.err_duplicate_email, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // Associate flat with block & homeowner
            val flatId = dbHelper.addFlat(flatNum, selectedBlock.blockId, userId)
            if (flatId != -1L) {
                Toast.makeText(this, R.string.msg_homeowner_registered, Toast.LENGTH_SHORT).show()
                etHomeownerName.text?.clear()
                etHomeownerEmail.text?.clear()
                etHomeownerContact.text?.clear()
                etHomeownerPassword.text?.clear()
                etFlatNumber.text?.clear()
                loadHomeowners()
            } else {
                Toast.makeText(this, "Error linking flat.", Toast.LENGTH_SHORT).show()
            }
        }

        loadHomeowners()
    }

    private fun loadBlocksSpinner() {
        allBlocks = dbHelper.getAllBlocks()
        val blockNames = allBlocks.map { it.blockName }
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, blockNames)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spBlock.adapter = spinnerAdapter
    }

    private fun loadHomeowners() {
        val flats = dbHelper.getAllFlatsWithDetails()
        adapter.updateList(flats)

        if (flats.isEmpty()) {
            tvEmptyHomeowners.visibility = View.VISIBLE
            rvHomeowners.visibility = View.GONE
        } else {
            tvEmptyHomeowners.visibility = View.GONE
            rvHomeowners.visibility = View.VISIBLE
        }
    }

    private fun showDeleteConfirmationDialog(flat: Flat) {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_delete_homeowner_title)
            .setMessage(getString(R.string.dialog_delete_homeowner_msg))
            .setPositiveButton(R.string.btn_confirm_delete) { _, _ ->
                val deleted = dbHelper.deleteUser(flat.homeownerId)
                if (deleted) {
                    Toast.makeText(this, R.string.msg_homeowner_deleted, Toast.LENGTH_SHORT).show()
                    loadHomeowners()
                } else {
                    Toast.makeText(this, "Failed to delete homeowner account.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }
}