package com.example.pawbuddyapp

import android.Manifest
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.pawbuddyapp.data.DogDatabase
import com.example.pawbuddyapp.data.DogEntity
import com.example.pawbuddyapp.data.DogRepository
import kotlinx.coroutines.*
import java.io.File
import java.io.FileOutputStream
import java.util.*

class EditDogProfileActivity : AppCompatActivity() {

    private lateinit var nameInput: EditText
    private lateinit var breedInput: EditText
    private lateinit var genderInput: EditText
    private lateinit var colorInput: EditText
    private lateinit var birthdayInput: EditText
    private lateinit var weightInput: EditText
    private lateinit var microchipInput: EditText
    private lateinit var saveBtn: Button
    private lateinit var imageBtn: ImageView

    private var selectedImageUri: String? = null

    private lateinit var galleryLauncher: ActivityResultLauncher<String>
    private lateinit var cameraLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_dog_profile)

        initViews()
        loadDogData()
        initLaunchers()
        setListeners()
    }

    private fun initViews() {
        nameInput = findViewById(R.id.inputName)
        breedInput = findViewById(R.id.inputBreed)
        genderInput = findViewById(R.id.inputGender)
        colorInput = findViewById(R.id.inputColor)
        birthdayInput = findViewById(R.id.inputBirthday)
        weightInput = findViewById(R.id.inputWeight)
        microchipInput = findViewById(R.id.inputMicrochip)
        saveBtn = findViewById(R.id.btnSave)
        imageBtn = findViewById(R.id.editDogImage)
    }

    private fun initLaunchers() {

        // GALLERY PICKER
        galleryLauncher = registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            uri?.let {
                selectedImageUri = it.toString()
                imageBtn.setImageURI(it)
            }
        }

        // CAMERA PICKER
        cameraLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val bitmap = result.data?.extras?.get("data") as? Bitmap
            bitmap?.let {
                val uri = saveBitmapToCache(it)
                selectedImageUri = uri.toString()
                imageBtn.setImageURI(uri)
            }
        }
    }

    private fun setListeners() {
        birthdayInput.setOnClickListener { openDatePicker() }

        imageBtn.setOnClickListener { showPhotoPickerDialog() }

        saveBtn.setOnClickListener { saveDogProfile() }
    }

    private fun loadDogData() {
        val repo = DogRepository(DogDatabase.getInstance(this).dogDao())

        CoroutineScope(Dispatchers.IO).launch {
            val dog = repo.getDog()
            dog?.let {
                withContext(Dispatchers.Main) {
                    nameInput.setText(it.name)
                    breedInput.setText(it.breed)
                    genderInput.setText(it.gender)
                    colorInput.setText(it.color)
                    birthdayInput.setText(it.birthdate)
                    weightInput.setText(it.weightKg?.toString())
                    microchipInput.setText(it.microchipId)
                    selectedImageUri = it.imageUri
                    it.imageUri?.let { uri -> imageBtn.setImageURI(Uri.parse(uri)) }
                }
            }
        }
    }

    private fun showPhotoPickerDialog() {
        AlertDialog.Builder(this)
            .setTitle("Choose photo")
            .setItems(arrayOf("Choose from Gallery", "Take Photo")) { _, which ->
                when (which) {
                    0 -> openGallery()
                    1 -> openCamera()
                }
            }.show()
    }

    private fun openGallery() {
        // ANDROID 13+ permission
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_MEDIA_IMAGES
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_MEDIA_IMAGES),
                100
            )
            return
        }

        // Permission OK → open gallery
        galleryLauncher.launch("image/*")
    }

    private fun openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                200
            )
            return
        }

        cameraLauncher.launch(Intent(MediaStore.ACTION_IMAGE_CAPTURE))
    }

    private fun saveBitmapToCache(bitmap: Bitmap): Uri {
        val file = File(cacheDir, "dog_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)
        }
        return Uri.fromFile(file)
    }

    private fun saveDogProfile() {
        val repo = DogRepository(DogDatabase.getInstance(this).dogDao())

        val dog = DogEntity(
            id = 1,
            name = nameInput.text.toString(),
            breed = breedInput.text.toString(),
            gender = genderInput.text.toString(),
            color = colorInput.text.toString(),
            birthdate = birthdayInput.text.toString(),
            weightKg = weightInput.text.toString().toDoubleOrNull(),
            microchipId = microchipInput.text.toString(),
            imageUri = selectedImageUri
        )

        CoroutineScope(Dispatchers.IO).launch {
            repo.updateDog(dog)
            withContext(Dispatchers.Main) {
                Toast.makeText(this@EditDogProfileActivity, "Profile updated!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun openDatePicker() {
        val c = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, y, m, d ->
                birthdayInput.setText(String.format(Locale.US, "%02d/%02d/%04d", d, m + 1, y))
            },
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH),
            c.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    // Permission callback
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 100 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            openGallery()
        }

        if (requestCode == 200 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            openCamera()
        }
    }
}
