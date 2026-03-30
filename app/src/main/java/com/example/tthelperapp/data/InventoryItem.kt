package com.example.tthelperapp.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "items",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.SET_NULL // If a category is deleted, keep the item but null the ID
        ),
        ForeignKey(
            entity = Vendor::class,
            parentColumns = ["id"],
            childColumns = ["vendor_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class InventoryItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "category_id")
    val categoryId: Int?,

    @ColumnInfo(name = "vendor_id")
    val vendorId: Int?,

    val name: String,

    val description: String?,

    @ColumnInfo(name = "unit_size")
    val unitSize: String,

    @ColumnInfo(name = "order_number")
    val orderNumber: Int,

    val quantity: Float,

    @ColumnInfo(name = "ideal_stock_level")
    val idealStockLevel: Float,

    @ColumnInfo(name = "other_details")
    val otherDetails: String?
)