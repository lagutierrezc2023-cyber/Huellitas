package com.example.huellitas.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale


object DateUtils {

    private const val DAY_MILLIS = 24L * 60 * 60 * 1000
    private val LOCALE = Locale.ENGLISH

    fun now(): Long = System.currentTimeMillis()


    fun formatDate(millis: Long): String = format(millis, "MMM dd")

    fun formatDateLong(millis: Long): String = format(millis, "MMM dd, yyyy")

    fun formatTime(millis: Long): String = format(millis, "hh:mm a")

    fun formatDateTime(millis: Long): String = "${formatDate(millis)} · ${formatTime(millis)}"

    private fun format(millis: Long, pattern: String): String =
        SimpleDateFormat(pattern, LOCALE).format(Date(millis))

    fun startOfDay(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun endOfDay(millis: Long): Long = startOfDay(millis) + DAY_MILLIS - 1

    fun addDays(millis: Long, days: Int): Long = Calendar.getInstance().apply {
        timeInMillis = millis
        add(Calendar.DAY_OF_YEAR, days)
    }.timeInMillis

    fun isSameDay(a: Long, b: Long): Boolean = startOfDay(a) == startOfDay(b)

    fun isToday(millis: Long): Boolean = isSameDay(millis, now())

    fun daysUntil(millis: Long, from: Long = now()): Int =
        Math.round((startOfDay(millis) - startOfDay(from)).toDouble() / DAY_MILLIS).toInt()

    fun dueLabel(millis: Long, from: Long = now()): String = when (val d = daysUntil(millis, from)) {
        in Int.MIN_VALUE..-1 -> "Overdue"
        0 -> "Today"
        1 -> "Tomorrow"
        else -> "In $d days"
    }

    fun ageLabel(years: Int): String = when {
        years <= 0 -> "Under 1 year"
        years == 1 -> "1 year"
        else -> "$years years"
    }
}