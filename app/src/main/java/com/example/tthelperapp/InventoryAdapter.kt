package com.example.tthelperapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.tthelperapp.data.InventoryItem

class InventoryAdapter(private val onItemClick: (InventoryItem) -> Unit) :
    ListAdapter<InventoryItem, InventoryAdapter.InventoryViewHolder>(InventoryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InventoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_inventory, parent, false)
        return InventoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: InventoryViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item, onItemClick)
    }

    class InventoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvItemName)
        private val tvNumber: TextView = itemView.findViewById(R.id.tvItemNumber)
        private val tvUnit: TextView = itemView.findViewById(R.id.tvUnitSize)
        private val tvQty: TextView = itemView.findViewById(R.id.tvQuantity)

        fun bind(item: InventoryItem, onItemClick: (InventoryItem) -> Unit) {
            tvName.text = item.name
            // Updated to use orderNumber from your new schema
            tvNumber.text = "Order #: ${item.orderNumber}"
            tvUnit.text = "Unit: ${item.unitSize}"
            tvQty.text = "Qty: ${item.quantity}"

            // Smart Logic: Compare current quantity to the idealStockLevel from your table
            if (item.quantity < item.idealStockLevel) {
                tvQty.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.holo_red_dark))
            } else {
                tvQty.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.black))
            }

            itemView.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    class InventoryDiffCallback : DiffUtil.ItemCallback<InventoryItem>() {
        override fun areItemsTheSame(oldItem: InventoryItem, newItem: InventoryItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: InventoryItem, newItem: InventoryItem): Boolean {
            // This works perfectly as long as InventoryItem is a 'data class'
            return oldItem == newItem
        }
    }
}