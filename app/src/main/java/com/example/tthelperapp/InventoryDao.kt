package com.example.tthelperapp

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory_table ORDER BY name ASC")
    fun getAllInventory(): Flow<List<InventoryItem>>

    @Query("SELECT * FROM inventory_table WHERE itemNumber = :itemNum LIMIT 1")
    suspend fun findByItemNumber(itemNum: String): InventoryItem?

    // Example of filtering by the "Cold Storage" category
    @Query("SELECT * FROM inventory_table WHERE isHotFood = 1")
    fun getHotFoodItems(): Flow<List<InventoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: InventoryItem): Long // Returns the new row ID

    @Update
    suspend fun update(item: InventoryItem): Int

    // 1. Needed to load data into the Edit screen
    @Query("SELECT * FROM inventory_table WHERE id = :id LIMIT 1")
    suspend fun getItemById(id: Int): InventoryItem?

    // 2. Needed to delete the item from the main list
    @Delete
    suspend fun delete(item: InventoryItem): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAudits(audits: List<InventoryAudit>): List<Long>

    @Insert
    suspend fun insertAudit(audit: InventoryAudit): Long // Room prefers returning the row ID

    @Query("SELECT * FROM inventory_audits WHERE itemId = :itemId ORDER BY date DESC")
    fun getAuditsForItem(itemId: Int): Flow<List<InventoryAudit>>

    // Get the 2 most recent audits to calculate usage
    @Query("SELECT * FROM inventory_audits WHERE itemId = :itemId ORDER BY date DESC LIMIT 2")
    suspend fun getLatestTwoAudits(itemId: Int): List<InventoryAudit>

    @Delete
    suspend fun deleteAudit(audit: InventoryAudit): Int // Returns the number of rows deleted
}