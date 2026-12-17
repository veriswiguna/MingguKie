package com.minggukie.app.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.minggukie.app.ui.MainActivity

class AgendaReminderReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "minggukie_alarm_channel_v2"
        const val EXTRA_JUDUL = "extra_judul"
        const val EXTRA_KATEGORI = "extra_kategori"
        const val EXTRA_JAM = "extra_jam"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val judul = intent.getStringExtra(EXTRA_JUDUL) ?: "Agenda MingguKie"
        val kategori = intent.getStringExtra(EXTRA_KATEGORI) ?: "Pengingat"
        val jam = intent.getStringExtra(EXTRA_JAM) ?: ""

        // Bunyikan alarm & getar sesuai pengaturan
        ReminderAlertHelper.playSoundAndVibrate(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val soundUri = if (PrefsHelper.isSuaraAktif(context)) PrefsHelper.getSoundUri(context) else null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alarm Agenda MingguKie",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                enableVibration(PrefsHelper.isGetarAktif(context))
                vibrationPattern = longArrayOf(0, 400, 200, 400, 200, 400)
                if (soundUri != null) setSound(soundUri, audioAttrs)
            }
            manager.createNotificationChannel(channel)
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            judul.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("ALARM AGENDA: $judul")
            .setContentText("$kategori • Target pukul $jam")
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setFullScreenIntent(pendingIntent, true)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (soundUri != null) builder.setSound(soundUri)
        if (PrefsHelper.isGetarAktif(context)) builder.setVibrate(longArrayOf(0, 400, 200, 400, 200, 400))

        manager.notify(judul.hashCode(), builder.build())
    }
}
