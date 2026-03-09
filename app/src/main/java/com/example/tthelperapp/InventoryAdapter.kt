package com.example.tthelperapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class InventoryAdapter(private val onItemClick: (InventoryItem) -> Unit) :
    ListAdapter<InventoryItem, InventoryAdapter.InventoryViewHolder>(InventoryDiffCallback()) {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InventoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_inventory, parent, false)
        return InventoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: InventoryViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)

        // Add the click listener
        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    class InventoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvItemName)
        private val tvNumber: TextView = itemView.findViewById(R.id.tvItemNumber)
        private val tvUnit: TextView = itemView.findViewById(R.id.tvUnitSize)
        private val tvQty: TextView = itemView.findViewById(R.id.tvQuantity)

        fun bind(item: InventoryItem) {
            tvName.text = item.name
            tvNumber.text = "ID: ${item.itemNumber}"
            tvUnit.text = "Unit: ${item.unitSize}"
            tvQty.text = "Qty: ${item.quantity}"

            // Logic: Change text color if stock is low (Example: < 5)
            if (item.quantity < 5) {
                tvQty.setTextColor(itemView.context.getColor(android.R.color.holo_red_dark))
            } else {
                tvQty.setTextColor(itemView.context.getColor(android.R.color.black))
            }
        }
    }

    // This makes list updates super smooth and efficient
    class InventoryDiffCallback : DiffUtil.ItemCallback<InventoryItem>() {
        override fun areItemsTheSame(oldItem: InventoryItem, newItem: InventoryItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: InventoryItem, newItem: InventoryItem): Boolean {
            return oldItem == newItem
        }
    }
}