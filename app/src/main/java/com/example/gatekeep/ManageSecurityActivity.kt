package com.example.gatekeep

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gatekeep.adapters.SecurityStaffAdapter
import com.google.android.material.textfield.TextInputEditText

class ManageSecurityActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    private lateinit var etGuardName: TextInputEditText
    private lateinit var etGuardEmail: TextInputEditText
    private lateinit var etGuardContact: TextInputEditText
    private lateinit var etGuardPassword: TextInputEditText
    private lateinit var btnAddGuard: Button
    private lateinit var rvGuards: RecyclerView
    private lateinit var adapter: SecurityStaffAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_security)

        dbHelper = DatabaseHelper(this)

        etGuardName = findViewById(R.id.etGuardName)
        etGuardEmail = findViewById(R.id.etGuardEmail)
        etGuardContact = findViewById(R.id.etGuardContact)
        etGuardPassword = findViewById(R.id.etGuardPassword)
        btnAddGuard = findViewById(R.id.btnAddGuard)
        rvGuards = findViewById(R.id.rvGuards)

        adapter = SecurityStaffAdapter(
            guards = emptyList(),
            onStatusChanged = { user, isActive ->
                dbHelper.updateUserStatus(user.userId, isActive)
                Toast.makeText(this, R.string.msg_guard_status_updated, Toast.LENGTH_SHORT).show()
            },
            onDeleteClick = { guard -> showDeleteConfirmationDialog(guard) }
        )

        rvGuards.layoutManager = LinearLayoutManager(this)
        rvGuards.adapter = adapter

        btnAddGuard.setOnClickListener {
            val name = etGuardName.text?.toString()?.trim() ?: ""
            val email = etGuardEmail.text?.toString()?.trim() ?: ""
            val contact = etGuardContact.text?.toString()?.trim() ?: ""
            val password = etGuardPassword.text?.toString()?.trim() ?: ""

            if (name.isEmpty()) {
                etGuardName.error = "Name required"
                return@setOnClickListener
            }

            if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etGuardEmail.error = getString(R.string.err_invalid_email)
                return@setOnClickListener
            }

            if (contact.isEmpty()) {
                etGuardContact.error = "Contact required"
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                etGuardPassword.error = getString(R.string.err_empty_password)
                return@setOnClickListener
            }

            val rowId = dbHelper.addUser(name, email, password, "SECURITY", contact)
            if (rowId != -1L) {
                Toast.makeText(this, R.string.msg_guard_added, Toast.LENGTH_SHORT).show()
                etGuardName.text?.clear()
                etGuardEmail.text?.clear()
                etGuardContact.text?.clear()
                etGuardPassword.text?.clear()
                loadGuards()
            } else {
                Toast.makeText(this, R.string.err_duplicate_email, Toast.LENGTH_LONG).show()
            }
        }

        loadGuards()
    }

    private fun loadGuards() {
        val guards = dbHelper.getUsersByRole("SECURITY")
        adapter.updateList(guards)
    }

    private fun showDeleteConfirmationDialog(guard: User) {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_delete_guard_title)
            .setMessage(getString(R.string.dialog_delete_guard_msg))
            .setPositiveButton(R.string.btn_confirm_delete) { _, _ ->
                val deleted = dbHelper.deleteUser(guard.userId)
                if (deleted) {
                    Toast.makeText(this, R.string.msg_guard_deleted, Toast.LENGTH_SHORT).show()
                    loadGuards()
                } else {
                    Toast.makeText(this, "Failed to delete security guard account.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }
}