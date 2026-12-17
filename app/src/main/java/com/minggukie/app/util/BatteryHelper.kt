package com.minggukie.app.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.appcompat.app.AlertDialog

object BatteryHelper {

    private const val PREF = "minggukie_prefs"
    private const val KEY_SUDAH_DITANYA = "baterai_sudah_ditanya"

    private fun sudahDiabaikan(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return true
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    /** Tampilkan penjelasan + buka layar pengecualian baterai. Hanya sekali agar tidak mengganggu. */
    fun mintaPengecualianBateraiSekali(activity: Activity) {
        val prefs = activity.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        if (sudahDiabaikan(activity) || prefs.getBoolean(KEY_SUDAH_DITANYA, false)) return
        prefs.edit().putBoolean(KEY_SUDAH_DITANYA, true).apply()

        AlertDialog.Builder(activity)
            .setTitle("Agar pengingat tidak telat")
            .setMessage(
                "Beberapa HP menghentikan aplikasi yang sudah ditutup sehingga alarm bisa telat atau tidak muncul.\n\n" +
                    "Izinkan MingguKie berjalan tanpa pembatasan baterai. Di HP Xiaomi/Oppo/Vivo/Realme/Samsung, " +
                    "aktifkan juga Autostart / Aktivitas latar belakang di pengaturan aplikasi."
            )
            .setPositiveButton("Buka Pengaturan") { _, _ -> bukaPengaturan(activity) }
            .setNegativeButton("Nanti", null)
            .show()
    }

    fun bukaPengaturan(activity: Activity) {
        try {
            activity.startActivity(
                Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:${activity.packageName}")
                }
            )
        } catch (_: Exception) {
            activity.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:${activity.packageName}")
                }
            )
        }
    }
}
