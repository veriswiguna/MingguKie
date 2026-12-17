package com.minggukie.app.util

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.minggukie.app.ui.MainActivity

class AgendaReminderReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_ID = "extra_id"
        const val EXTRA_JUDUL = "extra_judul"
        const val EXTRA_KATEGORI = "extra_kategori"
        const val EXTRA_JAM = "extra_jam"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(EXTRA_ID, 0)
        val judul = intent.getStringExtra(EXTRA_JUDUL) ?: "Agenda MingguKie"
        val kategori = intent.getStringExtra(EXTRA_KATEGORI) ?: "Pengingat"
        val jam = intent.getStringExtra(EXTRA_JAM) ?: ""

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        // Suara & getar ditangani langsung oleh channel notifikasi (USAGE_ALARM),
        // sehingga tetap berbunyi walau proses aplikasi dimatikan sistem.
        val channelId = NotificationHelper.ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, id, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("ALARM AGENDA: $judul")
            .setContentText("$kategori • Target pukul $jam")
            .setStyle(NotificationCompat.BigTextStyle().bigText("$kategori • Target pukul $jam"))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)          // heads-up di layar (Android < 8)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)   // tampil di layar kunci
            .setWhen(System.currentTimeMillis())
            .setShowWhen(true)
            .setFullScreenIntent(pendingIntent, true)              // dorong muncul di layar utama
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        // Android < 8: channel belum ada, suara & getar diatur di builder
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            if (PrefsHelper.isSuaraAktif(context)) builder.setSound(PrefsHelper.getSoundUri(context))
            if (PrefsHelper.isGetarAktif(context)) builder.setVibrate(NotificationHelper.VIBRATION_PATTERN)
        }

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(id, builder.build())
    }
}
