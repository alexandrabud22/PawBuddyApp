package com.example.pawbuddyapp.data

import androidx.room.*

@Dao
interface VaccineDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addVaccine(vaccine: VaccineEntity)

    @Query("SELECT * FROM vaccinations ORDER BY id DESC")
    suspend fun getAllVaccines(): List<VaccineEntity>

    @Query("SELECT * FROM vaccinations WHERE id = :id LIMIT 1")
    suspend fun getVaccine(id: Int): VaccineEntity?

    @Update
    suspend fun updateVaccine(vaccine: VaccineEntity)
}
