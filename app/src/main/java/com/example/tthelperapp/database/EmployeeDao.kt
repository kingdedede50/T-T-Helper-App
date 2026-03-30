package com.example.tthelperapp.database

import androidx.room.*
import com.example.tthelperapp.data.Employee

@Dao
interface EmployeeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: Employee): Long // Returns the row ID instead of Void

    @Query("SELECT * FROM employee_table ORDER BY id ASC")
    suspend fun getAllEmployees(): List<Employee>

    @Delete
    suspend fun deleteEmployee(employee: Employee): Int // Returns number of rows deleted instead of Void
}