package com.tuitionbatch.app.util

import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.util.Calendar

data class BengaliDate(
    val day: Int,
    val monthName: String,
    val year: Int
) {
    fun format(): String = "${DateHelper.toBengaliDigits(day)} $monthName ${DateHelper.toBengaliDigits(year)} Bongabdo"
    fun formatShort(): String = "${DateHelper.toBengaliDigits(day)} $monthName"
}

data class HijriDate(
    val day: Int,
    val monthName: String,
    val year: Int,
    val shortMonthName: String = monthName
) {
    fun format(): String = "${DateHelper.toBengaliDigits(day)} $monthName ${DateHelper.toBengaliDigits(year)} Hijri"
    fun formatShort(): String = "${DateHelper.toBengaliDigits(day)} $shortMonthName"
}

object DateHelper {

    private val bengaliDigits = mapOf(
        '0' to '0', '1' to '1', '2' to '2', '3' to '3', '4' to '4',
        '5' to '5', '6' to '6', '7' to '7', '8' to '8', '9' to '9'
    )

    fun toBengaliDigits(number: Any): String {
        return number.toString().map { bengaliDigits[it] ?: it }.joinToString("")
    }

    val bengaliDayNames = mapOf(
        Calendar.SATURDAY to "Saturday",
        Calendar.SUNDAY to "Sunday",
        Calendar.MONDAY to "Monday",
        Calendar.TUESDAY to "Tuesday",
        Calendar.WEDNESDAY to "Wednesday",
        Calendar.THURSDAY to "Thursday",
        Calendar.FRIDAY to "Friday"
    )

    val englishMonthNamesInBengali = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    val englishMonthNames = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    val englishDayNames = arrayOf(
        "Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"
    )

    fun getEnglishFormattedDate(date: LocalDate): String {
        val monthName = englishMonthNames.getOrElse(date.monthValue - 1) { date.month.name }
        return "${date.dayOfMonth} $monthName ${date.year}"
    }

    fun getEnglishMonthHeader(monthValue: Int, year: Int): String {
        val monthName = englishMonthNames.getOrElse(monthValue - 1) { "" }
        return "$monthName $year"
    }

    val hijriMonthNames = arrayOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Thani", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    val hijriShortMonthNames = arrayOf(
        "Muharram", "Safar", "Rabi-I", "Rabi-II",
        "Jumada-I", "Jumada-II", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhul-Qidah", "Dhul-Hijjah"
    )

    /**
     * English date for top header display
     * e.g.: Monday, 9 November 2026
     */
    fun getEnglishDate(cal: Calendar = Calendar.getInstance()): String {
        val dayOfWeek = bengaliDayNames[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
        val dayOfMonth = toBengaliDigits(cal.get(Calendar.DAY_OF_MONTH))
        val monthName = englishMonthNamesInBengali[cal.get(Calendar.MONTH)]
        val year = toBengaliDigits(cal.get(Calendar.YEAR))
        return "$dayOfWeek, $dayOfMonth $monthName $year"
    }

    fun getEnglishDate(date: LocalDate): String {
        val cal = Calendar.getInstance().apply {
            set(date.year, date.monthValue - 1, date.dayOfMonth)
        }
        return getEnglishDate(cal)
    }

    /**
     * Bengali date according to West Bengal Panjika and solar year calculation rules
     */
    fun getWestBengalBengaliDate(cal: Calendar = Calendar.getInstance()): String {
        val localDate = LocalDate.of(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        return getWestBengalBengaliDate(localDate).formatShort()
    }

    fun getWestBengalBengaliDate(date: LocalDate): BengaliDate {
        val year = date.year
        val month = date.monthValue
        val day = date.dayOfMonth

        // West Bengal Pohela Boishakh starts around April 15
        val bengaliYear = if (month < 4 || (month == 4 && day < 15)) {
            year - 594
        } else {
            year - 593
        }

        val isLeap = date.isLeapYear

        val bMonth: String
        val bDay: Int

        when (month) {
            1 -> {
                if (day < 15) {
                    bMonth = "Poush"
                    bDay = 15 + day
                } else {
                    bMonth = "Magh"
                    bDay = day - 14
                }
            }
            2 -> {
                if (day < 14) {
                    bMonth = "Magh"
                    bDay = 17 + day
                } else {
                    bMonth = "Falgun"
                    bDay = day - 13
                }
            }
            3 -> {
                val febDays = if (isLeap) 29 else 28
                val falgunInFeb = febDays - 13
                if (day < 15) {
                    bMonth = "Falgun"
                    bDay = falgunInFeb + day
                } else {
                    bMonth = "Chaitra"
                    bDay = day - 14
                }
            }
            4 -> {
                if (day < 15) {
                    bMonth = "Chaitra"
                    bDay = 17 + day
                } else {
                    bMonth = "Boishakh"
                    bDay = day - 14
                }
            }
            5 -> {
                if (day < 16) {
                    bMonth = "Boishakh"
                    bDay = 16 + day
                } else {
                    bMonth = "Jyoishtho"
                    bDay = day - 15
                }
            }
            6 -> {
                if (day < 16) {
                    bMonth = "Jyoishtho"
                    bDay = 16 + day
                } else {
                    bMonth = "Asharh"
                    bDay = day - 15
                }
            }
            7 -> {
                if (day < 17) {
                    bMonth = "Asharh"
                    bDay = 15 + day
                } else {
                    bMonth = "Srabon"
                    bDay = day - 16
                }
            }
            8 -> {
                if (day < 17) {
                    bMonth = "Srabon"
                    bDay = 15 + day
                } else {
                    bMonth = "Bhadro"
                    bDay = day - 16
                }
            }
            9 -> {
                if (day < 17) {
                    bMonth = "Bhadro"
                    bDay = 15 + day
                } else {
                    bMonth = "Ashwin"
                    bDay = day - 16
                }
            }
            10 -> {
                if (day < 18) {
                    bMonth = "Ashwin"
                    bDay = 14 + day
                } else {
                    bMonth = "Kartik"
                    bDay = day - 17
                }
            }
            11 -> {
                if (day < 17) {
                    bMonth = "Kartik"
                    bDay = 14 + day
                } else {
                    bMonth = "Agrahayan"
                    bDay = day - 16
                }
            }
            12 -> {
                if (day < 17) {
                    bMonth = "Agrahayan"
                    bDay = 14 + day
                } else {
                    bMonth = "Poush"
                    bDay = day - 16
                }
            }
            else -> {
                bMonth = "Boishakh"
                bDay = 1
            }
        }

        return BengaliDate(bDay, bMonth, bengaliYear)
    }

    /**
     * Arabic date and month according to Islamic Umm al-Qura / Hijri calendar
     */
    fun getArabicHijriDate(cal: Calendar = Calendar.getInstance()): String {
        val localDate = LocalDate.of(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        return getArabicHijriDate(localDate).formatShort()
    }

    fun getArabicHijriDate(date: LocalDate): HijriDate {
        return try {
            val hijrahDate = HijrahDate.from(date)
            val hDay = hijrahDate.get(ChronoField.DAY_OF_MONTH)
            val hMonth = hijrahDate.get(ChronoField.MONTH_OF_YEAR) // 1-12
            val hYear = hijrahDate.get(ChronoField.YEAR_OF_ERA)

            val monthName = hijriMonthNames.getOrElse(hMonth - 1) { "Arabic" }
            val shortMonthName = hijriShortMonthNames.getOrElse(hMonth - 1) { monthName }
            HijriDate(hDay, monthName, hYear, shortMonthName)
        } catch (e: Exception) {
            HijriDate(1, "Arabic", 1448, "Arabic")
        }
    }
}
