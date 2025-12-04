package com.example.pawbuddyapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface WalkDao {

    @Insert
    suspend fun insertWalk(walk: WalkEntity)

    @Query("SELECT * FROM walks ORDER BY id DESC")
    suspend fun getAllWalks(): List<WalkEntity>
}
