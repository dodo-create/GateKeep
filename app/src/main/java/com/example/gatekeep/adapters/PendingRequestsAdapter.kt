package com.example.gatekeep.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gatekeep.R
import com.example.gatekeep.VisitorRequest

class PendingRequestsAdapter(
    private var requests: List<VisitorRequest>,
    private val onAcceptClick: (VisitorRequest) -> Unit,
    private val onDenyClick: (VisitorRequest) -> Unit
) : RecyclerView.Adapter<PendingRequestsAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvVisitorName: TextView = itemView.findViewById(R.id.tvVisitorName)
        val tvVisitorContact: TextView = itemView.findViewById(R.id.tvVisitorContact)
        val tvPurpose: TextView = itemView.findViewById(R.id.tvPurpose)
        val tvGuardName: TextView = itemView.findViewById(R.id.tvGuardName)
        val tvRemarks: TextView = itemView.findViewById(R.id.tvRemarks)
        val tvTimestamp: TextView = itemView.findViewById(R.id.tvTimestamp)
        val btnAccept: Button = itemView.findViewById(R.id.btnAccept)
        val btnDeny: Button = itemView.findViewById(R.id.btnDeny)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_pending_request, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = requests[position]
        val context = holder.itemView.context

        holder.tvVisitorName.text = item.visitorName
        holder.tvVisitorContact.text = item.visitorContact
        holder.tvPurpose.text = context.getString(R.string.lbl_purpose_detail, item.purpose)
        holder.tvGuardName.text = context.getString(R.string.lbl_guard_detail, item.guardName ?: "")
        holder.tvTimestamp.text = context.getString(R.string.lbl_time_detail, item.requestTimestamp)

        if (!item.remarks.isNullOrEmpty()) {
            holder.tvRemarks.visibility = View.VISIBLE
            holder.tvRemarks.text = context.getString(R.string.lbl_remarks_detail, item.remarks)
        } else {
            holder.tvRemarks.visibility = View.GONE
        }

        holder.btnAccept.setOnClickListener {
            holder.btnAccept.isEnabled = false
            holder.btnDeny.isEnabled = false
            onAcceptClick(item)
        }

        holder.btnDeny.setOnClickListener {
            holder.btnAccept.isEnabled = false
            holder.btnDeny.isEnabled = false
            onDenyClick(item)
        }
    }

    override fun getItemCount(): Int = requests.size

    fun updateList(newList: List<VisitorRequest>) {
        requests = newList
        notifyDataSetChanged()
    }
}