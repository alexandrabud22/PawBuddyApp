package com.example.pawbuddyapp

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class EventDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_event_details)

        val eventName = intent.getStringExtra("event_name")
        val eventDate = intent.getStringExtra("event_date")
        val eventDesc = intent.getStringExtra("event_description")

        findViewById<TextView>(R.id.eventTitle).text = eventName
        findViewById<TextView>(R.id.eventDate).text = eventDate
        findViewById<TextView>(R.id.eventDescription).text = eventDesc
    }
}
