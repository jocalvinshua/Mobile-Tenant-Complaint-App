
package com.example.tenantcomplaintapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Complaint::class],
    version = 3,
    exportSchema = false
)
abstract class ComplaintDatabase : RoomDatabase() {

    abstract fun complaintDao(): ComplaintDao

    companion object {
        @Volatile
        private var Instance: ComplaintDatabase? = null

        fun getDatabase(context: Context): ComplaintDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    ComplaintDatabase::class.java,
                    "kostcare_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
