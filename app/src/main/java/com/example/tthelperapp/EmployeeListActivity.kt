package com.example.tthelperapp

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room
import com.example.tthelperapp.data.Employee
import com.example.tthelperapp.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EmployeeListActivity : AppCompatActivity() {

    private var employeeList = mutableListOf<Employee>()
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: EmployeeAdapter

    // 1. Initialize the Database
    private val database by lazy { AppDatabase.getDatabase(this) }
    private val inventoryDao by lazy { database.inventoryDao() }
    private val employeeDao by lazy { database.employeeDao() }

    // Launchers now just trigger a refresh from the database
    private val addEmployeeLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            refreshEmployeeList() // Get fresh data from DB
        }
    }

    private val detailLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            refreshEmployeeList() // Get fresh data from DB
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_employee_list)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        recyclerView = findViewById(R.id.employeeRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Initialize adapter with empty list first
        adapter = EmployeeAdapter(employeeList) { clickedEmployee ->
            val intent = Intent(this, EmployeeDetailActivity::class.java)
            intent.putExtra("EXTRA_EMPLOYEE", clickedEmployee)
            detailLauncher.launch(intent)
        }
        recyclerView.adapter = adapter

        // 2. Load the data for the first time
        refreshEmployeeList()
    }

    // 3. The logic to pull from Room
    private fun refreshEmployeeList() {
        lifecycleScope.launch(Dispatchers.IO) {
            // Fetch from DB
            val employeesFromDb = employeeDao.getAllEmployees()

            // Switch to Main thread to update the UI
            withContext(Dispatchers.Main) {
                employeeList.clear()
                employeeList.addAll(employeesFromDb)
                adapter.notifyDataSetChanged()
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.employee_list_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            R.id.action_add -> {
                val intent = Intent(this, AddEmployeeActivity::class.java)
                addEmployeeLauncher.launch(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}