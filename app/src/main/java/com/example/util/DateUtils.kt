package com.example.util

import java.util.Calendar
import java.util.Locale

object UrduDateUtils {

    private val urduDays = arrayOf(
        "اتوار",
        "پیر",
        "منگل",
        "بدھ",
        "جمعرات",
        "جمعہ",
        "ہفتہ"
    )

    private val urduMonths = arrayOf(
        "جنوری",
        "فروری",
        "مارچ",
        "اپریل",
        "مئی",
        "جون",
        "جولائی",
        "اگست",
        "ستمبر",
        "اکتوبر",
        "نومبر",
        "دسمبر"
    )

    fun todayKey(): String = calendarToKey(Calendar.getInstance())

    fun calendarToKey(cal: Calendar): String {
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun keyToCalendar(dateKey: String): Calendar {
        val cal = Calendar.getInstance()
        val parts = dateKey.split("-")
        if (parts.size == 3) {
            val year = parts[0].toIntOrNull() ?: cal.get(Calendar.YEAR)
            val month = (parts[1].toIntOrNull() ?: (cal.get(Calendar.MONTH) + 1)) - 1
            val day = parts[2].toIntOrNull() ?: cal.get(Calendar.DAY_OF_MONTH)
            cal.set(year, month, day, 12, 0, 0)
            cal.set(Calendar.MILLISECOND, 0)
        }
        return cal
    }

    fun shiftDateKey(dateKey: String, daysDelta: Int): String {
        val cal = keyToCalendar(dateKey)
        cal.add(Calendar.DAY_OF_MONTH, daysDelta)
        return calendarToKey(cal)
    }

    fun formatUrduFull(dateKey: String): String {
        val cal = keyToCalendar(dateKey)
        val dayOfWeek = urduDays[(cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
        val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
        val monthName = urduMonths[cal.get(Calendar.MONTH).coerceIn(0, 11)]
        val year = cal.get(Calendar.YEAR)
        return "$dayOfWeek، $dayOfMonth $monthName $year"
    }

    fun formatUrduShort(dateKey: String): String {
        val cal = keyToCalendar(dateKey)
        val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
        val monthName = urduMonths[cal.get(Calendar.MONTH).coerceIn(0, 11)]
        val year = cal.get(Calendar.YEAR)
        return "$dayOfMonth $monthName $year"
    }

    fun getUrduDayName(dateKey: String): String {
        val cal = keyToCalendar(dateKey)
        return urduDays[(cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
    }

    fun isToday(dateKey: String): Boolean = dateKey == todayKey()

    fun isFuture(dateKey: String): Boolean = dateKey > todayKey()
}
