package com.example.tthelperapp

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class AddInventoryActivity : AppCompatActivity() {

    private val database by lazy { AppDatabase.getDatabase(this) }

    // Track the ID if we are editing an existing item (0 means new item)
    private var currentItemId: Int = 0

    // Category state
    private val categories = arrayOf("Hot Food", "BBQ", "Sushi", "Dim Sum", "BBT")
    private val selectedCategories = BooleanArray(categories.size)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_inventory)

        val toolbar: androidx.appcompat.widget.Toolbar = findViewById(R.id.addInventoryToolbar)
        setSupportActionBar(toolbar)

        // Setup Toolbar if you have one in your XML, or use supportActionBar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        currentItemId = intent.getIntExtra("ITEM_ID", 0)

        setupCategorySelector()

        // If editing, load the data and update title
        if (currentItemId != 0) {
            supportActionBar?.title = "Edit Item"
            loadItemData()
        } else {
            supportActionBar?.title = "Add New Item"
        }

        findViewById<Button>(R.id.btnAutoCalculate).setOnClickListener {
            if (currentItemId != 0) {
                calculateUsageFromHistory(currentItemId)
            } else {
                Toast.makeText(this, "No history for new items!", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnSaveItem).setOnClickListener {
            saveItem()
        }
    }

    // --- MENU LOGIC ---

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // Only show Edit/Delete options if we are editing an existing item
        if (currentItemId != 0) {
            menuInflater.inflate(R.menu.employee_detail_menu, menu)
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_delete -> {
                confirmDelete()
                true
            }
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle("Delete Item")
            .setMessage("Are you sure you want to delete this item? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                deleteItem()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteItem() {
        lifecycleScope.launch {
            // You'll need to pass the actual object or a dummy with the ID to the DAO delete
            val itemToDelete = database.inventoryDao().getItemById(currentItemId)
            itemToDelete?.let {
                database.inventoryDao().delete(it) // Assuming you have a @Delete in DAO
                Toast.makeText(this@AddInventoryActivity, "Item deleted", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    // --- DATA LOADING ---

    private fun loadItemData() {
        lifecycleScope.launch {
            val item = database.inventoryDao().getItemById(currentItemId)
            item?.let {
                findViewById<EditText>(R.id.etItemName).setText(it.name)
                findViewById<EditText>(R.id.etItemNumber).setText(it.itemNumber)
                findViewById<EditText>(R.id.etUnitSize).setText(it.unitSize)
                findViewById<EditText>(R.id.etQuantity).setText(it.quantity.toString())

                // Restore categories
                selectedCategories[0] = it.isHotFood
                selectedCategories[1] = it.isBBQ
                selectedCategories[2] = it.isSushi
                selectedCategories[3] = it.isDimSum
                selectedCategories[4] = it.isBBT

                val picked = categories.filterIndexed { i, _ -> selectedCategories[i] }
                findViewById<AutoCompleteTextView>(R.id.atvCategories).setText(
                    if (picked.isEmpty()) "Select Categories..." else picked.joinToString(", ")
                )

                // Restore Usage Rates
                findViewById<TextInputEditText>(R.id.etMon).setText(it.usageMon.toString())
                findViewById<TextInputEditText>(R.id.etTue).setText(it.usageTue.toString())
                findViewById<TextInputEditText>(R.id.etWed).setText(it.usageWed.toString())
                findViewById<TextInputEditText>(R.id.etThu).setText(it.usageThu.toString())
                findViewById<TextInputEditText>(R.id.etFri).setText(it.usageFri.toString())
                findViewById<TextInputEditText>(R.id.etSat).setText(it.usageSat.toString())
                findViewById<TextInputEditText>(R.id.etSun).setText(it.usageSun.toString())
            }
        }
    }

    // --- CALCULATION & SAVE ---

    private fun calculateUsageFromHistory(itemId: Int) {
        lifecycleScope.launch {
            val latestAudits = database.inventoryDao().getLatestTwoAudits(itemId)
            if (latestAudits.size >= 2) {
                val newCount = latestAudits[0].count
                val oldCount = latestAudits[1].count
                val totalUsed = (oldCount - newCount).toDouble()
                val dailyUsage = if (totalUsed > 0) totalUsed / 7.0 else 0.0
                fillUsageGrid(dailyUsage)
                Toast.makeText(this@AddInventoryActivity, "Usage updated!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this@AddInventoryActivity, "Need more audit history", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun fillUsageGrid(value: Double) {
        val days = arrayOf(R.id.etMon, R.id.etTue, R.id.etWed, R.id.etThu, R.id.etFri, R.id.etSat, R.id.etSun)
        days.forEach { id ->
            findViewById<TextInputEditText>(id).setText(String.format("%.2f", value))
        }
    }

    private fun saveItem() {
        val name = findViewById<EditText>(R.id.etItemName).text.toString()
        val itemNum = findViewById<EditText>(R.id.etItemNumber).text.toString()

        if (name.isBlank() || itemNum.isBlank()) {
            Toast.makeText(this, "Please enter Name and Item Number", Toast.LENGTH_SHORT).show()
            return
        }

        val newItem = InventoryItem(
            id = currentItemId,
            name = name,
            itemNumber = itemNum,
            unitSize = findViewById<EditText>(R.id.etUnitSize).text.toString(),
            quantity = findViewById<EditText>(R.id.etQuantity).text.toString().toIntOrNull() ?: 0,
            isHotFood = selectedCategories[0],
            isBBQ = selectedCategories[1],
            isSushi = selectedCategories[2],
            isDimSum = selectedCategories[3],
            isBBT = selectedCategories[4],
            usageMon = getDoubleValue(R.id.etMon),
            usageTue = getDoubleValue(R.id.etTue),
            usageWed = getDoubleValue(R.id.etWed),
            usageThu = getDoubleValue(R.id.etThu),
            usageFri = getDoubleValue(R.id.etFri),
            usageSat = getDoubleValue(R.id.etSat),
            usageSun = getDoubleValue(R.id.etSun)
        )

        lifecycleScope.launch {
            database.inventoryDao().insert(newItem)
            database.inventoryDao().insertAudit(
                InventoryAudit(itemId = newItem.id, count = newItem.quantity, date = System.currentTimeMillis())
            )
            finish()
        }
    }

    private fun setupCategorySelector() {
        val atvCategories = findViewById<AutoCompleteTextView>(R.id.atvCategories)
        atvCategories.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Select Categories")
                .setMultiChoiceItems(categories, selectedCategories) { _, index, isChecked ->
                    selectedCategories[index] = isChecked
                }
                .setPositiveButton("OK") { _, _ ->
                    val picked = categories.filterIndexed { i, _ -> selectedCategories[i] }
                    atvCategories.setText(if (picked.isEmpty()) "Select Categories..." else picked.joinToString(", "))
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun getDoubleValue(viewId: Int): Double {
        return findViewById<TextInputEditText>(viewId).text.toString().toDoubleOrNull() ?: 0.0
    }
}