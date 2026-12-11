package com.tuitionbatch.app.notification

import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.tuitionbatch.app.MainActivity
import com.tuitionbatch.app.R

class AlarmSoundService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private val autoStopHandler = Handler(Looper.getMainLooper())
    private val autoStopRunnable = Runnable { stopSelf() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ALARM) {
            stopSelf()
            return START_NOT_STICKY
        }

        val batchId = intent?.getLongExtra(EXTRA_BATCH_ID, -1L) ?: -1L
        val batchName = intent?.getStringExtra(EXTRA_BATCH_NAME) ?: "Tuition Batch"
        val subject = intent?.getStringExtra(EXTRA_SUBJECT) ?: "Class"
        val timeStr = intent?.getStringExtra(EXTRA_TIME_STR) ?: ""
        val location = intent?.getStringExtra(EXTRA_LOCATION) ?: ""
        val offsetMins = intent?.getIntExtra(EXTRA_OFFSET_MINS, 15) ?: 15
        val toneUriStr = intent?.getStringExtra(EXTRA_TONE_URI).orEmpty()

        NotificationHelper.createNotificationChannel(this)

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("EXTRA_BATCH_ID", batchId)
            putExtra("EXTRA_STOP_ALARM", true)
        }
        val openPendingIntent = PendingIntent.getActivity(
            this,
            (batchId.toInt() + 10000),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AlarmSoundService::class.java).apply {
            action = ACTION_STOP_ALARM
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            9901,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val timingText = if (offsetMins <= 0) "Class starts now!" else "Starts in $offsetMins minutes"
        val notification = NotificationCompat.Builder(this, NotificationHelper.ALARM_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("⏰ Alarm: $batchName")
            .setContentText("$timingText • $timeStr • $location")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "⏰ $batchName ($subject)\n" +
                            "$timingText\n" +
                            "🕒 Time: $timeStr\n" +
                            "📍 Location: $location"
                )
            )
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(openPendingIntent)
            .setFullScreenIntent(openPendingIntent, true)
            .addAction(R.drawable.ic_notification, "Stop Alarm", stopPendingIntent)
            .build()

        startForeground(FOREGROUND_ID, notification)

        startAlarmSound(toneUriStr)
        startVibration()

        autoStopHandler.removeCallbacks(autoStopRunnable)
        autoStopHandler.postDelayed(autoStopRunnable, 60_000L)

        return START_NOT_STICKY
    }

    private fun startAlarmSound(toneUriStr: String) {
        stopMediaPlayer()

        val resolvedUri = resolveToneUri(this, toneUriStr)
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(this@AlarmSoundService, resolvedUri)
                isLooping = true
                prepare()
                start()
            }
        } catch (_: Exception) {
            try {
                val fallbackUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                if (fallbackUri != null) {
                    mediaPlayer = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ALARM)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        )
                        setDataSource(this@AlarmSoundService, fallbackUri)
                        isLooping = true
                        prepare()
                        start()
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun startVibration() {
        val pattern = longArrayOf(0, 600, 350, 600, 350)
        try {
            vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, 0)
            }
        } catch (_: Exception) {
        }
    }

    private fun stopMediaPlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    override fun onDestroy() {
        autoStopHandler.removeCallbacks(autoStopRunnable)
        stopMediaPlayer()
        try {
            vibrator?.cancel()
        } catch (_: Exception) {
        }
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(FOREGROUND_ID)
        super.onDestroy()
    }

    companion object {
        const val ACTION_START_ALARM = "com.tuitionbatch.app.ACTION_START_ALARM"
        const val ACTION_STOP_ALARM = "com.tuitionbatch.app.ACTION_STOP_ALARM"
        const val EXTRA_BATCH_ID = "EXTRA_BATCH_ID"
        const val EXTRA_BATCH_NAME = "EXTRA_BATCH_NAME"
        const val EXTRA_SUBJECT = "EXTRA_SUBJECT"
        const val EXTRA_TIME_STR = "EXTRA_TIME_STR"
        const val EXTRA_LOCATION = "EXTRA_LOCATION"
        const val EXTRA_OFFSET_MINS = "EXTRA_OFFSET_MINS"
        const val EXTRA_TONE_URI = "EXTRA_TONE_URI"

        private const val FOREGROUND_ID = 7788
        private const val ALARM_PREFS = "tuition_alarm_prefs"
        private const val KEY_DEFAULT_TONE_URI = "default_alarm_tone_uri"
        private const val KEY_DEFAULT_TONE_TITLE = "default_alarm_tone_title"

        fun getGlobalDefaultTone(context: Context): Pair<String, String> {
            val prefs = context.getSharedPreferences(ALARM_PREFS, Context.MODE_PRIVATE)
            val uri = prefs.getString(KEY_DEFAULT_TONE_URI, "") ?: ""
            val title = prefs.getString(KEY_DEFAULT_TONE_TITLE, "Default Phone Alarm") ?: "Default Phone Alarm"
            return Pair(uri, title)
        }

        fun saveGlobalDefaultTone(context: Context, uriStr: String, title: String) {
            context.getSharedPreferences(ALARM_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_DEFAULT_TONE_URI, uriStr)
                .putString(KEY_DEFAULT_TONE_TITLE, title)
                .apply()
        }

        fun resolveToneUri(context: Context, batchToneUri: String): Uri {
            if (batchToneUri.isNotBlank()) {
                return Uri.parse(batchToneUri)
            }
            val (globalUri, _) = getGlobalDefaultTone(context)
            if (globalUri.isNotBlank()) {
                return Uri.parse(globalUri)
            }
            return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        }

        fun stop(context: Context) {
            val intent = Intent(context, AlarmSoundService::class.java).apply {
                action = ACTION_STOP_ALARM
            }
            context.stopService(intent)
        }
    }
}
