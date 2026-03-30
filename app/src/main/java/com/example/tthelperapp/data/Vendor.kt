package com.example.tthelperapp.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vendors")
data class Vendor(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "vendor_number") // Your new field for ordering
    val vendorNumber: String? = null,

    @ColumnInfo(name = "contact_info")
    val contactInfo: String? = null,

    @ColumnInfo(name = "other_details")
    val otherDetails: String? = null
)