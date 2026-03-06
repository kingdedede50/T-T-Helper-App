package com.example.tthelperapp

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class InventoryListActivity : AppCompatActivity() {

    // 1. Initialize Database and Adapter lazily for performance
    // This ensures we only use one instance of the database (Singleton)
    private val database by lazy { AppDatabase.getDatabase(this) }
    private val inventoryDao by lazy { database.inventoryDao() }
    private val inventoryAdapter = InventoryAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventory_list)

        // 2. Set up the Toolbar
        val toolbar: Toolbar = findViewById(R.id.inventoryToolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Manage Inventory"

        // 3. Set up the RecyclerView (The List)
        val recyclerView: RecyclerView = findViewById(R.id.inventoryRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = inventoryAdapter

        // 4. Set up the Floating Action Button (FAB)
        // Inside InventoryListActivity.kt onCreate
        val fabAddItem: FloatingActionButton = findViewById(R.id.fabAddItem)
        fabAddItem.setOnClickListener {
            val intent = Intent(this, AddInventoryActivity::class.java)
            startActivity(intent)
        }

        // 5. Observe the Database in Real-Time
        // lifecycleScope automatically stops listening when the Activity is destroyed
        lifecycleScope.launch {
            inventoryDao.getAllInventory().collect { items ->
                // ListAdapter handles the calculations for changes automatically
                inventoryAdapter.submitList(items)
            }
        }
    }

    // Standard Menu Inflation
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.inventory_list_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_filter -> {
                Toast.makeText(this, "Filtering coming soon!", Toast.LENGTH_SHORT).show()
                true
            }
            android.R.id.home -> {
                finish() // Returns to MainActivity
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}