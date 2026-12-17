package com.minggukie.app.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.minggukie.app.data.AgendaEntity
import com.minggukie.app.data.AppDatabase
import com.minggukie.app.ui.MainActivity

object ReminderScheduler {

    private fun alarmPendingIntent(context: Context, agenda: AgendaEntity, create: Boolean): PendingIntent? {
        val intent = Intent(context, AgendaReminderReceiver::class.java).apply {
            putExtra(AgendaReminderReceiver.EXTRA_ID, agenda.id)
            putExtra(AgendaReminderReceiver.EXTRA_JUDUL, agenda.judulAgenda)
            putExtra(AgendaReminderReceiver.EXTRA_KATEGORI, agenda.kategori)
            putExtra(AgendaReminderReceiver.EXTRA_JAM, agenda.jamTarget)
        }
        val flags = PendingIntent.FLAG_IMMUTABLE or
            if (create) PendingIntent.FLAG_UPDATE_CURRENT else PendingIntent.FLAG_NO_CREATE
        // requestCode = id agenda (unik), BUKAN judul.hashCode() yang bisa bentrok
        return PendingIntent.getBroadcast(context, agenda.id, intent, flags)
    }

    fun schedule(context: Context, agenda: AgendaEntity) {
        if (agenda.sudahSelesai) return
        val triggerAt = DateUtils.parseTargetMillis(agenda.tanggalTarget, agenda.jamTarget) ?: return
        if (triggerAt <= System.currentTimeMillis()) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val operation = alarmPendingIntent(context, agenda, create = true) ?: return

        // showIntent = Activity (dipakai ikon alarm di status bar), BUKAN broadcast
        val showIntent = PendingIntent.getActivity(
            context,
            agenda.id,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        // setAlarmClock: tepat waktu & dikecualikan dari Doze / penghematan baterai standar Android
        alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt, showIntent), operation)
    }

    fun cancel(context: Context, agenda: AgendaEntity) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmPendingIntent(context, agenda, create = false)?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
        (context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager)
            .cancel(agenda.id)
    }

    /** Dipanggil setelah restart HP / update aplikasi / perubahan jam. Harus dipanggil dari thread IO. */
    suspend fun rescheduleAll(context: Context) {
        val dao = AppDatabase.getInstance(context).agendaDao()
        dao.getAllAgendaOrdered()
            .filter { !it.sudahSelesai }
            .forEach { schedule(context, it) }
    }
}
