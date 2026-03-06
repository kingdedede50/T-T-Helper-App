package com.example.tthelperapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventory_table")
data class InventoryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemNumber: String,      // Manual input for your work system
    val name: String,
    val unitSize: String,        // e.g., "50 lbs" or "12 units/box"
    val quantity: Int,

    // Categories (Multiple can be true)
    val isHotFood: Boolean = false,
    val isBBQ: Boolean = false,
    val isSushi: Boolean = false,
    val isDimSum: Boolean = false,
    val isBBT: Boolean = false,

    // Usage rates for each day (Manually inputted)
    val usageMon: Double = 0.0,
    val usageTue: Double = 0.0,
    val usageWed: Double = 0.0,
    val usageThu: Double = 0.0,
    val usageFri: Double = 0.0,
    val usageSat: Double = 0.0,
    val usageSun: Double = 0.0
)