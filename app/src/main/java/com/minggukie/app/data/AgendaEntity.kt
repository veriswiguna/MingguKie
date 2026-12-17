package com.minggukie.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agenda_mingguan")
data class AgendaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val judulAgenda: String,
    val kategori: String,
    val tanggalTarget: String, // Format "YYYY-MM-DD"
    val jamTarget: String = "23:59", // Format "HH:mm"
    val prioritas: String,
    val catatanPersiapan: String,
    val sudahSelesai: Boolean = false
)
