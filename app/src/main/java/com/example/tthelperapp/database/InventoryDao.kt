package com.example.tthelperapp.database

import androidx.room.*
import com.example.tthelperapp.data.* // Import your new data models
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {

    // --- Inventory Items ---

    @Query("SELECT * FROM items ORDER BY name ASC")
    fun getAllInventory(): Flow<List<InventoryItem>>

    @Query("SELECT * FROM items WHERE id = :id LIMIT 1")
    suspend fun getItemById(id: Int): InventoryItem?

    // Replaces findByItemNumber since your table now uses 'order_number'
    @Query("SELECT * FROM items WHERE order_number = :orderNum LIMIT 1")
    suspend fun findByOrderNumber(orderNum: Int): InventoryItem?

    // Replaces getHotFoodItems - now you can filter by ANY category ID
    @Query("SELECT * FROM items WHERE category_id = :categoryId")
    fun getItemsByCategory(categoryId: Int): Flow<List<InventoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: InventoryItem): Long

    @Update
    suspend fun update(item: InventoryItem): Int

    @Delete
    suspend fun delete(item: InventoryItem): Int


    // --- Inventory Logs (Replaces Audits) ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: InventoryLog): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllLogs(logs: List<InventoryLog>): List<Long>

    @Query("SELECT * FROM inventory_logs WHERE item_id = :itemId ORDER BY count_date DESC")
    fun getLogsForItem(itemId: Int): Flow<List<InventoryLog>>

    // Updated for your trend calculations
    @Query("SELECT * FROM inventory_logs WHERE item_id = :itemId ORDER BY count_date DESC LIMIT 2")
    suspend fun getLatestTwoLogs(itemId: Int): List<InventoryLog>


    // --- New Tables from Spreadsheet (Vendors & Categories) ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVendor(vendor: Vendor): Long

    @Query("SELECT * FROM vendors ORDER BY name ASC")
    fun getAllVendors(): Flow<List<Vendor>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category): Long

    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun getAllCategories(): Flow<List<Category>>


    // --- Orders & Item Usage ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsage(usage: ItemUsage): Long

    @Query("SELECT * FROM item_usage WHERE item_id = :itemId ORDER BY record_date DESC LIMIT 1")
    suspend fun getLatestUsage(itemId: Int): ItemUsage?
}