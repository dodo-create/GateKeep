package com.example.gatekeep.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.gatekeep.R
import com.example.gatekeep.User

class SecurityStaffAdapter(
    private var guards: List<User>,
    private val onStatusChanged: (User, Boolean) -> Unit,
    private val onDeleteClick: (User) -> Unit
) : RecyclerView.Adapter<SecurityStaffAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvGuardName: TextView = itemView.findViewById(R.id.tvGuardName)
        val tvGuardEmail: TextView = itemView.findViewById(R.id.tvGuardEmail)
        val tvGuardContact: TextView = itemView.findViewById(R.id.tvGuardContact)
        val switchActive: SwitchCompat = itemView.findViewById(R.id.switchActive)
        val btnDeleteGuard: ImageButton = itemView.findViewById(R.id.btnDeleteGuard)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_security_guard, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = guards[position]

        holder.tvGuardName.text = item.name
        holder.tvGuardEmail.text = item.email
        holder.tvGuardContact.text = item.contact

        // Remove listener temporarily to avoid triggering callback during scroll binding
        holder.switchActive.setOnCheckedChangeListener(null)
        holder.switchActive.isChecked = item.isActive

        holder.switchActive.setOnCheckedChangeListener { _, isChecked ->
            onStatusChanged(item, isChecked)
        }

        holder.btnDeleteGuard.setOnClickListener {
            onDeleteClick(item)
        }
    }

    override fun getItemCount(): Int = guards.size

    fun updateList(newList: List<User>) {
        guards = newList
        notifyDataSetChanged()
    }
}