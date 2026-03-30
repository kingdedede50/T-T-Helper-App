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
import com.example.tthelperapp.database.AppDatabase
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class InventoryListActivity : AppCompatActivity() {

    private val database by lazy { AppDatabase.getDatabase(this) }
    private val inventoryDao by lazy { database.inventoryDao() }

    // Initialize the adapter with the click listener logic here
    private val inventoryAdapter = InventoryAdapter { clickedItem ->
        val intent = Intent(this, AddInventoryActivity::class.java)
        // Pass the ID so the AddInventoryActivity knows to load existing data
        intent.putExtra("ITEM_ID", clickedItem.id)
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventory_list)

        setupToolbar()
        setupRecyclerView()
        setupFab()

        // Observe the database flow
        lifecycleScope.launch {
            inventoryDao.getAllInventory().collect { items ->
                inventoryAdapter.submitList(items)
            }
        }
    }

    private fun setupToolbar() {
        val toolbar: Toolbar = findViewById(R.id.inventoryToolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Manage Inventory"
    }

    private fun setupRecyclerView() {
        val recyclerView: RecyclerView = findViewById(R.id.inventoryRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = inventoryAdapter
    }

    private fun setupFab() {
        val fabAddItem: FloatingActionButton = findViewById(R.id.fabAddItem)
        fabAddItem.setOnClickListener {
            // No ID passed means "New Item" mode
            val intent = Intent(this, AddInventoryActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.inventory_list_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_filter -> {
                Toast.makeText(this, "Filter feature coming soon!", Toast.LENGTH_SHORT).show()
                true
            }
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}