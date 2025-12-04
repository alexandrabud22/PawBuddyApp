package com.example.pawbuddyapp.data

class DogRepository(private val dao: DogDao) {

    // Insert / first-time save
    suspend fun saveDog(dog: DogEntity) = dao.saveDog(dog)

    // Load dog profile
    suspend fun getDog(): DogEntity? = dao.getDog()

    // Update dog profile
    suspend fun updateDog(dog: DogEntity) = dao.updateDog(dog)
}
