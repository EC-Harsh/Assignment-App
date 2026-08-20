package com.example.assignmentapp.domain

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.assignmentapp.R
import com.example.assignmentapp.data.SensorReading
import com.example.assignmentapp.data.SensorType

class AlertManager(private val context: Context) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Sensor Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for abnormal sensor values"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun checkAlerts(reading: SensorReading) {
        when (reading.type) {
            SensorType.TEMPERATURE -> {
                if (reading.value > 35.0f) {
                    sendNotification("High Temperature Alert!", "Temperature reached ${"%.1f".format(reading.value)}°C")
                }
            }
            SensorType.HUMIDITY -> {
                if (reading.value > 80.0f) {
                    sendNotification("High Humidity Alert!", "Humidity reached ${"%.1f".format(reading.value)}%")
                }
            }
        }
    }

    private fun sendNotification(title: String, message: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        private const val CHANNEL_ID = "sensor_alerts"
        private const val NOTIFICATION_ID = 1001
    }
}
