package com.example.tthelperapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventory_audits")
data class InventoryAudit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemId: Int, // Connects to your InventoryItem
    val date: Long,  // The day the count was taken
    val count: Int   // The number recorded
)