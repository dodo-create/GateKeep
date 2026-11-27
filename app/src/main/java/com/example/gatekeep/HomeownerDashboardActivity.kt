package com.example.gatekeep

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gatekeep.adapters.PendingRequestsAdapter

class HomeownerDashboardActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var homeownerId: Long = -1L

    private lateinit var tvHomeownerWelcome: TextView
    private lateinit var tvFlatInfo: TextView
    private lateinit var btnLogout: Button
    private lateinit var btnViewHistory: Button
    private lateinit var tvEmptyPending: TextView
    private lateinit var rvPendingRequests: RecyclerView
    private lateinit var adapter: PendingRequestsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_homeowner_dashboard)

        dbHelper = DatabaseHelper(this)
        homeownerId = intent.getLongExtra("USER_ID", -1L)

        val homeowner = dbHelper.getUserById(homeownerId)
        if (homeowner == null || homeowner.role.uppercase() != "HOMEOWNER" || !homeowner.isActive) {
            Toast.makeText(this, "Unauthorized access", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        tvHomeownerWelcome = findViewById(R.id.tvHomeownerWelcome)
        tvFlatInfo = findViewById(R.id.tvFlatInfo)
        btnLogout = findViewById(R.id.btnLogout)
        btnViewHistory = findViewById(R.id.btnViewHistory)
        tvEmptyPending = findViewById(R.id.tvEmptyPending)
        rvPendingRequests = findViewById(R.id.rvPendingRequests)

        tvHomeownerWelcome.text = "${getString(R.string.lbl_welcome)} ${homeowner.name}"

        val flat = dbHelper.getFlatByHomeownerId(homeownerId)
        if (flat != null) {
            tvFlatInfo.text = getString(R.string.lbl_homeowner_info, flat.flatNumber, flat.blockName ?: "")
        } else {
            tvFlatInfo.text = "Flat: Unassigned"
        }

        adapter = PendingRequestsAdapter(
            requests = emptyList(),
            onAcceptClick = { request -> handleDecision(request, "ACCEPTED") },
            onDenyClick = { request -> handleDecision(request, "DENIED") }
        )

        rvPendingRequests.layoutManager = LinearLayoutManager(this)
        rvPendingRequests.adapter = adapter

        btnViewHistory.setOnClickListener {
            val intent = Intent(this, HomeownerHistoryActivity::class.java)
            intent.putExtra("USER_ID", homeownerId)
            startActivity(intent)
        }

        btnLogout.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        loadPendingRequests()
    }

    override fun onResume() {
        super.onResume()
        val homeowner = dbHelper.getUserById(homeownerId)
        if (homeowner == null || !homeowner.isActive) {
            Toast.makeText(this, "Account no longer exists or is inactive", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }
        loadPendingRequests()
    }

    private fun handleDecision(request: VisitorRequest, status: String) {
        val success = dbHelper.updateVisitorRequestStatus(request.requestId, homeownerId, status)
        if (success) {
            val msg = if (status == "ACCEPTED") getString(R.string.msg_request_accepted) else getString(R.string.msg_request_denied)
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            loadPendingRequests()
        } else {
            Toast.makeText(this, "Unable to update request status.", Toast.LENGTH_SHORT).show()
            loadPendingRequests()
        }
    }

    private fun loadPendingRequests() {
        val pendingList = dbHelper.getRequestsByHomeowner(homeownerId, "PENDING")
        adapter.updateList(pendingList)

        if (pendingList.isEmpty()) {
            tvEmptyPending.visibility = View.VISIBLE
            rvPendingRequests.visibility = View.GONE
        } else {
            tvEmptyPending.visibility = View.GONE
            rvPendingRequests.visibility = View.VISIBLE
        }
    }
}