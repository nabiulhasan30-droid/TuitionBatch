package com.tuitionbatch.app.data.local

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromIntList(value: List<Int>?): String {
        return value?.joinToString(",") ?: ""
    }

    @TypeConverter
    fun toIntList(value: String?): List<Int> {
        if (value.isNullOrBlank()) return emptyList()
        return value.split(",").mapNotNull { it.trim().toIntOrNull() }
    }

    @TypeConverter
    fun fromDayTimesMap(value: Map<Int, Pair<Int, Int>>?): String {
        if (value.isNullOrEmpty()) return ""
        return value.entries.joinToString(",") { (day, time) ->
            "$day=${time.first}:${time.second}"
        }
    }

    @TypeConverter
    fun toDayTimesMap(value: String?): Map<Int, Pair<Int, Int>> {
        if (value.isNullOrBlank()) return emptyMap()
        return value.split(",").mapNotNull { entry ->
            val parts = entry.trim().split("=")
            if (parts.size != 2) return@mapNotNull null
            val day = parts[0].toIntOrNull() ?: return@mapNotNull null
            val hm = parts[1].split(":")
            if (hm.size != 2) return@mapNotNull null
            val h = hm[0].toIntOrNull() ?: return@mapNotNull null
            val m = hm[1].toIntOrNull() ?: return@mapNotNull null
            day to Pair(h, m)
        }.toMap()
    }
}
