package com.tuitionbatch.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.tuitionbatch.app.data.local.AppDatabase
import com.tuitionbatch.app.notification.AlarmScheduler
import com.tuitionbatch.app.notification.AlarmSoundService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TuitionReminderReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_BATCH_ID = "EXTRA_BATCH_ID"
        const val EXTRA_BATCH_NAME = "EXTRA_BATCH_NAME"
        const val EXTRA_SUBJECT = "EXTRA_SUBJECT"
        const val EXTRA_TIME_STR = "EXTRA_TIME_STR"
        const val EXTRA_LOCATION = "EXTRA_LOCATION"
        const val EXTRA_OFFSET_MINS = "EXTRA_OFFSET_MINS"
        const val EXTRA_ALARM_TONE_URI = "EXTRA_ALARM_TONE_URI"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val batchId = intent.getLongExtra(EXTRA_BATCH_ID, -1L)
        if (batchId == -1L) return

        val batchName = intent.getStringExtra(EXTRA_BATCH_NAME) ?: "Tuition Batch"
        val subject = intent.getStringExtra(EXTRA_SUBJECT) ?: "Class"
        val timeStr = intent.getStringExtra(EXTRA_TIME_STR) ?: ""
        val location = intent.getStringExtra(EXTRA_LOCATION) ?: "Offline"
        val offsetMins = intent.getIntExtra(EXTRA_OFFSET_MINS, 15)
        val toneUri = intent.getStringExtra(EXTRA_ALARM_TONE_URI) ?: ""

        // 1. Ring the exact-time alarm with custom tone & vibration
        val serviceIntent = Intent(context, AlarmSoundService::class.java).apply {
            action = AlarmSoundService.ACTION_START_ALARM
            putExtra(AlarmSoundService.EXTRA_BATCH_ID, batchId)
            putExtra(AlarmSoundService.EXTRA_BATCH_NAME, batchName)
            putExtra(AlarmSoundService.EXTRA_SUBJECT, subject)
            putExtra(AlarmSoundService.EXTRA_TIME_STR, timeStr)
            putExtra(AlarmSoundService.EXTRA_LOCATION, location)
            putExtra(AlarmSoundService.EXTRA_OFFSET_MINS, offsetMins)
            putExtra(AlarmSoundService.EXTRA_TONE_URI, toneUri)
        }
        ContextCompat.startForegroundService(context, serviceIntent)

        // 2. Automatically reschedule the next weekly occurrence for this batch
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getInstance(context)
                val batch = db.batchDao().getBatchByIdSync(batchId)
                if (batch != null && batch.isActive && batch.alarmEnabled) {
                    AlarmScheduler.schedule15MinReminder(context, batch)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
