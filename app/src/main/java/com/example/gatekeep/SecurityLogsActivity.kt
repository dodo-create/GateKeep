package com.example.gatekeep

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gatekeep.adapters.VisitorLogsAdapter

class SecurityLogsActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var guardId: Long = -1L
    private var currentFilter: String = "ALL"

    private lateinit var rvVisitorLogs: RecyclerView
    private lateinit var tvEmptyLogs: TextView
    private lateinit var adapter: VisitorLogsAdapter

    private lateinit var btnFilterAll: Button
    private lateinit var btnFilterPending: Button
    private lateinit var btnFilterAccepted: Button
    private lateinit var btnFilterDenied: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_security_logs)

        dbHelper = DatabaseHelper(this)
        guardId = intent.getLongExtra("USER_ID", -1L)

        rvVisitorLogs = findViewById(R.id.rvVisitorLogs)
        tvEmptyLogs = findViewById(R.id.tvEmptyLogs)

        btnFilterAll = findViewById(R.id.btnFilterAll)
        btnFilterPending = findViewById(R.id.btnFilterPending)
        btnFilterAccepted = findViewById(R.id.btnFilterAccepted)
        btnFilterDenied = findViewById(R.id.btnFilterDenied)

        adapter = VisitorLogsAdapter(emptyList())
        rvVisitorLogs.layoutManager = LinearLayoutManager(this)
        rvVisitorLogs.adapter = adapter

        btnFilterAll.setOnClickListener { setFilter("ALL") }
        btnFilterPending.setOnClickListener { setFilter("PENDING") }
        btnFilterAccepted.setOnClickListener { setFilter("ACCEPTED") }
        btnFilterDenied.setOnClickListener { setFilter("DENIED") }

        loadLogs()
    }

    override fun onResume() {
        super.onResume()
        loadLogs()
    }

    private fun setFilter(filter: String) {
        currentFilter = filter
        loadLogs()
    }

    private fun loadLogs() {
        val list = dbHelper.getRequestsByGuard(guardId, currentFilter)
        adapter.updateList(list)

        if (list.isEmpty()) {
            tvEmptyLogs.visibility = View.VISIBLE
            rvVisitorLogs.visibility = View.GONE
        } else {
            tvEmptyLogs.visibility = View.GONE
            rvVisitorLogs.visibility = View.VISIBLE
        }
    }
}