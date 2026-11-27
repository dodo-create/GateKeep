package com.example.gatekeep

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gatekeep.adapters.AssignmentAdapter

class AssignmentLogsActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    private lateinit var tvEmptyAssignments: TextView
    private lateinit var rvAssignments: RecyclerView
    private lateinit var adapter: AssignmentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assignment_logs)

        dbHelper = DatabaseHelper(this)

        tvEmptyAssignments = findViewById(R.id.tvEmptyAssignments)
        rvAssignments = findViewById(R.id.rvAssignments)

        adapter = AssignmentAdapter(
            assignments = emptyList(),
            onDeleteClick = { assignment ->
                val deleted = dbHelper.deleteAssignment(assignment.assignmentId)
                if (deleted) {
                    Toast.makeText(this, R.string.msg_assignment_deleted, Toast.LENGTH_SHORT).show()
                    loadAssignments()
                }
            }
        )

        rvAssignments.layoutManager = LinearLayoutManager(this)
        rvAssignments.adapter = adapter

        loadAssignments()
    }

    override fun onResume() {
        super.onResume()
        loadAssignments()
    }

    private fun loadAssignments() {
        val list = dbHelper.getAllAssignments()
        adapter.updateList(list)

        if (list.isEmpty()) {
            tvEmptyAssignments.visibility = View.VISIBLE
            rvAssignments.visibility = View.GONE
        } else {
            tvEmptyAssignments.visibility = View.GONE
            rvAssignments.visibility = View.VISIBLE
        }
    }
}