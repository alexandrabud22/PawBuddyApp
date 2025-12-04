package com.example.pawbuddyapp.data

import androidx.room.*

@Dao
interface DogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDog(dog: DogEntity)

    @Query("SELECT * FROM dog_profile WHERE id = 1 LIMIT 1")
    suspend fun getDog(): DogEntity?

    @Update
    suspend fun updateDog(dog: DogEntity)

}
