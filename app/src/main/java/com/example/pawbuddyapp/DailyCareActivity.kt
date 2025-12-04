package com.example.pawbuddyapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class DailyCareActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_daily_care)

        // -----------------------------
        // FEEDING → FeedingDetailActivity
        // -----------------------------
        val btnFeeding = findViewById<Button>(R.id.btnFeeding)
        btnFeeding.setOnClickListener {
            startActivity(Intent(this, FeedingDetailActivity::class.java))
        }

        val btnGrooming = findViewById<Button>(R.id.btnGrooming)
        btnGrooming.setOnClickListener {
            startActivity(Intent(this, GroomingDetailActivity::class.java))
        }

        val btnMedication = findViewById<Button>(R.id.btnMedication)
        btnMedication.setOnClickListener {
            startActivity(Intent(this, MedicationDetailActivity::class.java))
        }


    }
}
