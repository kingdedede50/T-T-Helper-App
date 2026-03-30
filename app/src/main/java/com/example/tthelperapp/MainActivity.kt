package com.example.tthelperapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tthelperapp.database.AppDatabase
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Button>(R.id.btnEmployeeList).setOnClickListener {
            val intent = Intent(this, EmployeeListActivity::class.java)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnInventoryList).setOnClickListener {
            val intent = Intent(this, InventoryListActivity::class.java )
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnInventoryLogging).setOnClickListener {
            val intent = Intent(this, InventoryLoggerActivity::class.java )
            startActivity(intent)
        }

        lifecycleScope.launch {
            try {
                val db = AppDatabase.getDatabase(applicationContext)

                // This 'query' is the "Key in the Ignition"
                // It forces Room to open the file and run the Callback
                db.openHelper.writableDatabase

                Log.d("DB_CHECK", "Database 'Poke' successful.")
            } catch (e: Exception) {
                Log.e("DB_CHECK", "Database failed to initialize: ${e.message}")
            }
        }
    }
}