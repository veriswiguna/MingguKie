package com.minggukie.app.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.os.Build

/**
 * Setelan channel (suara/getar) TIDAK bisa diubah setelah channel dibuat.
 * Karena itu ID channel dibuat dari kombinasi pengaturan pengguna, sehingga
 * perubahan di halaman Pengaturan benar-benar berlaku pada notifikasi.
 */
object NotificationHelper {

    private const val CHANNEL_PREFIX = "minggukie_alarm_v3"
    val VIBRATION_PATTERN = longArrayOf(0, 400, 200, 400, 200, 400)

    fun channelId(context: Context): String {
        val suara = if (PrefsHelper.isSuaraAktif(context)) 1 else 0
        val getar = if (PrefsHelper.isGetarAktif(context)) 1 else 0
        val nada = PrefsHelper.getJenisNada(context)
        return "${CHANNEL_PREFIX}_s${suara}_g${getar}_n$nada"
    }

    /** Aman dipanggil berulang kali (idempoten). Dipanggil saat aplikasi dibuka DAN saat alarm berbunyi. */
    fun ensureChannel(context: Context): String {
        val id = channelId(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Hapus channel lama (versi sebelumnya) agar tidak menumpuk & tidak membingungkan
            manager.notificationChannels
                .filter { it.id.startsWith("minggukie_alarm_channel") }
                .forEach { manager.deleteNotificationChannel(it.id) }

            if (manager.getNotificationChannel(id) == null) {
                val channel = NotificationChannel(
                    id,
                    "Alarm Agenda MingguKie",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Pengingat agenda tepat waktu (muncul di layar utama & layar kunci)"
                    lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                    setBypassDnd(false)
                    enableLights(true)
                    enableVibration(PrefsHelper.isGetarAktif(context))
                    if (PrefsHelper.isGetarAktif(context)) vibrationPattern = VIBRATION_PATTERN
                    if (PrefsHelper.isSuaraAktif(context)) {
                        setSound(
                            PrefsHelper.getSoundUri(context),
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ALARM)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        )
                    } else {
                        setSound(null, null)
                    }
                }
                manager.createNotificationChannel(channel)
            }
        }
        return id
    }
}
