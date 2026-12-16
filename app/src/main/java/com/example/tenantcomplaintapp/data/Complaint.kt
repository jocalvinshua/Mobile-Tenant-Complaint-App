package com.example.tenantcomplaintapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.tenantcomplaintapp.ui.state.ComplaintOptions
import com.example.tenantcomplaintapp.ui.state.ComplaintStatus

@Entity(tableName = "complaints")
data class Complaint(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val kostName: String = ComplaintOptions.kostList.first(),
    val title: String = "",
    val category: String = ComplaintOptions.categories.first(),
    val description: String = "",
    val location: String = "",
    val tenantName: String = "",
    val floor: String = "Lantai 1",
    val roomNumber: String = "",
    val date: Long = System.currentTimeMillis(),
    val priority: String = ComplaintOptions.priorities[1],
    val status: String = ComplaintStatus.PENDING,
    val technicianName: String = "",
    val estimatedArrivalMinutes: Int = 15,
    val isTechnicianDispatched: Boolean = false
)
