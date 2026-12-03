package com.baghammai.rivatask.core.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateTimeUtils {
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    private val shortDateFormat = SimpleDateFormat("MMM d", Locale.getDefault())
    private val fullDateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())

    fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    fun isToday(timestamp: Long?): Boolean {
        if (timestamp == null) return false
        val taskCal = Calendar.getInstance().apply { timeInMillis = timestamp }
        val nowCal = Calendar.getInstance()
        return isSameDay(taskCal, nowCal)
    }

    fun isTomorrow(timestamp: Long?): Boolean {
        if (timestamp == null) return false
        val taskCal = Calendar.getInstance().apply { timeInMillis = timestamp }
        val tomorrowCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        return isSameDay(taskCal, tomorrowCal)
    }

    fun isYesterday(timestamp: Long?): Boolean {
        if (timestamp == null) return false
        val taskCal = Calendar.getInstance().apply { timeInMillis = timestamp }
        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        return isSameDay(taskCal, yesterdayCal)
    }

    fun isOverdue(timestamp: Long?, isCompleted: Boolean): Boolean {
        if (timestamp == null || isCompleted) return false
        val now = System.currentTimeMillis()
        val nowCal = Calendar.getInstance().apply { timeInMillis = now }
        val taskCal = Calendar.getInstance().apply { timeInMillis = timestamp }
        return timestamp < now && !isSameDay(taskCal, nowCal)
    }

    fun formatDueDate(timestamp: Long?): String {
        if (timestamp == null) return ""
        val taskCal = Calendar.getInstance().apply { timeInMillis = timestamp }
        val nowCal = Calendar.getInstance()

        val hasTime = taskCal.get(Calendar.HOUR_OF_DAY) != 0 || taskCal.get(Calendar.MINUTE) != 0
        val timeStr = if (hasTime) " at ${timeFormat.format(Date(timestamp))}" else ""

        return when {
            isSameDay(taskCal, nowCal) -> "Today$timeStr"
            isTomorrow(timestamp) -> "Tomorrow$timeStr"
            isYesterday(timestamp) -> "Yesterday$timeStr"
            taskCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) ->
                "${shortDateFormat.format(Date(timestamp))}$timeStr"
            else ->
                "${fullDateFormat.format(Date(timestamp))}$timeStr"
        }
    }

    fun formatTimeOnly(timestamp: Long): String {
        return timeFormat.format(Date(timestamp))
    }
}
