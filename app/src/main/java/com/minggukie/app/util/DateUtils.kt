package com.minggukie.app.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {

    private const val DATE_FORMAT = "yyyy-MM-dd"
    private const val DATETIME_FORMAT = "yyyy-MM-dd HH:mm"

    /**
     * Menghitung mundur hari & jam ke target secara aman untuk minSdk 24.
     */
    fun hitungMundur(tanggalTarget: String, jamTarget: String = "23:59"): String {
        return try {
            val sdfDate = SimpleDateFormat(DATE_FORMAT, Locale.getDefault()).apply { isLenient = false }
            val targetDate = sdfDate.parse(tanggalTarget) ?: return tanggalTarget

            val todayCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val targetCal = Calendar.getInstance().apply {
                time = targetDate
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val diffDays = TimeUnit.MILLISECONDS.toDays(targetCal.timeInMillis - todayCal.timeInMillis)

            when {
                diffDays > 0 -> "H-$diffDays • $jamTarget"
                diffDays == 0L -> {
                    val sdfFull = SimpleDateFormat(DATETIME_FORMAT, Locale.getDefault())
                    val fullTarget = sdfFull.parse("$tanggalTarget $jamTarget")
                    if (fullTarget != null) {
                        val diffMins = TimeUnit.MILLISECONDS.toMinutes(fullTarget.time - System.currentTimeMillis())
                        when {
                            diffMins > 60 -> "Hari ini (${diffMins / 60}j ${diffMins % 60}m)"
                            diffMins > 0 -> "Hari ini ($diffMins menit lagi)"
                            diffMins == 0L -> "Sekarang!"
                            else -> "Lewat ${-diffMins} menit"
                        }
                    } else {
                        "Hari ini • $jamTarget"
                    }
                }
                else -> "Lewat ${-diffDays} hari"
            }
        } catch (e: Exception) {
            tanggalTarget
        }
    }

    fun parseTargetMillis(tanggalTarget: String, jamTarget: String): Long? {
        return try {
            val sdf = SimpleDateFormat(DATETIME_FORMAT, Locale.getDefault()).apply { isLenient = false }
            sdf.parse("$tanggalTarget $jamTarget")?.time
        } catch (e: Exception) {
            null
        }
    }
}
