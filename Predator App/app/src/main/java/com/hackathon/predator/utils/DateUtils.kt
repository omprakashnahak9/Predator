package com.hackathon.predator.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    fun formatTimestamp(timestamp: Long, pattern: String = "MMM dd, yyyy HH:mm"): String {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
    
    fun formatTimestampDetailed(timestamp: Long): String {
        return formatTimestamp(timestamp, "yyyy-MM-dd HH:mm:ss")
    }
}
