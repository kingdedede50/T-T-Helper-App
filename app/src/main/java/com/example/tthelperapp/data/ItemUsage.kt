package com.example.tthelperapp.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "item_usage",
    foreignKeys = [
        ForeignKey(
            entity = InventoryItem::class,
            parentColumns = ["id"],
            childColumns = ["item_id"],
            onDelete = ForeignKey.CASCADE // If an item is deleted, remove its usage history
        )
    ]
)
data class ItemUsage(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "item_id")
    val itemId: Int,

    @ColumnInfo(name = "record_date")
    val recordDate: Long, // Stores the date as a timestamp

    val monday: Float,
    val tuesday: Float,
    val wednesday: Float,
    val thursday: Float,
    val friday: Float,
    val saturday: Float,
    val sunday: Float
)