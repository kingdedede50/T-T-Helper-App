package com.example.tthelperapp

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.tthelperapp.data.InventoryItem

class LoggerAdapter : ListAdapter<InventoryItem, LoggerAdapter.LoggerViewHolder>(LoggerDiffCallback()) {

    // This map stores the ID of the item and the count the user typed in.
    // We use Float to support partial units (e.g., 1.5 cases).
    val currentCounts = mutableMapOf<Int, Float>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LoggerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_logger, parent, false)
        return LoggerViewHolder(view)
    }

    override fun onBindViewHolder(holder: LoggerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class LoggerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvLogItemName)
        private val tvUnit: TextView = itemView.findViewById(R.id.tvLogUnitSize)
        private val etCount: EditText = itemView.findViewById(R.id.etLogCount)

        fun bind(item: InventoryItem) {
            tvName.text = item.name
            tvUnit.text = "Unit: ${item.unitSize}"

            // Important: Remove previous listener before setting text to avoid infinite loops
            etCount.tag = null

            // Restore value from map if user already typed something and scrolled away
            val existingCount = currentCounts[item.id]
            etCount.setText(existingCount?.toString() ?: "")

            // Listen for changes and save them to our map immediately
            etCount.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {
                    val input = s.toString().toFloatOrNull()
                    if (input != null) {
                        currentCounts[item.id] = input
                    } else {
                        currentCounts.remove(item.id)
                    }
                }
            })
        }
    }

    class LoggerDiffCallback : DiffUtil.ItemCallback<InventoryItem>() {
        override fun areItemsTheSame(oldItem: InventoryItem, newItem: InventoryItem): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: InventoryItem, newItem: InventoryItem): Boolean = oldItem == newItem
    }
}