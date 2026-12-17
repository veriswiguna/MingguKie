package com.minggukie.app.ui

import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.minggukie.app.data.AgendaEntity
import com.minggukie.app.data.AppDatabase
import com.minggukie.app.databinding.ActivityTambahAgendaBinding
import com.minggukie.app.util.AgendaReminderReceiver
import com.minggukie.app.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale

class TambahAgendaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahAgendaBinding
    private val dao by lazy { AppDatabase.getInstance(this).agendaDao() }

    private val kategoriList = listOf("Tugas", "Praktikum", "Presentasi", "Organisasi")
    private val prioritasList = listOf("Tinggi", "Sedang", "Rendah")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahAgendaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinners()
        binding.etJamTarget.setText("23:59")

        binding.etTanggalTarget.setOnClickListener { showDatePicker() }
        binding.etJamTarget.setOnClickListener { showTimePicker() }
        binding.btnSimpanAgenda.setOnClickListener { simpanAgenda() }
        binding.btnKembaliTambah.setOnClickListener { finish() }
    }

    private fun setupSpinners() {
        binding.spKategori.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            kategoriList
        )
        binding.spPrioritas.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            prioritasList
        )
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val formatted = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                binding.etTanggalTarget.setText(formatted)
                binding.etTanggalTarget.error = null
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        val cal = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                val formatted = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute)
                binding.etJamTarget.setText(formatted)
            },
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun simpanAgenda() {
        val judul = binding.etJudulAgenda.text.toString().trim()
        val tanggal = binding.etTanggalTarget.text.toString().trim()
        val jam = binding.etJamTarget.text.toString().trim().ifEmpty { "23:59" }

        if (judul.isEmpty()) {
            binding.etJudulAgenda.error = "Judul agenda wajib diisi"
            Toast.makeText(this, "Judul agenda tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        if (tanggal.isEmpty()) {
            binding.etTanggalTarget.error = "Tanggal target wajib dipilih"
            Toast.makeText(this, "Tanggal target tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        val kategori = binding.spKategori.selectedItem.toString()
        val agenda = AgendaEntity(
            judulAgenda = judul,
            kategori = kategori,
            tanggalTarget = tanggal,
            jamTarget = jam,
            prioritas = binding.spPrioritas.selectedItem.toString(),
            catatanPersiapan = binding.etCatatanPersiapan.text.toString().trim(),
            sudahSelesai = false
        )

        lifecycleScope.launch {
            withContext(Dispatchers.IO) { dao.insert(agenda) }
            scheduleReminder(judul, kategori, tanggal, jam)
            val countdown = DateUtils.hitungMundur(tanggal, jam)
            Toast.makeText(
                this@TambahAgendaActivity,
                "Agenda disimpan! Pengingat aktif ($countdown)",
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
    }

    private fun scheduleReminder(judul: String, kategori: String, tanggal: String, jam: String) {
        val triggerAt = DateUtils.parseTargetMillis(tanggal, jam) ?: return
        if (triggerAt <= System.currentTimeMillis()) return

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AgendaReminderReceiver::class.java).apply {
            putExtra(AgendaReminderReceiver.EXTRA_JUDUL, judul)
            putExtra(AgendaReminderReceiver.EXTRA_KATEGORI, kategori)
            putExtra(AgendaReminderReceiver.EXTRA_JAM, jam)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            judul.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmInfo = AlarmManager.AlarmClockInfo(triggerAt, pendingIntent)
        alarmManager.setAlarmClock(alarmInfo, pendingIntent)
    }
}
