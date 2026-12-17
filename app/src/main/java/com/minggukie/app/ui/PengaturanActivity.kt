package com.minggukie.app.ui

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.minggukie.app.databinding.ActivityPengaturanBinding
import com.minggukie.app.util.PrefsHelper
import com.minggukie.app.util.ReminderAlertHelper

class PengaturanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPengaturanBinding
    private val nadaList = listOf("Alarm Default", "Nada Dering", "Notifikasi Standar")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPengaturanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.swSuaraAlarm.isChecked = PrefsHelper.isSuaraAktif(this)
        binding.swGetar.isChecked = PrefsHelper.isGetarAktif(this)

        binding.swSuaraAlarm.setOnCheckedChangeListener { _, isChecked ->
            PrefsHelper.setSuaraAktif(this, isChecked)
        }

        binding.swGetar.setOnCheckedChangeListener { _, isChecked ->
            PrefsHelper.setGetarAktif(this, isChecked)
        }

        binding.spJenisNada.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            nadaList
        )
        binding.spJenisNada.setSelection(PrefsHelper.getJenisNada(this))
        binding.spJenisNada.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                PrefsHelper.setJenisNada(this@PengaturanActivity, position)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.btnUjiAlarm.setOnClickListener {
            ReminderAlertHelper.playSoundAndVibrate(this)
            Toast.makeText(this, "Menguji suara & getar (berhenti otomatis 3 detik)...", Toast.LENGTH_SHORT).show()
            binding.btnUjiAlarm.postDelayed({
                ReminderAlertHelper.stopSoundAndVibrate(this)
            }, 3000L)
        }

        binding.btnKembaliPengaturan.setOnClickListener {
            ReminderAlertHelper.stopSoundAndVibrate(this)
            finish()
        }
    }
}
