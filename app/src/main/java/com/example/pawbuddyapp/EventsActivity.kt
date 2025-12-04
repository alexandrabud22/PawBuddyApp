package com.example.pawbuddyapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class EventsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_events)

        val btnPlaydate = findViewById<Button>(R.id.btnPlaydate)
        val btnVetCheckup = findViewById<Button>(R.id.btnVetCheckup)

        btnPlaydate.setOnClickListener {
            val intent = Intent(this, EventDetailsActivity::class.java)
            intent.putExtra("event_name", "Puppy Playdate")
            intent.putExtra("event_date", "22 Feb 2025 • 2:00 PM")
            intent.putExtra("event_description",
                "A fun afternoon play session for puppies to socialize and enjoy supervised activities.")
            startActivity(intent)
        }

        btnVetCheckup.setOnClickListener {
            val intent = Intent(this, EventDetailsActivity::class.java)
            intent.putExtra("event_name", "Veterinary Checkup")
            intent.putExtra("event_date", "5 Mar 2025 • 9:00 AM")
            intent.putExtra("event_description",
                "Routine veterinary health examination including weight check, vaccinations, and consultation.")
            startActivity(intent)
        }
    }
}
