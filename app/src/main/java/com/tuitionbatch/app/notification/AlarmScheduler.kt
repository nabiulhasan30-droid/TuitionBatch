package com.tuitionbatch.app.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.tuitionbatch.app.MainActivity
import com.tuitionbatch.app.data.local.AppDatabase
import com.tuitionbatch.app.data.local.entity.BatchEntity
import com.tuitionbatch.app.receiver.TuitionReminderReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

object AlarmScheduler {

    const val FIFTEEN_MINUTES_MILLIS = 15 * 60 * 1000L

    /**
     * Calculates the next occurrence of a batch class and schedules an exact alarm
     * using AlarmManager.setAlarmClock so it rings at the exact configured time.
     */
    fun schedule15MinReminder(context: Context, batch: BatchEntity) {
        if (!batch.isActive || !batch.alarmEnabled || batch.daysOfWeek.isEmpty()) {
            cancelReminder(context, batch.id)
            return
        }

        val nextClassCalendar = calculateNextClassTime(batch)
            ?: return

        val nextDay = nextClassCalendar.get(Calendar.DAY_OF_WEEK)
        val (dayHour, dayMinute) = batch.getTimeForDay(nextDay)
        val offsetMillis = batch.alarmOffsetMinutes.coerceAtLeast(0) * 60_000L
        val reminderTimeMillis = nextClassCalendar.timeInMillis - offsetMillis

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, TuitionReminderReceiver::class.java).apply {
            putExtra(TuitionReminderReceiver.EXTRA_BATCH_ID, batch.id)
            putExtra(TuitionReminderReceiver.EXTRA_BATCH_NAME, batch.name)
            putExtra(TuitionReminderReceiver.EXTRA_SUBJECT, batch.subject)
            putExtra(TuitionReminderReceiver.EXTRA_TIME_STR, formatTime(dayHour, dayMinute))
            putExtra(TuitionReminderReceiver.EXTRA_LOCATION, batch.location)
            putExtra(TuitionReminderReceiver.EXTRA_OFFSET_MINS, batch.alarmOffsetMinutes)
            putExtra(TuitionReminderReceiver.EXTRA_ALARM_TONE_URI, batch.alarmToneUri)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            batch.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showIntent = PendingIntent.getActivity(
            context,
            batch.id.toInt() + 5000,
            Intent(context, MainActivity::class.java).apply {
                putExtra("EXTRA_BATCH_ID", batch.id)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            // setAlarmClock bypasses Doze and rings at the exact second
            val alarmClockInfo = AlarmManager.AlarmClockInfo(reminderTimeMillis, showIntent)
            alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
        } catch (_: SecurityException) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        reminderTimeMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        reminderTimeMillis,
                        pendingIntent
                    )
                }
            } catch (_: SecurityException) {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    reminderTimeMillis,
                    pendingIntent
                )
            }
        }
    }

    fun cancelReminder(context: Context, batchId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, TuitionReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            batchId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    /**
     * Reschedules all active batch reminders (e.g. after device boot or database sync).
     */
    fun rescheduleAll(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getInstance(context)
            val batches = db.batchDao().getActiveBatchesSync()
            batches.forEach { batch ->
                schedule15MinReminder(context, batch)
            }
        }
    }

    /**
     * Finds the next timestamp for a batch class from now, respecting per-day custom times.
     */
    fun calculateNextClassTime(batch: BatchEntity): Calendar? {
        if (batch.daysOfWeek.isEmpty()) return null

        val now = Calendar.getInstance()
        var candidateCalendar: Calendar? = null

        val offsetMillis = batch.alarmOffsetMinutes.coerceAtLeast(0) * 60_000L

        // Check the next 8 days
        for (dayOffset in 0..7) {
            val baseCal = (now.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, dayOffset)
            }
            val dayOfWeek = baseCal.get(Calendar.DAY_OF_WEEK)
            if (batch.daysOfWeek.contains(dayOfWeek)) {
                val (hour, minute) = batch.getTimeForDay(dayOfWeek)
                val checkCal = (baseCal.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val reminderTime = checkCal.timeInMillis - offsetMillis
                if (reminderTime > now.timeInMillis) {
                    candidateCalendar = checkCal
                    break
                }
            }
        }

        return candidateCalendar
    }

    fun getNextAlarmLabel(batch: BatchEntity): String? {
        if (!batch.isActive || !batch.alarmEnabled || batch.daysOfWeek.isEmpty()) return null
        val nextClass = calculateNextClassTime(batch) ?: return null
        val alarmCal = (nextClass.clone() as Calendar).apply {
            add(Calendar.MINUTE, -batch.alarmOffsetMinutes.coerceAtLeast(0))
        }
        val dayName = when (alarmCal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> "Sat"
            Calendar.SUNDAY -> "Sun"
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            else -> ""
        }
        return "$dayName, ${formatTime(alarmCal.get(Calendar.HOUR_OF_DAY), alarmCal.get(Calendar.MINUTE))}"
    }

    fun calculateNextClassTime(daysOfWeek: List<Int>, hour: Int, minute: Int): Calendar? {
        if (daysOfWeek.isEmpty()) return null

        val now = Calendar.getInstance()
        var candidateCalendar: Calendar? = null

        // Check the next 8 days
        for (dayOffset in 0..7) {
            val checkCal = (now.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, dayOffset)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val dayOfWeek = checkCal.get(Calendar.DAY_OF_WEEK)
            if (daysOfWeek.contains(dayOfWeek)) {
                // The reminder is 15 minutes before class
                val reminderTime = checkCal.timeInMillis - FIFTEEN_MINUTES_MILLIS
                if (reminderTime > now.timeInMillis) {
                    candidateCalendar = checkCal
                    break
                }
            }
        }

        return candidateCalendar
    }

    fun formatTime(hour: Int, minute: Int): String {
        val amPm = if (hour < 12) "AM" else "PM"
        val hourIn12Format = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format("%02d:%02d %s", hourIn12Format, minute, amPm)
    }
}
