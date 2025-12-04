package com.example.pawbuddyapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vaccinations")
data class VaccineEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val vaccineName: String,
    val dueDate: String,       // "dd/MM/yyyy"
    val notes: String?,
    val notified: Boolean = false   // prevents duplicate notifications
)
