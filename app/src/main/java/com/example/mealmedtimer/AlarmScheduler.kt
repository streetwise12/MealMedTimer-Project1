package com.example.mealmedtimer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object AlarmScheduler {
    // 30 minutes in milliseconds
    const val DELAY_MS = 30L * 60L * 1000L
    private const val PREFS_NAME = "timer_prefs"
    private const val KEY_TRIGGER_AT = "trigger_at"
    private const val REQUEST_CODE = 1001

    fun schedule30MinAlarm(context: Context) {
        val triggerAt = System.currentTimeMillis() + DELAY_MS
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_TRIGGER_AT, triggerAt)
            .apply()
        scheduleAt(context, triggerAt)
    }

    fun scheduleAt(context: Context, triggerAt: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showIntent = Intent(context, MainActivity::class.java)
        val showPendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE + 1,
            showIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // setAlarmClock bypasses Doze mode and wakes locked phones reliably
        val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerAt, showPendingIntent)
        alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
    }

    fun restoreIfPending(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val triggerAt = prefs.getLong(KEY_TRIGGER_AT, 0L)
        if (triggerAt > 0L) {
            if (triggerAt <= System.currentTimeMillis()) {
                val serviceIntent = Intent(context, AlarmSoundService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
            } else {
                scheduleAt(context, triggerAt)
            }
        }
    }

    fun clearSavedTimer(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_TRIGGER_AT)
            .apply()
    }
}
