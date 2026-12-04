
package com.example.tenantcomplaintapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object ComplaintStatus {
    const val PENDING = "Pending"
    const val ONGOING = "Ongoing"
    const val DONE = "Done"

    val all = listOf(PENDING, ONGOING, DONE)
}

@Entity(tableName = "complaints")
data class Complaint(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val reporterName: String,
    val title: String,
    val description: String,
    val roomNumber: String,

    val createdAt: Long = System.currentTimeMillis(),

    val status: String = ComplaintStatus.PENDING
)
