package com.tuitionbatch.app.data.backup

import android.content.Context
import androidx.room.withTransaction
import com.tuitionbatch.app.data.local.AppDatabase
import com.tuitionbatch.app.data.local.entity.AttendanceEntity
import com.tuitionbatch.app.data.local.entity.BatchEntity
import com.tuitionbatch.app.data.local.entity.FeeRecordEntity
import com.tuitionbatch.app.data.local.entity.NoteEntity
import com.tuitionbatch.app.data.local.entity.StudentEntity
import com.tuitionbatch.app.notification.AlarmScheduler
import com.tuitionbatch.app.ui.theme.CardStyleType
import com.tuitionbatch.app.ui.theme.CardThickness
import com.tuitionbatch.app.ui.theme.ThemeManager
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {

    private const val BACKUP_PREFS = "tuition_backup_prefs"
    private const val KEY_LAST_BACKUP = "last_backup_time"
    private const val HOLIDAY_PREFS = "holiday_alert_prefs"
    private const val KEY_LAST_HOLIDAY_DATE = "last_notified_date"
    private const val BACKUP_VERSION = 1

    fun getLastBackupTime(context: Context): String {
        val prefs = context.getSharedPreferences(BACKUP_PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LAST_BACKUP, "No backup taken yet") ?: "No backup taken yet"
    }

    fun setLastBackupTime(context: Context, timeStr: String) {
        val prefs = context.getSharedPreferences(BACKUP_PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LAST_BACKUP, timeStr).apply()
    }

    /**
     * Exports all tuition routine data (batches, students, attendance, fees, notes)
     * and app settings (theme, holiday alert preference) into a JSON string.
     */
    suspend fun exportBackupJson(context: Context, database: AppDatabase): String = withContext(Dispatchers.IO) {
        val batches = database.batchDao().getAllBatchesSync()
        val students = database.studentDao().getAllStudentsSync()
        val attendance = database.attendanceDao().getAllAttendanceSync()
        val feeRecords = database.feeDao().getAllFeeRecordsSync()
        val notes = database.noteDao().getAllNotesSync()

        val holidayPrefs = context.getSharedPreferences(HOLIDAY_PREFS, Context.MODE_PRIVATE)
        val days = listOf(
            Calendar.SATURDAY, Calendar.SUNDAY, Calendar.MONDAY,
            Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY
        )
        val thicknessObj = JSONObject().apply {
            days.forEach { d -> put(d.toString(), ThemeManager.getCardThicknessForDay(context, d).name) }
        }
        val styleObj = JSONObject().apply {
            days.forEach { d -> put(d.toString(), ThemeManager.getCardStyleForDay(context, d).name) }
        }
        val settingsObj = JSONObject().apply {
            put("selectedThemeId", ThemeManager.getSavedThemeId(context))
            put("lastHolidayNotifiedDate", holidayPrefs.getString(KEY_LAST_HOLIDAY_DATE, ""))
            put("dayCardThickness", thicknessObj)
            put("dayCardStyle", styleObj)
        }

        val batchesArr = JSONArray().apply {
            batches.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id)
                    put("name", b.name)
                    put("subject", b.subject)
                    put("grade", b.grade)
                    put("daysOfWeek", JSONArray(b.daysOfWeek))
                    put("startTimeHour", b.startTimeHour)
                    put("startTimeMinute", b.startTimeMinute)
                    put("durationMinutes", b.durationMinutes)
                    put("monthlyFee", b.monthlyFee)
                    put("location", b.location)
                    put("colorHex", b.colorHex)
                    put("isActive", b.isActive)
                    put("notes", b.notes)
                    put("alarmEnabled", b.alarmEnabled)
                    put("alarmOffsetMinutes", b.alarmOffsetMinutes)
                    put("alarmToneUri", b.alarmToneUri)
                    put("alarmToneTitle", b.alarmToneTitle)
                    put("dayAlarmTimes", JSONObject().apply {
                        b.dayAlarmTimes.forEach { (day, hm) ->
                            put(day.toString(), "${hm.first}:${hm.second}")
                        }
                    })
                    put("alarmEnabledDays", JSONArray(b.alarmEnabledDays))
                    put("dayTimes", JSONObject().apply {
                        b.dayTimes.forEach { (day, hm) ->
                            put(day.toString(), "${hm.first}:${hm.second}")
                        }
                    })
                })
            }
        }

        val studentsArr = JSONArray().apply {
            students.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("batchId", s.batchId)
                    put("name", s.name)
                    put("rollNumber", s.rollNumber)
                    put("studentPhone", s.studentPhone)
                    put("guardianName", s.guardianName)
                    put("guardianPhone", s.guardianPhone)
                    put("institution", s.institution)
                    put("joiningDate", s.joiningDate)
                    put("feeOverride", s.feeOverride ?: JSONObject.NULL)
                    put("isActive", s.isActive)
                })
            }
        }

        val attendanceArr = JSONArray().apply {
            attendance.forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("batchId", a.batchId)
                    put("studentId", a.studentId)
                    put("dateMillis", a.dateMillis)
                    put("status", a.status)
                    put("remark", a.remark)
                })
            }
        }

        val feeArr = JSONArray().apply {
            feeRecords.forEach { f ->
                put(JSONObject().apply {
                    put("id", f.id)
                    put("studentId", f.studentId)
                    put("batchId", f.batchId)
                    put("monthYear", f.monthYear)
                    put("amountPaid", f.amountPaid)
                    put("totalDue", f.totalDue)
                    put("paymentDateMillis", f.paymentDateMillis)
                    put("paymentMethod", f.paymentMethod)
                    put("isPaid", f.isPaid)
                    put("receiptNote", f.receiptNote)
                })
            }
        }

        val notesArr = JSONArray().apply {
            notes.forEach { n ->
                put(JSONObject().apply {
                    put("id", n.id)
                    put("batchId", n.batchId)
                    put("dateMillis", n.dateMillis)
                    put("topicCovered", n.topicCovered)
                    put("homeworkAssigned", n.homeworkAssigned)
                    put("examInfo", n.examInfo)
                })
            }
        }

        JSONObject().apply {
            put("app", "TuitionBatch")
            put("version", BACKUP_VERSION)
            put("exportedAt", System.currentTimeMillis())
            put("settings", settingsObj)
            put("batches", batchesArr)
            put("students", studentsArr)
            put("attendance", attendanceArr)
            put("feeRecords", feeArr)
            put("notes", notesArr)
        }.toString(2)
    }

    /**
     * Imports a JSON backup string, replacing local database records atomically
     * and restoring settings + class reminder alarms.
     */
    suspend fun importBackupJson(
        context: Context,
        database: AppDatabase,
        jsonStr: String
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(jsonStr)
            if (!root.has("batches")) return@withContext false

            val batches = parseBatches(root.optJSONArray("batches"))
            val students = parseStudents(root.optJSONArray("students"))
            val attendance = parseAttendance(root.optJSONArray("attendance"))
            val feeRecords = parseFeeRecords(root.optJSONArray("feeRecords"))
            val notes = parseNotes(root.optJSONArray("notes"))

            database.withTransaction {
                database.noteDao().deleteAllNotes()
                database.feeDao().deleteAllFeeRecords()
                database.attendanceDao().deleteAllAttendance()
                database.studentDao().deleteAllStudents()
                database.batchDao().deleteAllBatches()

                if (batches.isNotEmpty()) database.batchDao().insertBatches(batches)
                if (students.isNotEmpty()) database.studentDao().insertStudents(students)
                if (attendance.isNotEmpty()) database.attendanceDao().recordAttendanceBatch(attendance)
                if (feeRecords.isNotEmpty()) database.feeDao().insertFeeRecords(feeRecords)
                if (notes.isNotEmpty()) database.noteDao().insertNotes(notes)
            }

            // Restore settings
            root.optJSONObject("settings")?.let { settings ->
                if (settings.has("selectedThemeId")) {
                    ThemeManager.saveThemeId(context, settings.getInt("selectedThemeId"))
                }
                if (settings.has("lastHolidayNotifiedDate")) {
                    context.getSharedPreferences(HOLIDAY_PREFS, Context.MODE_PRIVATE)
                        .edit()
                        .putString(KEY_LAST_HOLIDAY_DATE, settings.optString("lastHolidayNotifiedDate", ""))
                        .apply()
                }
                settings.optJSONObject("dayCardThickness")?.let { tObj ->
                    tObj.keys().forEach { k ->
                        val d = k.toIntOrNull()
                        val t = CardThickness.entries.find { it.name == tObj.optString(k) }
                        if (d != null && t != null) ThemeManager.saveCardThicknessForDay(context, d, t)
                    }
                }
                settings.optJSONObject("dayCardStyle")?.let { sObj ->
                    sObj.keys().forEach { k ->
                        val d = k.toIntOrNull()
                        val s = CardStyleType.entries.find { it.name == sObj.optString(k) }
                        if (d != null && s != null) ThemeManager.saveCardStyleForDay(context, d, s)
                    }
                }
            }

            // Reschedule 15-minute alarms for restored batches
            AlarmScheduler.rescheduleAll(context)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun parseBatches(arr: JSONArray?): List<BatchEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val daysArr = o.optJSONArray("daysOfWeek")
            val days = if (daysArr != null) {
                List(daysArr.length()) { j -> daysArr.getInt(j) }
            } else {
                emptyList()
            }
            val dayTimesObj = o.optJSONObject("dayTimes")
            val dayTimes = mutableMapOf<Int, Pair<Int, Int>>()
            if (dayTimesObj != null) {
                dayTimesObj.keys().forEach { key ->
                    val day = key.toIntOrNull()
                    val hm = dayTimesObj.optString(key, "").split(":")
                    if (day != null && hm.size == 2) {
                        val h = hm[0].toIntOrNull()
                        val m = hm[1].toIntOrNull()
                        if (h != null && m != null) {
                            dayTimes[day] = Pair(h, m)
                        }
                    }
                }
            }
            val dayAlarmTimesObj = o.optJSONObject("dayAlarmTimes")
            val dayAlarmTimes = mutableMapOf<Int, Pair<Int, Int>>()
            if (dayAlarmTimesObj != null) {
                dayAlarmTimesObj.keys().forEach { key ->
                    val day = key.toIntOrNull()
                    val hm = dayAlarmTimesObj.optString(key, "").split(":")
                    if (day != null && hm.size == 2) {
                        val h = hm[0].toIntOrNull()
                        val m = hm[1].toIntOrNull()
                        if (h != null && m != null) {
                            dayAlarmTimes[day] = Pair(h, m)
                        }
                    }
                }
            }
            val alarmDaysArr = o.optJSONArray("alarmEnabledDays")
            val alarmEnabledDays = if (alarmDaysArr != null) {
                List(alarmDaysArr.length()) { j -> alarmDaysArr.getInt(j) }
            } else {
                emptyList()
            }
            BatchEntity(
                id = o.getLong("id"),
                name = o.getString("name"),
                subject = o.optString("subject", ""),
                grade = o.optString("grade", ""),
                daysOfWeek = days,
                startTimeHour = o.getInt("startTimeHour"),
                startTimeMinute = o.getInt("startTimeMinute"),
                durationMinutes = o.optInt("durationMinutes", 60),
                monthlyFee = o.optDouble("monthlyFee", 0.0),
                location = o.optString("location", "Offline/Home"),
                colorHex = o.optString("colorHex", "#1E40AF"),
                isActive = o.optBoolean("isActive", true),
                notes = o.optString("notes", ""),
                dayTimes = dayTimes,
                alarmEnabled = o.optBoolean("alarmEnabled", true),
                alarmOffsetMinutes = o.optInt("alarmOffsetMinutes", 15),
                alarmToneUri = o.optString("alarmToneUri", ""),
                alarmToneTitle = o.optString("alarmToneTitle", "Default Alarm"),
                dayAlarmTimes = dayAlarmTimes,
                alarmEnabledDays = alarmEnabledDays
            )
        }
    }

    private fun parseStudents(arr: JSONArray?): List<StudentEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            StudentEntity(
                id = o.getLong("id"),
                batchId = o.getLong("batchId"),
                name = o.getString("name"),
                rollNumber = o.optString("rollNumber", ""),
                studentPhone = o.optString("studentPhone", ""),
                guardianName = o.optString("guardianName", ""),
                guardianPhone = o.optString("guardianPhone", ""),
                institution = o.optString("institution", ""),
                joiningDate = o.optLong("joiningDate", System.currentTimeMillis()),
                feeOverride = if (o.isNull("feeOverride")) null else o.getDouble("feeOverride"),
                isActive = o.optBoolean("isActive", true)
            )
        }
    }

    private fun parseAttendance(arr: JSONArray?): List<AttendanceEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            AttendanceEntity(
                id = o.getLong("id"),
                batchId = o.getLong("batchId"),
                studentId = o.getLong("studentId"),
                dateMillis = o.getLong("dateMillis"),
                status = o.optString("status", "PRESENT"),
                remark = o.optString("remark", "")
            )
        }
    }

    private fun parseFeeRecords(arr: JSONArray?): List<FeeRecordEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            FeeRecordEntity(
                id = o.getLong("id"),
                studentId = o.getLong("studentId"),
                batchId = o.getLong("batchId"),
                monthYear = o.optString("monthYear", ""),
                amountPaid = o.optDouble("amountPaid", 0.0),
                totalDue = o.optDouble("totalDue", 0.0),
                paymentDateMillis = o.optLong("paymentDateMillis", System.currentTimeMillis()),
                paymentMethod = o.optString("paymentMethod", "Cash"),
                isPaid = o.optBoolean("isPaid", true),
                receiptNote = o.optString("receiptNote", "")
            )
        }
    }

    private fun parseNotes(arr: JSONArray?): List<NoteEntity> {
        if (arr == null) return emptyList()
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            NoteEntity(
                id = o.getLong("id"),
                batchId = o.getLong("batchId"),
                dateMillis = o.optLong("dateMillis", System.currentTimeMillis()),
                topicCovered = o.optString("topicCovered", ""),
                homeworkAssigned = o.optString("homeworkAssigned", ""),
                examInfo = o.optString("examInfo", "")
            )
        }
    }
}
