package com.tuitionbatch.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

class AlarmRingActivity : ComponentActivity() {

    private var batchId: Long = -1L
    private var batchName: String = "Tuition Batch"
    private var subject: String = "Class"
    private var timeStr: String = ""
    private var location: String = ""
    private var offsetMins: Int = 15
    private var toneUri: String = ""

    private val closeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        readExtras(intent)

        ContextCompat.registerReceiver(
            this,
            closeReceiver,
            IntentFilter(ACTION_CLOSE_ALARM_SCREEN),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF040714)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF07132B),
                                    Color(0xFF0B1838),
                                    Color(0xFF03050D)
                                )
                            )
                        )
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00F0FF).copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Alarm,
                                contentDescription = null,
                                tint = Color(0xFF00F0FF),
                                modifier = Modifier.size(48.dp)
                            )
                        }

                        Text(
                            text = if (offsetMins <= 0) "CLASS TIME!" else "IN $offsetMins MINUTES",
                            color = Color(0xFF00F0FF),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp
                        )

                        Text(
                            text = batchName,
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "$subject • $timeStr\n$location",
                            color = Color(0xFF94A3B8),
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.15f))
                        ) {
                            Text(
                                text = "Press Volume or Power button to Snooze 10 min",
                                color = Color(0xFFFBBF24),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { triggerSnooze() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B))
                        ) {
                            Icon(Icons.Default.Snooze, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Snooze 10 Minutes",
                                color = Color.Black,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        OutlinedButton(
                            onClick = { triggerDismiss() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, Color(0xFFEF4444))
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = Color(0xFFEF4444))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Dismiss Alarm",
                                color = Color(0xFFEF4444),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readExtras(intent)
    }

    private fun readExtras(intent: Intent?) {
        batchId = intent?.getLongExtra(AlarmSoundService.EXTRA_BATCH_ID, -1L) ?: -1L
        batchName = intent?.getStringExtra(AlarmSoundService.EXTRA_BATCH_NAME) ?: "Tuition Batch"
        subject = intent?.getStringExtra(AlarmSoundService.EXTRA_SUBJECT) ?: "Class"
        timeStr = intent?.getStringExtra(AlarmSoundService.EXTRA_TIME_STR) ?: ""
        location = intent?.getStringExtra(AlarmSoundService.EXTRA_LOCATION) ?: ""
        offsetMins = intent?.getIntExtra(AlarmSoundService.EXTRA_OFFSET_MINS, 15) ?: 15
        toneUri = intent?.getStringExtra(AlarmSoundService.EXTRA_TONE_URI).orEmpty()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP,
                KeyEvent.KEYCODE_VOLUME_DOWN,
                KeyEvent.KEYCODE_VOLUME_MUTE -> {
                    triggerSnooze()
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun triggerSnooze() {
        val intent = Intent(this, AlarmSoundService::class.java).apply {
            action = AlarmSoundService.ACTION_SNOOZE_ALARM
            putExtra(AlarmSoundService.EXTRA_BATCH_ID, batchId)
            putExtra(AlarmSoundService.EXTRA_BATCH_NAME, batchName)
            putExtra(AlarmSoundService.EXTRA_SUBJECT, subject)
            putExtra(AlarmSoundService.EXTRA_TIME_STR, timeStr)
            putExtra(AlarmSoundService.EXTRA_LOCATION, location)
            putExtra(AlarmSoundService.EXTRA_TONE_URI, toneUri)
        }
        startService(intent)
        finish()
    }

    private fun triggerDismiss() {
        AlarmSoundService.stop(this)
        finish()
    }

    override fun onDestroy() {
        try {
            unregisterReceiver(closeReceiver)
        } catch (_: Exception) {
        }
        super.onDestroy()
    }

    companion object {
        const val ACTION_CLOSE_ALARM_SCREEN = "com.tuitionbatch.app.ACTION_CLOSE_ALARM_SCREEN"
    }
}
