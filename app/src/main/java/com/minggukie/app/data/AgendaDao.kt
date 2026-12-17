package com.minggukie.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface AgendaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(agenda: AgendaEntity): Long

    @Update
    suspend fun update(agenda: AgendaEntity)

    @Delete
    suspend fun delete(agenda: AgendaEntity)

    @Query("SELECT * FROM agenda_mingguan ORDER BY sudahSelesai ASC, tanggalTarget ASC, id DESC")
    suspend fun getAllAgendaOrdered(): List<AgendaEntity>

    @Query("SELECT * FROM agenda_mingguan WHERE id = :agendaId LIMIT 1")
    suspend fun getAgendaById(agendaId: Int): AgendaEntity?
}
