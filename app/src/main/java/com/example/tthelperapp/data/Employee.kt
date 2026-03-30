package com.example.tthelperapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "employee_table")
data class Employee(
    @PrimaryKey
    val id: Int,
    val name: String,
    val phoneNumber: String
) : Serializable