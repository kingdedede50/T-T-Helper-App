package com.example.tthelperapp

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.tthelperapp.data.Employee
import com.example.tthelperapp.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddEmployeeActivity : AppCompatActivity() {

    // Initialize the database
    private val database by lazy { AppDatabase.getDatabase(this) }
    private val inventoryDao by lazy { database.inventoryDao() }
    private val employeeDao by lazy { database.employeeDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_employee)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        val etId = findViewById<EditText>(R.id.etEmployeeId)
        val etName = findViewById<EditText>(R.id.etEmployeeName)
        val etPhone = findViewById<EditText>(R.id.etEmployeePhone)
        val btnSave = findViewById<Button>(R.id.btnSaveEmployee)

        btnSave.setOnClickListener {
            val idText = etId.text.toString()
            val name = etName.text.toString()
            val phone = etPhone.text.toString()

            if (idText.isNotEmpty() && name.isNotEmpty() && phone.isNotEmpty()) {
                // Convert idText to Int because your Employee class now expects an Int
                val idInt = idText.toIntOrNull() ?: 0
                val newEmployee = Employee(idInt, name, phone)

                // SAVE TO DATABASE IN BACKGROUND
                lifecycleScope.launch(Dispatchers.IO) {
                    employeeDao.insertEmployee(newEmployee)

                    // Switch to Main thread to finish the activity
                    withContext(Dispatchers.Main) {
                        val resultIntent = Intent()
                        resultIntent.putExtra("NEW_EMPLOYEE", newEmployee)
                        setResult(RESULT_OK, resultIntent)
                        finish()
                    }
                }
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}