package com.example.pawbuddyapp

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.pawbuddyapp.data.DogDatabase
import com.example.pawbuddyapp.data.VaccineEntity
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class VaccinationsActivity : AppCompatActivity() {

    private val scope = CoroutineScope(Dispatchers.Main)
    private lateinit var db: DogDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vaccinations)

        db = DogDatabase.getInstance(this)

        val addBtn = findViewById<Button>(R.id.btnAddVaccine)
        val vaccineList = findViewById<LinearLayout>(R.id.listVaccines)

        loadVaccines(vaccineList)

        addBtn.setOnClickListener {
            openAddVaccineDialog(vaccineList)
        }
    }

    // -------------------------------------------------------
    // ADD VACCINE POPUP DIALOG
    // -------------------------------------------------------
    private fun openAddVaccineDialog(list: LinearLayout) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_vaccine, null)
        val edtName = dialogView.findViewById<EditText>(R.id.inputVaccineName)
        val edtDate = dialogView.findViewById<EditText>(R.id.inputVaccineDate)
        val edtNotes = dialogView.findViewById<EditText>(R.id.inputVaccineNotes)

        edtDate.setOnClickListener { openDatePicker(edtDate) }

        AlertDialog.Builder(this)
            .setTitle("Add Vaccine")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val vaccine = VaccineEntity(
                    vaccineName = edtName.text.toString(),
                    dueDate = edtDate.text.toString(),
                    notes = edtNotes.text.toString()
                )

                scope.launch(Dispatchers.IO) {
                    db.vaccineDao().addVaccine(vaccine)
                    scheduleNotification(vaccine)   // <<< NEW FUNCTION
                }

                loadVaccines(list)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // -------------------------------------------------------
    // LOAD VACCINES FROM DATABASE
    // -------------------------------------------------------
    private fun loadVaccines(list: LinearLayout) {
        list.removeAllViews()

        scope.launch(Dispatchers.IO) {
            val vaccines = db.vaccineDao().getAllVaccines()

            withContext(Dispatchers.Main) {
                vaccines.forEach { v ->
                    val item = layoutInflater.inflate(R.layout.item_vaccine, null)
                    item.findViewById<TextView>(R.id.txtVaccineName).text = v.vaccineName
                    item.findViewById<TextView>(R.id.txtVaccineDate).text = v.dueDate
                    item.findViewById<TextView>(R.id.txtVaccineNotes).text = v.notes
                    list.addView(item)
                }
            }
        }
    }

    // -------------------------------------------------------
    // DATE PICKER
    // -------------------------------------------------------
    private fun openDatePicker(target: EditText) {
        val c = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, y, m, d ->
                target.setText(String.format("%02d/%02d/%04d", d, m + 1, y))
            },
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH),
            c.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    // -------------------------------------------------------
    // 🔔 NOTIFICATION SCHEDULER (1 DAY BEFORE)
    // -------------------------------------------------------
    private fun scheduleNotification(vaccine: VaccineEntity) {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val date = sdf.parse(vaccine.dueDate) ?: return

        val notifyTime = Calendar.getInstance().apply {
            time = date
            add(Calendar.DAY_OF_YEAR, -1)   // notify 1 day before
            set(Calendar.HOUR_OF_DAY, 9)    // at 9:00 AM
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis

        val intent = Intent(this, VaccinationNotificationReceiver::class.java).apply {
            putExtra("vaccine_name", vaccine.vaccineName)
        }

        val pending = PendingIntent.getBroadcast(
            this,
            vaccine.id,   // unique ID
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setExact(
            AlarmManager.RTC_WAKEUP,
            notifyTime,
            pending
        )
    }
}
