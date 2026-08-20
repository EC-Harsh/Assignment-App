package com.example.assignmentapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.assignmentapp.data.SensorReading

@Composable
fun DashboardScreen(viewModel: SensorViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    DashboardContent(
        uiState = uiState,
        onIncreaseTemp = { viewModel.increaseTemperature() },
        onDecreaseTemp = { viewModel.decreaseTemperature() },
        onIncreaseHum = { viewModel.increaseHumidity() },
        onDecreaseHum = { viewModel.decreaseHumidity() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardContent(
    uiState: SensorUiState,
    onIncreaseTemp: () -> Unit,
    onDecreaseTemp: () -> Unit,
    onIncreaseHum: () -> Unit,
    onDecreaseHum: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Temperature and Humidity Sensor Dashboard") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Real-time Monitoring",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SensorControlCard(
                        reading = uiState.latestTemperature,
                        label = "Temperature",
                        modifier = Modifier.weight(1f),
                        color = Color(0xFFE57373),
                        onIncrease = onIncreaseTemp,
                        onDecrease = onDecreaseTemp
                    )
                    SensorControlCard(
                        reading = uiState.latestHumidity,
                        label = "Humidity",
                        modifier = Modifier.weight(1f),
                        color = Color(0xFF64B5F6),
                        onIncrease = onIncreaseHum,
                        onDecrease = onDecreaseHum
                    )
                }
            }

            item {
                ChartSection(
                    title = "Temperature Trend (°C)",
                    readings = uiState.temperatureHistory,
                    color = Color(0xFFE57373)
                )
            }

            item {
                ChartSection(
                    title = "Humidity Trend (%)",
                    readings = uiState.humidityHistory,
                    color = Color(0xFF64B5F6)
                )
            }
        }
    }
}

@Composable
fun SensorControlCard(
    reading: SensorReading?,
    label: String,
    modifier: Modifier = Modifier,
    color: Color,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = reading?.let { "${"%.1f".format(it.value)}${it.unit}" } ?: "--",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDecrease,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = color)
                }
                IconButton(
                    onClick = onIncrease,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Increase", tint = color)
                }
            }
        }
    }
}

@Composable
fun ChartSection(
    title: String,
    readings: List<SensorReading>,
    color: Color
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            SensorChart(readings = readings, color = color)
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    com.example.assignmentapp.ui.theme.AssignmentAppTheme {
        DashboardContent(
            uiState = SensorUiState(),
            onIncreaseTemp = {},
            onDecreaseTemp = {},
            onIncreaseHum = {},
            onDecreaseHum = {}
        )
    }
}
