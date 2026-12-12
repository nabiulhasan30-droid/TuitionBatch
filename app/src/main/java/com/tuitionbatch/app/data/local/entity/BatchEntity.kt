package com.tuitionbatch.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "batches")
data class BatchEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val subject: String,
    val grade: String,
    val daysOfWeek: List<Int>, // 1=Sunday, 2=Monday, ..., 7=Saturday (java.util.Calendar)
    val startTimeHour: Int,    // 0..23
    val startTimeMinute: Int,  // 0..59
    val durationMinutes: Int = 60,
    val monthlyFee: Double = 0.0,
    val location: String = "Offline/Home",
    val colorHex: String = "#1E40AF",
    val isActive: Boolean = true,
    val notes: String = "",
    val dayTimes: Map<Int, Pair<Int, Int>> = emptyMap(),
    val alarmEnabled: Boolean = false,
    val alarmOffsetMinutes: Int = 15,
    val alarmToneUri: String = "",
    val alarmToneTitle: String = "Default Alarm",
    val dayAlarmTimes: Map<Int, Pair<Int, Int>> = emptyMap(),
    val alarmEnabledDays: List<Int> = emptyList()
) {
    fun getTimeForDay(dayOfWeek: Int): Pair<Int, Int> {
        return dayTimes[dayOfWeek] ?: Pair(startTimeHour, startTimeMinute)
    }

    fun isAlarmActiveForDay(dayOfWeek: Int): Boolean {
        if (!alarmEnabled) return false
        return if (alarmEnabledDays.isEmpty()) true else alarmEnabledDays.contains(dayOfWeek)
    }

    fun getAlarmTimeForDay(dayOfWeek: Int): Pair<Int, Int> {
        dayAlarmTimes[dayOfWeek]?.let { return it }
        val (classH, classM) = getTimeForDay(dayOfWeek)
        val totalMins = ((classH * 60 + classM - alarmOffsetMinutes.coerceAtLeast(0)) % 1440 + 1440) % 1440
        return Pair(totalMins / 60, totalMins % 60)
    }
}
