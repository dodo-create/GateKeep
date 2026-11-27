package com.example.gatekeep.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gatekeep.Flat
import com.example.gatekeep.R

class HomeownerAdapter(
    private var flats: List<Flat>,
    private val onDeleteClick: (Flat) -> Unit
) : RecyclerView.Adapter<HomeownerAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvHomeownerName: TextView = itemView.findViewById(R.id.tvHomeownerName)
        val tvFlatDetails: TextView = itemView.findViewById(R.id.tvFlatDetails)
        val tvHomeownerEmail: TextView = itemView.findViewById(R.id.tvHomeownerEmail)
        val tvHomeownerContact: TextView = itemView.findViewById(R.id.tvHomeownerContact)
        val btnDeleteHomeowner: ImageButton = itemView.findViewById(R.id.btnDeleteHomeowner)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_homeowner, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = flats[position]
        val context = holder.itemView.context

        holder.tvHomeownerName.text = item.homeownerName ?: context.getString(R.string.app_name)
        holder.tvFlatDetails.text = context.getString(R.string.lbl_homeowner_info, item.flatNumber, item.blockName ?: "")
        
        if (!item.homeownerEmail.isNullOrEmpty()) {
            holder.tvHomeownerEmail.visibility = View.VISIBLE
            holder.tvHomeownerEmail.text = item.homeownerEmail
        } else {
            holder.tvHomeownerEmail.visibility = View.GONE
        }

        if (!item.homeownerContact.isNullOrEmpty()) {
            holder.tvHomeownerContact.visibility = View.VISIBLE
            holder.tvHomeownerContact.text = item.homeownerContact
        } else {
            holder.tvHomeownerContact.visibility = View.GONE
        }

        holder.btnDeleteHomeowner.setOnClickListener {
            onDeleteClick(item)
        }
    }

    override fun getItemCount(): Int = flats.size

    fun updateList(newList: List<Flat>) {
        flats = newList
        notifyDataSetChanged()
    }
}