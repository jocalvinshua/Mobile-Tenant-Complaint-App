
package com.example.tenantcomplaintapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ComplaintDao {

    // CREATE
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertComplaint(complaint: Complaint)

    // READ ALL
    @Query("SELECT * FROM complaints ORDER BY createdAt DESC")
    fun getAllComplaints(): Flow<List<Complaint>>

    // READ BY ID
    @Query("SELECT * FROM complaints WHERE id = :id")
    suspend fun getComplaintById(id: Int): Complaint?

    // UPDATE
    @Update
    suspend fun updateComplaint(complaint: Complaint)

    // DELETE
    @Delete
    suspend fun deleteComplaint(complaint: Complaint)
}
