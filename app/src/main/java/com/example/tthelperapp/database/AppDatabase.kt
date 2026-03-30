package com.example.tthelperapp.database

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.tthelperapp.data.*

@Database(
    entities = [
        Employee::class,
        InventoryItem::class,
        Vendor::class,
        Category::class,
        ItemUsage::class,
        Order::class,
        OrderDetail::class,
        InventoryLog::class
    ],
    version = 7, // Version 7 to ensure a fresh wipe of the previous broken schema
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun employeeDao(): EmployeeDao
    abstract fun inventoryDao(): InventoryDao

    companion object {
        private const val TAG = "DB_CHECK"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tt_helper_database"
                )
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                Log.d(TAG, "Database onCreate triggered! Starting seed...")

                db.beginTransaction()
                try {
                    // 1. Seed Categories
                    db.execSQL("INSERT INTO categories (name) VALUES ('Hot Food'), ('BBQ'), ('Sushi'), ('Dim Sum'), ('BBT'), ('Produce')")

                    // 2. Seed Vendors (Matching your Vendor.kt columns exactly)
                    db.execSQL(
                        "INSERT INTO vendors (name, vendor_number, contact_info, other_details) VALUES " +
                                "('Sysco', 'V-101', '555-0123 | orders@sysco.com', 'Main Food Vendor'), " +
                                "('Local Produce', 'V-202', '555-9876 | fresh@local.com', 'Fresh Veggies'), " +
                                "('Internal Kitchen', 'V-000', 'Ext 404', 'Daily hot food items')"
                    )

                    // 3. Seed Employee (Matching your Employee.kt columns: name, phoneNumber)
                    db.execSQL("INSERT INTO employee_table (name, phoneNumber) VALUES ('Default Admin', '000-000-0000')")

                    db.setTransactionSuccessful()
                    Log.d(TAG, "Database successfully seeded!")
                } catch (e: Exception) {
                    Log.e(TAG, "Error seeding database: ${e.message}")
                } finally {
                    db.endTransaction()
                }
            }
        }
    }
}