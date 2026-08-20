package com.example.assignmentapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.assignmentapp.data.SensorReading
import com.example.assignmentapp.data.SensorRepository
import com.example.assignmentapp.data.SensorType
import com.example.assignmentapp.domain.AlertManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SensorUiState(
    val latestTemperature: SensorReading? = null,
    val latestHumidity: SensorReading? = null,
    val temperatureHistory: List<SensorReading> = emptyList(),
    val humidityHistory: List<SensorReading> = emptyList()
)

class SensorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SensorRepository()
    private val alertManager = AlertManager(application)

    private val _uiState = MutableStateFlow(SensorUiState())
    val uiState: StateFlow<SensorUiState> = _uiState.asStateFlow()

    init {
        observeSensorData()
        viewModelScope.launch {
            repository.initSensors()
        }
    }

    fun increaseTemperature() {
        viewModelScope.launch { repository.adjustTemperature(2.0f) }
    }

    fun decreaseTemperature() {
        viewModelScope.launch { repository.adjustTemperature(-2.0f) }
    }

    fun increaseHumidity() {
        viewModelScope.launch { repository.adjustHumidity(5.0f) }
    }

    fun decreaseHumidity() {
        viewModelScope.launch { repository.adjustHumidity(-5.0f) }
    }

    private fun observeSensorData() {
        viewModelScope.launch {
            repository.sensorDataStream.collect { reading ->
                alertManager.checkAlerts(reading)
                
                _uiState.update { currentState ->
                    when (reading.type) {
                        SensorType.TEMPERATURE -> {
                            currentState.copy(
                                latestTemperature = reading,
                                temperatureHistory = (currentState.temperatureHistory + reading).takeLast(20)
                            )
                        }
                        SensorType.HUMIDITY -> {
                            currentState.copy(
                                latestHumidity = reading,
                                humidityHistory = (currentState.humidityHistory + reading).takeLast(20)
                            )
                        }
                    }
                }
            }
        }
    }
}
