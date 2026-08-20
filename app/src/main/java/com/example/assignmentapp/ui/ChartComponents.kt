package com.example.assignmentapp.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.assignmentapp.data.SensorReading

@Composable
fun SensorChart(
    readings: List<SensorReading>,
    color: Color,
    modifier: Modifier = Modifier
) {
    val values = readings.map { it.value }
    val maxVal = values.maxOrNull() ?: 100f
    val minVal = values.minOrNull() ?: 0f
    val range = (maxVal - minVal).coerceAtLeast(1f)

    Box(modifier = modifier
        .fillMaxWidth()
        .height(150.dp)
    ) {
        // Y-axis Labels
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 4.dp, top = 4.dp)
        ) {
            ChartLabel(text = "%.1f".format(maxVal))
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 4.dp, bottom = 4.dp)
        ) {
            ChartLabel(text = "%.1f".format(minVal))
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 40.dp) // Space for labels
        ) {
            if (readings.size < 2) return@Canvas

            val width = size.width
            val height = size.height
            val stepX = width / (readings.size - 1)

            val path = Path().apply {
                val firstY = height - ((values[0] - minVal) / range * height)
                moveTo(0f, firstY)
                for (i in 1 until values.size) {
                    val x = i * stepX
                    val y = height - ((values[i] - minVal) / range * height)
                    lineTo(x, y)
                }
            }

            drawPath(
                path = path,
                color = color,
                style = Stroke(width = 4f)
            )

            // Draw baseline
            drawLine(
                color = Color.LightGray,
                start = Offset(0f, height),
                end = Offset(width, height),
                strokeWidth = 2f
            )
        }
    }
}

@Composable
fun ChartLabel(text: String) {
    Text(
        text = text,
        fontSize = 10.sp,
        color = Color.Gray,
        style = MaterialTheme.typography.labelSmall
    )
}
