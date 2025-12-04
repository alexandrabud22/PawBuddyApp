package com.example.pawbuddyapp.data

class WalkRepository(private val dao: WalkDao) {

    suspend fun addWalk(walk: WalkEntity) {
        dao.insertWalk(walk)
    }

    suspend fun getWalks(): List<WalkEntity> {
        return dao.getAllWalks()
    }
}
