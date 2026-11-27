package com.example.gatekeep.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gatekeep.Block
import com.example.gatekeep.R

class BlockAdapter(
    private var blocks: List<Block>
) : RecyclerView.Adapter<BlockAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvBlockName: TextView = itemView.findViewById(R.id.tvBlockName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_block, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = blocks[position]
        holder.tvBlockName.text = item.blockName
    }

    override fun getItemCount(): Int = blocks.size

    fun updateList(newList: List<Block>) {
        blocks = newList
        notifyDataSetChanged()
    }
}