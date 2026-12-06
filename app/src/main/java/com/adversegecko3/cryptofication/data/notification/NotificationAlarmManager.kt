package com.adversegecko3.cryptofication.data.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.adversegecko3.cryptofication.data.Preferences
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationAlarmManager @Inject constructor(
    @ApplicationContext context: Context,
    private val preferences: Preferences
) {
    private val alarmManager = requireNotNull(context.getSystemService(AlarmManager::class.java))
    private val pendingIntent: PendingIntent = run {
        PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, NotificationReceiver::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
    }
    private val requestCode = 9354

    fun launchAlarmManager(newTime: String = "") {
        val userAlarm = newTime.ifBlank { preferences.getAlertTime() }
        val userAlarmParts = userAlarm.split(":")
        val calendarNow = Calendar.getInstance()
        val calendarUser = Calendar.getInstance()
        calendarUser.apply {
            set(Calendar.HOUR_OF_DAY, userAlarmParts[0].toInt())
            set(Calendar.MINUTE, userAlarmParts[1].toInt())
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Add 1 day if it only remains 60 seconds to the selected hour
        if ((calendarUser.timeInMillis + 60000) < calendarNow.timeInMillis) {
            calendarUser.add(Calendar.DAY_OF_MONTH, 1)
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendarUser.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun deleteAlarmManager() {
        alarmManager.cancel(pendingIntent)
    }
}