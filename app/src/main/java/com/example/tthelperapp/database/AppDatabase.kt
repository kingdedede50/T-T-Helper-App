package com.example.tthelperapp.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
// Import all your new entities from the data package
import com.example.tthelperapp.data.* @Database(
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
    version = 4, // Bumped to 4 to ensure a fresh start with the new tables
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // You'll need to define DAOs for these new tables in your DAO file
    abstract fun employeeDao(): EmployeeDao
    abstract fun inventoryDao(): InventoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tt_helper_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}