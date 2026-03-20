package com.example.tthelperapp

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class LoggerAdapter : ListAdapter<InventoryItem, LoggerAdapter.LoggerViewHolder>(InventoryDiffCallback()) {

    // This map holds the "pending" counts before they are saved to the database
    val currentCounts = mutableMapOf<Int, Int>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LoggerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_logger, parent, false)
        return LoggerViewHolder(view)
    }

    override fun onBindViewHolder(holder: LoggerViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item, currentCounts)
    }

    class LoggerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvLoggerItemName)
        private val etCount: EditText = itemView.findViewById(R.id.etLoggerCount)

        // We need a way to track the current TextWatcher to remove it
        // when the view is recycled, or we get duplicate events.
        private var textWatcher: TextWatcher? = null

        fun bind(item: InventoryItem, counts: MutableMap<Int, Int>) {
            tvName.text = item.name

            // 1. Remove the old listener before setting new text
            textWatcher?.let { etCount.removeTextChangedListener(it) }

            // 2. Set the current value from the map
            etCount.setText(counts[item.id]?.toString() ?: "")

            // 3. Create and attach a new listener
            textWatcher = object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    val input = s.toString().toIntOrNull() ?: 0
                    counts[item.id] = input
                }
            }
            etCount.addTextChangedListener(textWatcher)
        }
    }
}

class InventoryDiffCallback : androidx.recyclerview.widget.DiffUtil.ItemCallback<InventoryItem>() {
    override fun areItemsTheSame(oldItem: InventoryItem, newItem: InventoryItem): Boolean {
        // Compare unique IDs
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: InventoryItem, newItem: InventoryItem): Boolean {
        // Compare the full object content
        return oldItem == newItem
    }
}