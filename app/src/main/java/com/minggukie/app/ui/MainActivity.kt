package com.minggukie.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.minggukie.app.R
import com.minggukie.app.data.AgendaEntity
import com.minggukie.app.data.AppDatabase
import com.minggukie.app.databinding.ActivityMainBinding
import com.minggukie.app.util.BatteryHelper
import com.minggukie.app.util.DateUtils
import com.minggukie.app.util.NotificationHelper
import com.minggukie.app.util.ReminderScheduler
import com.minggukie.app.util.ReminderAlertHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: AgendaAdapter
    private val dao by lazy { AppDatabase.getInstance(this).agendaDao() }
    private var allAgenda: List<AgendaEntity> = emptyList()
    private val alertedIds = mutableSetOf<Int>()
    private var tickerJob: Job? = null
    private var isDialogShowing = false

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(
                this,
                "Izin notifikasi ditolak. Pengingat popup di aplikasi tetap aktif.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupFilterChips()
        checkNotificationPermission()
        NotificationHelper.ensureChannel(this)
        BatteryHelper.mintaPengecualianBateraiSekali(this)

        binding.fabTambah.setOnClickListener {
            startActivity(Intent(this, TambahAgendaActivity::class.java))
        }

        binding.btnPengaturan.setOnClickListener {
            startActivity(Intent(this, PengaturanActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadAgenda()
        startRealtimeChecker()
    }

    override fun onPause() {
        super.onPause()
        tickerJob?.cancel()
    }

    private fun setupRecyclerView() {
        adapter = AgendaAdapter { agenda ->
            val intent = Intent(this, DetailAgendaActivity::class.java)
            intent.putExtra(DetailAgendaActivity.EXTRA_AGENDA_ID, agenda.id)
            startActivity(intent)
        }
        binding.rvAgenda.layoutManager = LinearLayoutManager(this)
        binding.rvAgenda.adapter = adapter
    }

    private fun setupFilterChips() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, _ ->
            applyFilter()
        }
    }

    private fun loadAgenda() {
        lifecycleScope.launch {
            allAgenda = withContext(Dispatchers.IO) {
                dao.getAllAgendaOrdered()
            }
            val belumSelesai = allAgenda.count { !it.sudahSelesai }
            binding.tvRingkasan.text = "$belumSelesai agenda belum selesai"
            applyFilter()
            checkDueAgendas()
        }
    }

    private fun startRealtimeChecker() {
        tickerJob?.cancel()
        tickerJob = lifecycleScope.launch {
            while (isActive) {
                delay(15_000L)
                applyFilter() // Perbarui teks hitung mundur menit secara realtime
                checkDueAgendas()
            }
        }
    }

    private fun checkDueAgendas() {
        if (isDialogShowing) return
        val now = System.currentTimeMillis()
        val dueAgenda = allAgenda.firstOrNull { agenda ->
            !agenda.sudahSelesai &&
                !alertedIds.contains(agenda.id) &&
                (DateUtils.parseTargetMillis(agenda.tanggalTarget, agenda.jamTarget) ?: Long.MAX_VALUE) <= now
        } ?: return

        alertedIds.add(dueAgenda.id)
        isDialogShowing = true
        ReminderAlertHelper.playSoundAndVibrate(this)

        AlertDialog.Builder(this)
            .setTitle("Pengingat Agenda!")
            .setMessage(
                "Waktunya: ${dueAgenda.judulAgenda}\n" +
                    "Kategori: ${dueAgenda.kategori} (Prioritas ${dueAgenda.prioritas})\n" +
                    "Target: ${dueAgenda.tanggalTarget} pukul ${dueAgenda.jamTarget}"
            )
            .setPositiveButton("Tandai Selesai") { _, _ ->
                isDialogShowing = false
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        dao.update(dueAgenda.copy(sudahSelesai = true))
                        ReminderScheduler.cancel(this@MainActivity, dueAgenda)
                    }
                    Toast.makeText(this@MainActivity, "Agenda ditandai selesai", Toast.LENGTH_SHORT).show()
                    loadAgenda()
                }
            }
            .setNegativeButton("Tutup") { _, _ ->
                isDialogShowing = false
            }
            .setOnDismissListener {
                isDialogShowing = false
                ReminderAlertHelper.stopSoundAndVibrate(this)
            }
            .show()
    }

    private fun applyFilter() {
        val filtered = when (binding.chipGroupFilter.checkedChipId) {
            R.id.chipBelum -> allAgenda.filter { !it.sudahSelesai }
            R.id.chipSelesai -> allAgenda.filter { it.sudahSelesai }
            else -> allAgenda
        }
        adapter.submitList(filtered)

        if (filtered.isEmpty()) {
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.rvAgenda.visibility = View.GONE
        } else {
            binding.tvEmptyState.visibility = View.GONE
            binding.rvAgenda.visibility = View.VISIBLE
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
