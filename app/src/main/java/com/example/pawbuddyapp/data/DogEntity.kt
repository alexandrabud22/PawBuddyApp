package com.example.pawbuddyapp.data
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dog_profile")
data class DogEntity(
    @PrimaryKey(autoGenerate = false)
    val id: Int = 1,
    val name: String,
    val breed: String,
    val gender: String,
    val color: String,
    val birthdate: String,
    val weightKg: Double?,   // ← FIXED
    val microchipId: String,
    val imageUri: String? = null
)
