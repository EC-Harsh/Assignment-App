package com.example.assignmentapp.data

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class SensorRepository {
    private var lastTemperature = 25.0f
    private var lastHumidity = 50.0f

    private val _sensorDataStream = MutableSharedFlow<SensorReading>(extraBufferCapacity = 1)
    val sensorDataStream: SharedFlow<SensorReading> = _sensorDataStream.asSharedFlow()

    suspend fun initSensors() {
        _sensorDataStream.emit(SensorReading(SensorType.TEMPERATURE, lastTemperature, "°C"))
        _sensorDataStream.emit(SensorReading(SensorType.HUMIDITY, lastHumidity, "%"))
    }

    suspend fun adjustTemperature(delta: Float) {
        lastTemperature = (lastTemperature + delta).coerceIn(10f, 45f)
        _sensorDataStream.emit(SensorReading(SensorType.TEMPERATURE, lastTemperature, "°C"))
    }

    suspend fun adjustHumidity(delta: Float) {
        lastHumidity = (lastHumidity + delta).coerceIn(20f, 90f)
        _sensorDataStream.emit(SensorReading(SensorType.HUMIDITY, lastHumidity, "%"))
    }
}
