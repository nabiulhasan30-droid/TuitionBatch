package com.tuitionbatch.app.notification

import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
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
import androidx.core.content.ContextCompat
import com.tuitionbatch.app.MainActivity
import com.tuitionbatch.app.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlarmSoundService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private val autoStopHandler = Handler(Looper.getMainLooper())
    private val autoStopRunnable = Runnable { stopSelf() }

    private var currentBatchId: Long = -1L
    private var currentBatchName: String = "Tuition Batch"
    private var currentSubject: String = "Class"
    private var currentTimeStr: String = ""
    private var currentLocation: String = ""
    private var currentToneUri: String = ""
    private var startedAtMillis: Long = 0L
    private var isHardwareReceiverRegistered = false

    private val hardwareButtonReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            when (action) {
                Intent.ACTION_SCREEN_OFF -> {
                    // Power button pressed -> Snooze for 10 minutes
                    performSnooze10Min()
                }
                "android.media.VOLUME_CHANGED_ACTION" -> {
                    // Volume Up/Down pressed (ignore first 1.5s in case of audio focus init broadcast)
                    if (System.currentTimeMillis() - startedAtMillis > 1500L) {
                        performSnooze10Min()
                    }
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_ALARM -> {
                sendBroadcast(Intent(AlarmRingActivity.ACTION_CLOSE_ALARM_SCREEN).setPackage(packageName))
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_SNOOZE_ALARM -> {
                readExtrasIfPresent(intent)
                performSnooze10Min()
                return START_NOT_STICKY
            }
            ACTION_CANCEL_SNOOZE -> {
                val bid = intent.getLongExtra(EXTRA_BATCH_ID, -1L)
                if (bid != -1L) {
                    AlarmScheduler.cancelSnooze(this, bid)
                    val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    nm.cancel(SNOOZE_NOTIF_BASE + bid.toInt())
                }
                return START_NOT_STICKY
            }
        }

        readExtrasIfPresent(intent)
        val offsetMins = intent?.getIntExtra(EXTRA_OFFSET_MINS, 15) ?: 15
        startedAtMillis = System.currentTimeMillis()

        NotificationHelper.createNotificationChannel(this)
        registerHardwareButtons()

        val ringActivityIntent = Intent(this, AlarmRingActivity::class.java).apply {
            this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_BATCH_ID, currentBatchId)
            putExtra(EXTRA_BATCH_NAME, currentBatchName)
            putExtra(EXTRA_SUBJECT, currentSubject)
            putExtra(EXTRA_TIME_STR, currentTimeStr)
            putExtra(EXTRA_LOCATION, currentLocation)
            putExtra(EXTRA_OFFSET_MINS, offsetMins)
            putExtra(EXTRA_TONE_URI, currentToneUri)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            (currentBatchId.toInt() + 10000),
            ringActivityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(this, AlarmSoundService::class.java).apply {
            action = ACTION_SNOOZE_ALARM
            putExtra(EXTRA_BATCH_ID, currentBatchId)
            putExtra(EXTRA_BATCH_NAME, currentBatchName)
            putExtra(EXTRA_SUBJECT, currentSubject)
            putExtra(EXTRA_TIME_STR, currentTimeStr)
            putExtra(EXTRA_LOCATION, currentLocation)
            putExtra(EXTRA_TONE_URI, currentToneUri)
        }
        val snoozePendingIntent = PendingIntent.getService(
            this,
            9902,
            snoozeIntent,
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
            .setContentTitle("⏰ Alarm: $currentBatchName")
            .setContentText("$timingText • Vol/Power = Snooze 10m")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "⏰ $currentBatchName ($currentSubject)\n" +
                            "$timingText\n" +
                            "🕒 Time: $currentTimeStr\n" +
                            "📍 Location: $currentLocation\n" +
                            "💡 Press Volume or Power button to Snooze 10 min"
                )
            )
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(fullScreenPendingIntent)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .addAction(R.drawable.ic_notification, "Snooze 10m", snoozePendingIntent)
            .addAction(R.drawable.ic_notification, "Dismiss", stopPendingIntent)
            .build()

        startForeground(FOREGROUND_ID, notification)

        try {
            startActivity(ringActivityIntent)
        } catch (_: Exception) {
        }

        startAlarmSound(currentToneUri)
        startVibration()

        autoStopHandler.removeCallbacks(autoStopRunnable)
        autoStopHandler.postDelayed(autoStopRunnable, 60_000L)

        return START_NOT_STICKY
    }

    private fun readExtrasIfPresent(intent: Intent?) {
        if (intent == null) return
        if (intent.hasExtra(EXTRA_BATCH_ID)) currentBatchId = intent.getLongExtra(EXTRA_BATCH_ID, -1L)
        intent.getStringExtra(EXTRA_BATCH_NAME)?.let { currentBatchName = it }
        intent.getStringExtra(EXTRA_SUBJECT)?.let { currentSubject = it }
        intent.getStringExtra(EXTRA_TIME_STR)?.let { currentTimeStr = it }
        intent.getStringExtra(EXTRA_LOCATION)?.let { currentLocation = it }
        intent.getStringExtra(EXTRA_TONE_URI)?.let { currentToneUri = it }
    }

    private fun registerHardwareButtons() {
        if (isHardwareReceiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction("android.media.VOLUME_CHANGED_ACTION")
        }
        ContextCompat.registerReceiver(
            this,
            hardwareButtonReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
        isHardwareReceiverRegistered = true
    }

    private fun performSnooze10Min() {
        val nextMillis = AlarmScheduler.scheduleSnooze10Min(
            context = this,
            batchId = currentBatchId,
            batchName = currentBatchName,
            subject = currentSubject,
            timeStr = currentTimeStr,
            location = currentLocation,
            toneUri = currentToneUri
        )

        val nextTimeLabel = SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(Date(nextMillis))
        val cancelIntent = Intent(this, AlarmSoundService::class.java).apply {
            action = ACTION_CANCEL_SNOOZE
            putExtra(EXTRA_BATCH_ID, currentBatchId)
        }
        val cancelPendingIntent = PendingIntent.getService(
            this,
            currentBatchId.toInt() + 25000,
            cancelIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val openPendingIntent = PendingIntent.getActivity(
            this,
            currentBatchId.toInt() + 26000,
            Intent(this, MainActivity::class.java).apply { putExtra("EXTRA_BATCH_ID", currentBatchId) },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeNotif = NotificationCompat.Builder(this, NotificationHelper.ALARM_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("😴 Snoozed 10 min: $currentBatchName")
            .setContentText("Will ring again at $nextTimeLabel")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .addAction(R.drawable.ic_notification, "Cancel Snooze", cancelPendingIntent)
            .build()

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(SNOOZE_NOTIF_BASE + currentBatchId.toInt(), snoozeNotif)

        sendBroadcast(Intent(AlarmRingActivity.ACTION_CLOSE_ALARM_SCREEN).setPackage(packageName))
        stopSelf()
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
        if (isHardwareReceiverRegistered) {
            try {
                unregisterReceiver(hardwareButtonReceiver)
            } catch (_: Exception) {
            }
            isHardwareReceiverRegistered = false
        }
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
        const val ACTION_SNOOZE_ALARM = "com.tuitionbatch.app.ACTION_SNOOZE_ALARM"
        const val ACTION_CANCEL_SNOOZE = "com.tuitionbatch.app.ACTION_CANCEL_SNOOZE"
        const val EXTRA_BATCH_ID = "EXTRA_BATCH_ID"
        const val EXTRA_BATCH_NAME = "EXTRA_BATCH_NAME"
        const val EXTRA_SUBJECT = "EXTRA_SUBJECT"
        const val EXTRA_TIME_STR = "EXTRA_TIME_STR"
        const val EXTRA_LOCATION = "EXTRA_LOCATION"
        const val EXTRA_OFFSET_MINS = "EXTRA_OFFSET_MINS"
        const val EXTRA_TONE_URI = "EXTRA_TONE_URI"

        private const val FOREGROUND_ID = 7788
        private const val SNOOZE_NOTIF_BASE = 8800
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
