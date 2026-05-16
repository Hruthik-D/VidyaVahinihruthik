package com.vidyavahini.app.util

import java.text.SimpleDateFormat
import java.util.*

/**
 * Time utility functions for the app.
 */
object TimeUtils {

    /**
     * Get a human-readable "X min ago" string from a timestamp.
     */
    fun getTimeAgo(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp

        val seconds = diff / 1000
        val minutes = seconds / 60
        val hours = minutes / 60

        return when {
            minutes < 1 -> "just now"
            minutes < 60 -> "${minutes} min ago"
            hours < 24 -> "${hours} hr ago"
            else -> {
                val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                sdf.format(Date(timestamp))
            }
        }
    }

    /**
     * Format a timestamp as "hh:mm a" (e.g., "08:30 AM").
     */
    fun formatTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    /**
     * Get today's date as a string key (e.g., "2025-01-15") for organizing daily pings.
     */
    fun getTodayKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    /**
     * Check if a timestamp is from today.
     */
    fun isToday(timestamp: Long): Boolean {
        val todayCal = Calendar.getInstance()
        val pingCal = Calendar.getInstance().apply { timeInMillis = timestamp }

        return todayCal.get(Calendar.YEAR) == pingCal.get(Calendar.YEAR) &&
                todayCal.get(Calendar.DAY_OF_YEAR) == pingCal.get(Calendar.DAY_OF_YEAR)
    }

    /**
     * Get the start of today in milliseconds.
     */
    fun getStartOfToday(): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
