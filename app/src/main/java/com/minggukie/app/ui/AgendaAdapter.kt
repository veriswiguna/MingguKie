package com.minggukie.app.ui

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.minggukie.app.R
import com.minggukie.app.data.AgendaEntity
import com.minggukie.app.databinding.ItemAgendaBinding
import com.minggukie.app.util.DateUtils

class AgendaAdapter(
    private val onItemClick: (AgendaEntity) -> Unit
) : RecyclerView.Adapter<AgendaAdapter.AgendaViewHolder>() {

    private var items: List<AgendaEntity> = emptyList()

    fun submitList(newItems: List<AgendaEntity>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AgendaViewHolder {
        val binding = ItemAgendaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AgendaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AgendaViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class AgendaViewHolder(
        private val binding: ItemAgendaBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(agenda: AgendaEntity) {
            val context = binding.root.context
            binding.tvJudul.text = agenda.judulAgenda
            binding.tvMeta.text = "${agenda.kategori} • ${agenda.tanggalTarget} (${agenda.jamTarget})"
            binding.tvHitungMundur.text = DateUtils.hitungMundur(agenda.tanggalTarget, agenda.jamTarget)

            // Badge prioritas berwarna
            binding.tvPrioritasBadge.text = agenda.prioritas
            when (agenda.prioritas) {
                "Tinggi" -> {
                    binding.tvPrioritasBadge.setTextColor(ContextCompat.getColor(context, R.color.danger))
                    binding.tvPrioritasBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.danger_soft))
                }
                "Sedang" -> {
                    binding.tvPrioritasBadge.setTextColor(ContextCompat.getColor(context, R.color.warning))
                    binding.tvPrioritasBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.warning_soft))
                }
                else -> {
                    binding.tvPrioritasBadge.setTextColor(ContextCompat.getColor(context, R.color.success))
                    binding.tvPrioritasBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.success_soft))
                }
            }

            if (agenda.sudahSelesai) {
                binding.tvJudul.paintFlags = binding.tvJudul.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvStatus.text = "Selesai"
                binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.success))
            } else {
                binding.tvJudul.paintFlags = binding.tvJudul.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvStatus.text = "Belum Selesai"
                binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.danger))
            }

            binding.root.setOnClickListener { onItemClick(agenda) }
        }
    }
}
