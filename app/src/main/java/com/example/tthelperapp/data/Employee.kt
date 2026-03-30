package com.example.tthelperapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "employee_table")
data class Employee(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // Default to 0 so Room handles auto-increment
    val name: String,
    val phoneNumber: String
) : Serializable