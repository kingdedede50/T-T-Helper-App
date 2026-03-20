package com.example.tthelperapp

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class InventoryLoggerActivity : AppCompatActivity() {

    private val database by lazy { AppDatabase.getDatabase(this) }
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

        // Observe data to populate the list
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
        val counts = adapter.currentCounts // Get the map from the adapter

        if (counts.isEmpty()) {
            Toast.makeText(this, "No counts to log!", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            // Create list of Audit objects
            val audits = counts.map { (id, count) ->
                InventoryAudit(itemId = id, count = count, date = timestamp)
            }

            // Perform Batch Transaction
            database.inventoryDao().insertAllAudits(audits)

            Toast.makeText(this@InventoryLoggerActivity, "Logged ${audits.size} items", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}