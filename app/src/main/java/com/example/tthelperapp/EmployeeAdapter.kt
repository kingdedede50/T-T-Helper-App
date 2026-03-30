package com.example.tthelperapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.tthelperapp.data.Employee

class EmployeeAdapter(
    private val employeeList: List<Employee>,
    private val onClick: (Employee) -> Unit // This is our click "callback"
) : RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder>() {

    // Describes an item view and metadata about its place within the RecyclerView
    class EmployeeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvEmployeeName)
    }

    // Create new views (invoked by the layout manager)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmployeeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_employee, parent, false)
        return EmployeeViewHolder(view)
    }

    // Replace the contents of a view (invoked by the layout manager)
    override fun onBindViewHolder(holder: EmployeeViewHolder, position: Int) {
        val employee = employeeList[position]
        holder.tvName.text = employee.name

        // Set the click listener for the whole row
        holder.itemView.setOnClickListener {
            onClick(employee)
        }
    }

    override fun getItemCount() = employeeList.size
}