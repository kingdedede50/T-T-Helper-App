package com.example.tthelperapp.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Store the date as a Long (timestamp) for Room compatibility
    val date: Long,

    @ColumnInfo(name = "other_details")
    val otherDetails: String?
)