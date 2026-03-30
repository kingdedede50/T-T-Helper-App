package com.example.tthelperapp

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.Menu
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

class EmployeeDetailActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etPhone: EditText
    private lateinit var etId: EditText
    private var isEditing = false
    private var employee: Employee? = null

    // 1. Initialize Database
    private val database by lazy { AppDatabase.getDatabase(this) }
    private val inventoryDao by lazy { database.inventoryDao() }
    private val employeeDao by lazy { database.employeeDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_employee_detail)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Employee Details"

        etId = findViewById(R.id.etDetailId)
        etName = findViewById(R.id.etDetailName)
        etPhone = findViewById(R.id.etDetailPhone)
        val btnCopy = findViewById<Button>(R.id.btnCopy)

        // ID should never be editable because it's the Primary Key
        etId.isEnabled = false

        employee = intent.getSerializableExtra("EXTRA_EMPLOYEE") as? Employee

        employee?.let {
            etId.setText(it.id.toString()) // Convert Int to String for EditText
            etName.setText(it.name)
            etPhone.setText(it.phoneNumber)
        }

        btnCopy.setOnClickListener {
            val textToCopy = "ID: ${etId.text}\nName: ${etName.text}\nPhone: ${etPhone.text}"
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Employee Info", textToCopy)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Copied to Clipboard!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.employee_detail_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            R.id.action_edit -> {
                toggleEditMode(item)
                true
            }
            R.id.action_delete -> {
                deleteEmployee()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun toggleEditMode(menuItem: MenuItem) {
        isEditing = !isEditing
        etName.isEnabled = isEditing
        etPhone.isEnabled = isEditing

        if (isEditing) {
            menuItem.title = "Save"
            menuItem.setIcon(android.R.drawable.ic_menu_save)
            etName.requestFocus()
        } else {
            menuItem.title = "Edit"
            menuItem.setIcon(android.R.drawable.ic_menu_edit)
            saveChangesToDb()
        }
    }

    private fun saveChangesToDb() {
        val updatedName = etName.text.toString()
        val updatedPhone = etPhone.text.toString()

        employee?.let { currentEmp ->
            val updatedEmployee = currentEmp.copy(name = updatedName, phoneNumber = updatedPhone)

            lifecycleScope.launch(Dispatchers.IO) {
                // insertEmployee uses OnConflictStrategy.REPLACE, so this updates it!
                employeeDao.insertEmployee(updatedEmployee)

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@EmployeeDetailActivity, "Changes Saved!", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    // We don't necessarily need to finish() if you want them to stay on the screen
                }
            }
        }
    }

    private fun deleteEmployee() {
        employee?.let { currentEmp ->
            lifecycleScope.launch(Dispatchers.IO) {
                employeeDao.deleteEmployee(currentEmp)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@EmployeeDetailActivity, "Employee Deleted", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                }
            }
        }
    }
}