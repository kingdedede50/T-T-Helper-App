package com.example.tthelperapp

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tthelperapp.data.InventoryLog
import com.example.tthelperapp.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class InventoryLoggerActivity : AppCompatActivity() {

    private val database by lazy { AppDatabase.getDatabase(this) }

    // Ensure your LoggerAdapter is updated to accept List<InventoryItem>
    private val adapter = LoggerAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventory_logger)

        val toolbar: androidx.appcompat.widget.Toolbar = findViewById(R.id.loggerToolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Daily Count"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val recycler = findViewById<RecyclerView>(R.id.rvLogger)
        recycler.adapter = adapter
        recycler.layoutManager = LinearLayoutManager(this)

        // Observe flow from the new 'items' table
        lifecycleScope.launch {
            database.inventoryDao().getAllInventory().collect { items ->
                adapter.submitList(items)
            }
        }

        findViewById<Button>(R.id.btnSubmitLogs).setOnClickListener {
            submitBatch()
        }
    }

    private fun submitBatch() {
        val timestamp = System.currentTimeMillis()

        // currentCounts should be Map<Int, Float> in your updated LoggerAdapter
        val counts = adapter.currentCounts

        if (counts.isEmpty()) {
            Toast.makeText(this, "No counts entered!", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val logs = counts.map { (id, count) ->
                    InventoryLog(
                        itemId = id,
                        quantityRecorded = count,
                        countDate = timestamp
                    )
                }

                // Since insertLogsAndUpdateStock is now a non-suspend/synchronous method
                // to avoid the KSP 'jvm signature V' error, we must call it on a background thread.
                database.inventoryDao().insertLogsAndUpdateStock(logs)

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@InventoryLoggerActivity, "Inventory Updated!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@InventoryLoggerActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}