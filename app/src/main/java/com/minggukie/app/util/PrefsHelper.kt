package com.minggukie.app.util

import android.content.Context
import android.media.RingtoneManager
import android.net.Uri

object PrefsHelper {
    private const val PREF_NAME = "minggukie_prefs"
    private const val KEY_SUARA = "suara_aktif"
    private const val KEY_GETAR = "getar_aktif"
    private const val KEY_NADA = "jenis_nada"

    fun isSuaraAktif(context: Context): Boolean =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SUARA, true)

    fun setSuaraAktif(context: Context, aktif: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_SUARA, aktif).apply()
    }

    fun isGetarAktif(context: Context): Boolean =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_GETAR, true)

    fun setGetarAktif(context: Context, aktif: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_GETAR, aktif).apply()
    }

    fun getJenisNada(context: Context): Int =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_NADA, 0) // 0 = Alarm, 1 = Ringtone, 2 = Notifikasi

    fun setJenisNada(context: Context, index: Int) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putInt(KEY_NADA, index).apply()
    }

    fun getSoundUri(context: Context): Uri {
        val type = when (getJenisNada(context)) {
            1 -> RingtoneManager.TYPE_RINGTONE
            2 -> RingtoneManager.TYPE_NOTIFICATION
            else -> RingtoneManager.TYPE_ALARM
        }
        return RingtoneManager.getDefaultUri(type)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
    }
}
