package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class WaterEntry(
    val id: Long = System.currentTimeMillis(),
    val amountMl: Int,
    val timestamp: Long = System.currentTimeMillis()
) {
    val formattedTime: String
        get() {
            val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }
}
