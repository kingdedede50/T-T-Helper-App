package com.example.tthelperapp.database

import androidx.room.*
import com.example.tthelperapp.data.*
import kotlinx.coroutines.flow.Flow

@Dao
abstract class InventoryDao {

    // --- Inventory Items ---

    @Query("SELECT * FROM items ORDER BY name ASC")
    abstract fun getAllInventory(): Flow<List<InventoryItem>>

    @Query("SELECT * FROM items WHERE id = :id LIMIT 1")
    abstract suspend fun getItemById(id: Int): InventoryItem?

    @Query("SELECT * FROM items WHERE order_number = :orderNum LIMIT 1")
    abstract suspend fun findByOrderNumber(orderNum: Int): InventoryItem?

    @Query("SELECT * FROM items WHERE category_id = :categoryId")
    abstract fun getItemsByCategory(categoryId: Int): Flow<List<InventoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insert(item: InventoryItem): Long

    @Update
    abstract suspend fun update(item: InventoryItem): Int

    @Delete
    abstract suspend fun delete(item: InventoryItem): Int


    // --- Inventory Logs ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertLog(log: InventoryLog): Long

    @Query("SELECT * FROM inventory_logs WHERE item_id = :itemId ORDER BY count_date DESC")
    abstract fun getLogsForItem(itemId: Int): Flow<List<InventoryLog>>

    @Query("SELECT * FROM inventory_logs WHERE item_id = :itemId ORDER BY count_date DESC LIMIT 2")
    abstract suspend fun getLatestTwoLogs(itemId: Int): List<InventoryLog>


    // --- Vendors & Categories ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertVendor(vendor: Vendor): Long

    @Query("SELECT * FROM vendors ORDER BY name ASC")
    abstract fun getAllVendors(): Flow<List<Vendor>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertCategory(category: Category): Long

    @Query("SELECT * FROM categories ORDER BY name ASC")
    abstract fun getAllCategories(): Flow<List<Category>>


    // --- Orders & Item Usage ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertUsage(usage: ItemUsage): Long

    @Query("SELECT * FROM item_usage WHERE item_id = :itemId ORDER BY record_date DESC LIMIT 1")
    abstract suspend fun getLatestUsage(itemId: Int): ItemUsage?


    // --- Batch Operations & Transactions ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAllLogs(logs: List<InventoryLog>): List<Long>

    @Query("UPDATE items SET quantity = :newQuantity WHERE id = :itemId")
    abstract suspend fun updateItemQuantity(itemId: Int, newQuantity: Float): Int

    // Synchronous versions for the Transaction to call
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract fun insertAllLogsSync(logs: List<InventoryLog>): List<Long>

    @Query("UPDATE items SET quantity = :newQuantity WHERE id = :itemId")
    protected abstract fun updateItemQuantitySync(itemId: Int, newQuantity: Float): Int

    /**
     * TRANSACTION:
     * We remove 'suspend' from the transaction method and call the sync helpers.
     * This bypasses the KSP/Room bug where suspend functions returning Unit 
     * (or those in transactions) can cause "unexpected jvm signature V".
     */
    @Transaction
    open fun insertLogsAndUpdateStock(logs: List<InventoryLog>) {
        insertAllLogsSync(logs)
        logs.forEach { log ->
            updateItemQuantitySync(log.itemId, log.quantityRecorded)
        }
    }
}