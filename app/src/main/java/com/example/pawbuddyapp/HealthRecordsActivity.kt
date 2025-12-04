package com.example.pawbuddyapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class HealthRecordsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_health_records)

        // Back button
        val btnBack = findViewById<Button>(R.id.btnBackToProfile)

        btnBack.setOnClickListener {
            val intent = Intent(this, DogProfileActivity::class.java)
            startActivity(intent)
        }
    }
}
