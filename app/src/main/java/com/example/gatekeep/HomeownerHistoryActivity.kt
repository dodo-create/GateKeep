package com.example.gatekeep

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gatekeep.adapters.VisitorLogsAdapter

class HomeownerHistoryActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var homeownerId: Long = -1L
    private var currentFilter: String = "ALL"

    private lateinit var rvVisitorHistory: RecyclerView
    private lateinit var tvEmptyHistory: TextView
    private lateinit var adapter: VisitorLogsAdapter

    private lateinit var btnFilterAll: Button
    private lateinit var btnFilterPending: Button
    private lateinit var btnFilterAccepted: Button
    private lateinit var btnFilterDenied: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_homeowner_history)

        dbHelper = DatabaseHelper(this)
        homeownerId = intent.getLongExtra("USER_ID", -1L)

        rvVisitorHistory = findViewById(R.id.rvVisitorHistory)
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory)

        btnFilterAll = findViewById(R.id.btnFilterAll)
        btnFilterPending = findViewById(R.id.btnFilterPending)
        btnFilterAccepted = findViewById(R.id.btnFilterAccepted)
        btnFilterDenied = findViewById(R.id.btnFilterDenied)

        adapter = VisitorLogsAdapter(emptyList())
        rvVisitorHistory.layoutManager = LinearLayoutManager(this)
        rvVisitorHistory.adapter = adapter

        btnFilterAll.setOnClickListener { setFilter("ALL") }
        btnFilterPending.setOnClickListener { setFilter("PENDING") }
        btnFilterAccepted.setOnClickListener { setFilter("ACCEPTED") }
        btnFilterDenied.setOnClickListener { setFilter("DENIED") }

        loadHistory()
    }

    override fun onResume() {
        super.onResume()
        loadHistory()
    }

    private fun setFilter(filter: String) {
        currentFilter = filter
        loadHistory()
    }

    private fun loadHistory() {
        val list = dbHelper.getRequestsByHomeowner(homeownerId, currentFilter)
        adapter.updateList(list)

        if (list.isEmpty()) {
            tvEmptyHistory.visibility = View.VISIBLE
            rvVisitorHistory.visibility = View.GONE
        } else {
            tvEmptyHistory.visibility = View.GONE
            rvVisitorHistory.visibility = View.VISIBLE
        }
    }
}