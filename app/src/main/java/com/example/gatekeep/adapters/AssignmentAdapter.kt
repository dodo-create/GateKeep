package com.example.gatekeep.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gatekeep.R
import com.example.gatekeep.SecurityAssignment

class AssignmentAdapter(
    private var assignments: List<SecurityAssignment>,
    private val onDeleteClick: (SecurityAssignment) -> Unit
) : RecyclerView.Adapter<AssignmentAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvGuardName: TextView = itemView.findViewById(R.id.tvGuardName)
        val tvBlockName: TextView = itemView.findViewById(R.id.tvBlockName)
        val tvAssignedDate: TextView = itemView.findViewById(R.id.tvAssignedDate)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_assignment, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = assignments[position]

        holder.tvGuardName.text = item.guardName ?: "Security Guard"
        holder.tvBlockName.text = item.blockName ?: "Block"
        holder.tvAssignedDate.text = item.assignedDate

        holder.btnDelete.setOnClickListener {
            onDeleteClick(item)
        }
    }

    override fun getItemCount(): Int = assignments.size

    fun updateList(newList: List<SecurityAssignment>) {
        assignments = newList
        notifyDataSetChanged()
    }
}