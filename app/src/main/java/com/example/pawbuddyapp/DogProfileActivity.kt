package com.example.pawbuddyapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.pawbuddyapp.data.DogDatabase
import com.example.pawbuddyapp.data.DogEntity
import com.example.pawbuddyapp.data.DogRepository
import kotlinx.coroutines.*

class DogProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dog_profile)

        // ----------------------------------------------------
        // LOAD DOG DATA FROM ROOM
        // ----------------------------------------------------
        loadDogProfile()

        // ----------------------------------------------------
        // EDIT BUTTON
        // ----------------------------------------------------
        val editBtn = findViewById<ImageView>(R.id.btnEditDog)
        editBtn.setOnClickListener {
            startActivity(Intent(this, EditDogProfileActivity::class.java))
        }

        // ----------------------------------------------------
        // BOTTOM NAVIGATION
        // ----------------------------------------------------
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = R.id.nav_home

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {

                R.id.nav_home -> true

                R.id.nav_health -> {
                    startActivity(Intent(this, HealthRecordsActivity::class.java))
                    overridePendingTransition(0, 0)
                    true
                }

                R.id.nav_training -> {
                    startActivity(Intent(this, TrainingGuidesActivity::class.java))
                    overridePendingTransition(0, 0)
                    true
                }

                R.id.nav_walks -> {
                    startActivity(Intent(this, WalksActivity::class.java))
                    overridePendingTransition(0, 0)
                    true
                }

                R.id.nav_events -> {
                    startActivity(Intent(this, EventsActivity::class.java))
                    overridePendingTransition(0, 0)
                    true
                }

                else -> false
            }
        }
    }

    // ----------------------------------------------------
    // LOAD DOG FROM ROOM
    // ----------------------------------------------------
    private fun loadDogProfile() {
        val db = DogDatabase.getInstance(this)
        val repo = DogRepository(db.dogDao())

        CoroutineScope(Dispatchers.IO).launch {
            val dog = repo.getDog()

            if (dog != null) {
                withContext(Dispatchers.Main) {
                    updateUI(dog)
                }
            }
        }
    }

    // ----------------------------------------------------
    // UPDATE UI
    // ----------------------------------------------------
    private fun updateUI(dog: DogEntity) {

        // HEADER
        findViewById<TextView>(R.id.dogNameTextView).text = dog.name
        findViewById<TextView>(R.id.dogBreedTextView).text = dog.breed

        // DETAILS
        findViewById<TextView>(R.id.dogNameValue).text = dog.name
        findViewById<TextView>(R.id.dogBreedValue).text = dog.breed
        findViewById<TextView>(R.id.dogGenderValue).text = dog.gender
        findViewById<TextView>(R.id.dogColorValue).text = dog.color
        findViewById<TextView>(R.id.dogBirthdayValue).text = dog.birthdate

        // TODO: calculate age dynamically later
        findViewById<TextView>(R.id.dogAgeValue).text = "3y 9m"

        findViewById<TextView>(R.id.dogWeightValue).text = "${dog.weightKg} kg"
        findViewById<TextView>(R.id.dogMicrochipValue).text = dog.microchipId

        // IMAGE
        val dogImage = findViewById<ImageView>(R.id.dogImage)

        if (dog.imageUri != null) {
            dogImage.setImageURI(Uri.parse(dog.imageUri))
        } else {
            dogImage.setImageResource(R.drawable.ic_dog_placeholder)
        }
    }
}
