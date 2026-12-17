package com.minggukie.app.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.minggukie.app.R
import com.minggukie.app.data.AgendaEntity
import com.minggukie.app.data.AppDatabase
import com.minggukie.app.databinding.ActivityDetailAgendaBinding
import com.minggukie.app.util.DateUtils
import com.minggukie.app.util.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailAgendaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_AGENDA_ID = "extra_agenda_id"
    }

    private lateinit var binding: ActivityDetailAgendaBinding
    private val dao by lazy { AppDatabase.getInstance(this).agendaDao() }
    private var currentAgenda: AgendaEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailAgendaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val agendaId = intent.getIntExtra(EXTRA_AGENDA_ID, -1)
        if (agendaId == -1) {
            Toast.makeText(this, "Agenda tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadDetail(agendaId)

        binding.btnUbahStatus.setOnClickListener {
            val agenda = currentAgenda ?: return@setOnClickListener
            currentAgenda = agenda.copy(sudahSelesai = !agenda.sudahSelesai)
            renderDetail()
        }

        binding.btnSimpanPerubahan.setOnClickListener {
            val agenda = currentAgenda ?: return@setOnClickListener
            val updated = agenda.copy(
                catatanPersiapan = binding.etDetailCatatan.text.toString().trim()
            )
            lifecycleScope.launch {
                withContext(Dispatchers.IO) { dao.update(updated) }
                if (updated.sudahSelesai) {
                    ReminderScheduler.cancel(this@DetailAgendaActivity, updated)
                } else {
                    ReminderScheduler.schedule(this@DetailAgendaActivity, updated)
                }
                Toast.makeText(this@DetailAgendaActivity, "Perubahan disimpan", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        binding.btnHapusAgenda.setOnClickListener {
            val agenda = currentAgenda ?: return@setOnClickListener
            lifecycleScope.launch {
                withContext(Dispatchers.IO) { dao.delete(agenda) }
                ReminderScheduler.cancel(this@DetailAgendaActivity, agenda)
                Toast.makeText(this@DetailAgendaActivity, "Agenda dihapus", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        binding.btnKembaliDetail.setOnClickListener {
            finish()
        }
    }

    private fun loadDetail(agendaId: Int) {
        lifecycleScope.launch {
            val agenda = withContext(Dispatchers.IO) { dao.getAgendaById(agendaId) }
            if (agenda == null) {
                Toast.makeText(this@DetailAgendaActivity, "Agenda tidak ditemukan", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            currentAgenda = agenda
            renderDetail()
        }
    }

    private fun renderDetail() {
        val agenda = currentAgenda ?: return
        val countdown = DateUtils.hitungMundur(agenda.tanggalTarget, agenda.jamTarget)
        binding.tvDetailJudul.text = agenda.judulAgenda
        binding.tvDetailInfo.text = "${agenda.kategori} • Prioritas ${agenda.prioritas}\nTarget: ${agenda.tanggalTarget} pukul ${agenda.jamTarget} ($countdown)"
        binding.etDetailCatatan.setText(agenda.catatanPersiapan)

        if (agenda.sudahSelesai) {
            binding.tvDetailStatus.text = "Status: Selesai"
            binding.tvDetailStatus.setTextColor(ContextCompat.getColor(this, R.color.success))
            binding.btnUbahStatus.text = "Tandai Belum Selesai"
        } else {
            binding.tvDetailStatus.text = "Status: Belum Selesai"
            binding.tvDetailStatus.setTextColor(ContextCompat.getColor(this, R.color.danger))
            binding.btnUbahStatus.text = "Tandai Selesai"
        }
    }
}
