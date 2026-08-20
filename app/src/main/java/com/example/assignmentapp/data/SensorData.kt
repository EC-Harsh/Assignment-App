package com.example.assignmentapp.data

import java.time.Instant

enum class SensorType {
    TEMPERATURE,
    HUMIDITY
}

data class SensorReading(
    val type: SensorType,
    val value: Float,
    val unit: String,
    val timestamp: Instant = Instant.now()
)
