package com.example.pawbuddyapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pawbuddyapp.data.WalkDatabase
import com.example.pawbuddyapp.data.WalkHistoryAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WalksActivity : AppCompatActivity() {

    private lateinit var walkAdapter: WalkHistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_walks)

        val recyclerView = findViewById<RecyclerView>(R.id.walkRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        walkAdapter = WalkHistoryAdapter(emptyList())
        recyclerView.adapter = walkAdapter

        loadWalks()
    }

    private fun loadWalks() {
        val db = WalkDatabase.getInstance(this)
        val dao = db.walkDao()

        CoroutineScope(Dispatchers.IO).launch {
            val walks = dao.getAllWalks()

            withContext(Dispatchers.Main) {
                walkAdapter.updateData(walks)
            }
        }
    }
}
