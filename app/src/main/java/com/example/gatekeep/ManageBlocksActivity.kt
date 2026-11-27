package com.example.gatekeep

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gatekeep.adapters.BlockAdapter
import com.google.android.material.textfield.TextInputEditText

class ManageBlocksActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    private lateinit var etBlockName: TextInputEditText
    private lateinit var btnAddBlock: Button
    private lateinit var tvEmptyBlocks: TextView
    private lateinit var rvBlocks: RecyclerView
    private lateinit var adapter: BlockAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_blocks)

        dbHelper = DatabaseHelper(this)

        etBlockName = findViewById(R.id.etBlockName)
        btnAddBlock = findViewById(R.id.btnAddBlock)
        tvEmptyBlocks = findViewById(R.id.tvEmptyBlocks)
        rvBlocks = findViewById(R.id.rvBlocks)

        adapter = BlockAdapter(emptyList())
        rvBlocks.layoutManager = LinearLayoutManager(this)
        rvBlocks.adapter = adapter

        btnAddBlock.setOnClickListener {
            val name = etBlockName.text?.toString()?.trim() ?: ""

            if (name.isEmpty()) {
                etBlockName.error = getString(R.string.err_empty_block_name)
                return@setOnClickListener
            }

            val rowId = dbHelper.addBlock(name)
            if (rowId != -1L) {
                Toast.makeText(this, R.string.msg_block_added, Toast.LENGTH_SHORT).show()
                etBlockName.text?.clear()
                loadBlocks()
            } else {
                Toast.makeText(this, R.string.err_duplicate_block, Toast.LENGTH_LONG).show()
            }
        }

        loadBlocks()
    }

    private fun loadBlocks() {
        val blocks = dbHelper.getAllBlocks()
        adapter.updateList(blocks)

        if (blocks.isEmpty()) {
            tvEmptyBlocks.visibility = View.VISIBLE
            rvBlocks.visibility = View.GONE
        } else {
            tvEmptyBlocks.visibility = View.GONE
            rvBlocks.visibility = View.VISIBLE
        }
    }
}