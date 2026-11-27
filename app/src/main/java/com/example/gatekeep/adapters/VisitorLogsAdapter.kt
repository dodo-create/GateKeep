package com.example.gatekeep.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.gatekeep.R
import com.example.gatekeep.VisitorRequest

class VisitorLogsAdapter(
    private var requests: List<VisitorRequest>
) : RecyclerView.Adapter<VisitorLogsAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvVisitorName: TextView = itemView.findViewById(R.id.tvVisitorName)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val tvVisitorContact: TextView = itemView.findViewById(R.id.tvVisitorContact)
        val tvPurpose: TextView = itemView.findViewById(R.id.tvPurpose)
        val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val tvGuardName: TextView = itemView.findViewById(R.id.tvGuardName)
        val tvRemarks: TextView = itemView.findViewById(R.id.tvRemarks)
        val tvRequestTime: TextView = itemView.findViewById(R.id.tvRequestTime)
        val tvResponseTime: TextView = itemView.findViewById(R.id.tvResponseTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_visitor_log, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = requests[position]
        val context = holder.itemView.context

        holder.tvVisitorName.text = item.visitorName
        holder.tvVisitorContact.text = item.visitorContact
        holder.tvPurpose.text = context.getString(R.string.lbl_purpose_detail, item.purpose)
        holder.tvLocation.text = context.getString(R.string.lbl_location_detail, item.blockName ?: "", item.flatNumber ?: "")
        holder.tvGuardName.text = context.getString(R.string.lbl_guard_detail, item.guardName ?: "")
        holder.tvRequestTime.text = context.getString(R.string.lbl_time_detail, item.requestTimestamp)

        if (!item.remarks.isNullOrEmpty()) {
            holder.tvRemarks.visibility = View.VISIBLE
            holder.tvRemarks.text = context.getString(R.string.lbl_remarks_detail, item.remarks)
        } else {
            holder.tvRemarks.visibility = View.GONE
        }

        if (!item.responseTimestamp.isNullOrEmpty()) {
            holder.tvResponseTime.visibility = View.VISIBLE
            holder.tvResponseTime.text = context.getString(R.string.lbl_response_time_detail, item.responseTimestamp)
        } else {
            holder.tvResponseTime.visibility = View.GONE
        }

        when (item.status.uppercase()) {
            "ACCEPTED" -> {
                holder.tvStatus.text = context.getString(R.string.lbl_filter_accepted)
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_accepted)
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_accepted_text))
            }
            "DENIED" -> {
                holder.tvStatus.text = context.getString(R.string.lbl_filter_denied)
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_denied)
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_denied_text))
            }
            else -> {
                holder.tvStatus.text = context.getString(R.string.lbl_filter_pending)
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_pending)
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_pending_text))
            }
        }
    }

    override fun getItemCount(): Int = requests.size

    fun updateList(newList: List<VisitorRequest>) {
        requests = newList
        notifyDataSetChanged()
    }
}