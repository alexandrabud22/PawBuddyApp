package com.example.pawbuddyapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class VaccinationNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val vaccineName = intent.getStringExtra("vaccine_name") ?: return

        val notification = NotificationCompat.Builder(context, "vaccination_channel")
            .setSmallIcon(R.drawable.ic_health)
            .setContentTitle("Vaccination Reminder")
            .setContentText("Your dog has a scheduled vaccine: $vaccineName")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        NotificationManagerCompat.from(context).notify((0..999999).random(), notification)
    }
}
