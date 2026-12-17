package com.minggukie.app.util

import android.content.Context
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object ReminderAlertHelper {

    private var currentRingtone: Ringtone? = null

    fun playSoundAndVibrate(context: Context) {
        stopSoundAndVibrate(context)

        if (PrefsHelper.isSuaraAktif(context)) {
            try {
                val uri = PrefsHelper.getSoundUri(context)
                currentRingtone = RingtoneManager.getRingtone(context, uri)?.also {
                    it.play()
                }
            } catch (_: Exception) {
                // Abaikan jika perangkat tidak memiliki ringtone
            }
        }

        if (PrefsHelper.isGetarAktif(context)) {
            try {
                val pattern = longArrayOf(0, 400, 200, 400)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                    vm?.defaultVibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    @Suppress("DEPRECATION")
                    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator?.vibrate(pattern, -1)
                    }
                }
            } catch (_: Exception) {
                // Abaikan jika perangkat tidak mendukung getar
            }
        }
    }

    fun stopSoundAndVibrate(context: Context) {
        try {
            currentRingtone?.stop()
            currentRingtone = null
        } catch (_: Exception) {}

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.cancel()
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                vibrator?.cancel()
            }
        } catch (_: Exception) {}
    }
}
