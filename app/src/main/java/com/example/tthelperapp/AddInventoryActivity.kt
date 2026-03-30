package com.example.tthelperapp

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.tthelperapp.data.*
import com.example.tthelperapp.database.AppDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AddInventoryActivity : AppCompatActivity() {

    private val database by lazy { AppDatabase.getDatabase(this) }
    private var currentItemId: Int = 0

    // Relational IDs
    private var selectedCategoryId: Int? = null
    private var selectedVendorId: Int? = null

    // Lists for Spinners
    private var categoryList = listOf<Category>()
    private var vendorList = listOf<Vendor>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_inventory)

        setSupportActionBar(findViewById(R.id.addInventoryToolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        currentItemId = intent.getIntExtra("ITEM_ID", 0)

        // 1. Load Spinners first, then load item data if editing
        setupDropdowns()

        findViewById<Button>(R.id.btnSaveItem).setOnClickListener { saveItem() }
    }

    private fun setupDropdowns() {
        lifecycleScope.launch {
            // Fetch categories and vendors from DB
            categoryList = database.inventoryDao().getAllCategories().first()
            vendorList = database.inventoryDao().getAllVendors().first()

            // Setup Category Spinner
            val catSpinner = findViewById<Spinner>(R.id.spinnerCategory)
            catSpinner.adapter = ArrayAdapter(this@AddInventoryActivity,
                android.R.layout.simple_spinner_dropdown_item, categoryList.map { it.name })

            catSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p0: AdapterView<*>?, p1: android.view.View?, pos: Int, p3: Long) {
                    selectedCategoryId = categoryList[pos].id
                }
                override fun onNothingSelected(p0: AdapterView<*>?) {}
            }

            // Setup Vendor Spinner
            val venSpinner = findViewById<Spinner>(R.id.spinnerVendor)
            venSpinner.adapter = ArrayAdapter(this@AddInventoryActivity,
                android.R.layout.simple_spinner_dropdown_item, vendorList.map { it.name })

            venSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p0: AdapterView<*>?, p1: android.view.View?, pos: Int, p3: Long) {
                    selectedVendorId = vendorList[pos].id
                }
                override fun onNothingSelected(p0: AdapterView<*>?) {}
            }

            // Now that dropdowns are ready, load the item data if editing
            if (currentItemId != 0) {
                loadItemData()
            }
        }
    }

    private fun loadItemData() {
        lifecycleScope.launch {
            val item = database.inventoryDao().getItemById(currentItemId)
            item?.let {
                findViewById<EditText>(R.id.etItemName).setText(it.name)
                findViewById<EditText>(R.id.etDescription).setText(it.description)
                findViewById<EditText>(R.id.etOrderNumber).setText(it.orderNumber.toString())
                findViewById<EditText>(R.id.etUnitSize).setText(it.unitSize)
                findViewById<EditText>(R.id.etQuantity).setText(it.quantity.toString())
                findViewById<EditText>(R.id.etIdealStock).setText(it.idealStockLevel.toString())

                // Set Spinner selections based on IDs
                val catIndex = categoryList.indexOfFirst { cat -> cat.id == it.categoryId }
                if (catIndex != -1) findViewById<Spinner>(R.id.spinnerCategory).setSelection(catIndex)

                val venIndex = vendorList.indexOfFirst { ven -> ven.id == it.vendorId }
                if (venIndex != -1) findViewById<Spinner>(R.id.spinnerVendor).setSelection(venIndex)
            }
        }
    }

    private fun saveItem() {
        val name = findViewById<EditText>(R.id.etItemName).text.toString()
        val orderNum = findViewById<EditText>(R.id.etOrderNumber).text.toString().toIntOrNull() ?: 0

        if (name.isBlank() || selectedCategoryId == null || selectedVendorId == null) {
            Toast.makeText(this, "Please fill in Name, Category, and Vendor", Toast.LENGTH_SHORT).show()
            return
        }

        val item = InventoryItem(
            id = currentItemId,
            categoryId = selectedCategoryId,
            vendorId = selectedVendorId,
            name = name,
            description = findViewById<EditText>(R.id.etDescription).text.toString(),
            unitSize = findViewById<EditText>(R.id.etUnitSize).text.toString(),
            orderNumber = orderNum,
            quantity = findViewById<EditText>(R.id.etQuantity).text.toString().toFloatOrNull() ?: 0f,
            idealStockLevel = findViewById<EditText>(R.id.etIdealStock).text.toString().toFloatOrNull() ?: 0f,
            otherDetails = ""
        )

        lifecycleScope.launch {
            val id = database.inventoryDao().insert(item)

            // Log the initial count to InventoryLog
            database.inventoryDao().insertLog(
                InventoryLog(
                    itemId = if (currentItemId == 0) id.toInt() else currentItemId,
                    countDate = System.currentTimeMillis(),
                    quantityRecorded = item.quantity
                )
            )
            finish()
        }
    }
}