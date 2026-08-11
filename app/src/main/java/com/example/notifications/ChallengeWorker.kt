package com.example.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.data.SettingsPreferences

class ChallengeWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val challengeType = inputData.getString("challenge_type") ?: "Reto 7 Días"
        showNotification(challengeType)
        return Result.success()
    }

    private fun showNotification(challengeType: String) {
        val channelId = "challenges_channel"
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Retos de cuidado facial",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones de seguimiento para tus retos de cuidado facial"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val settingsPreferences = SettingsPreferences(applicationContext)
        val message = when (challengeType) {
            "Reto 7 Días" -> {
                val day = settingsPreferences.incrementChallengeDay()
                "Día $day de tu reto de 7 días. ¡Sigue así con tu rutina de cuidado!"
            }
            "Reto Postura" -> {
                "Recuerda mantener una buena postura hoy para lucir increíble."
            }
            "Reto Hidratación 2L" -> {
                "Es hora de tomar agua. Cumple con tu hidratación de 2L hoy."
            }
            else -> "Continúa con tu reto de cuidado facial diario."
        }

        // Try to get app icon, fallback to default if not found
        val appIcon = try {
            com.example.R.mipmap.ic_launcher
        } catch (_: Exception) {
            android.R.drawable.ic_dialog_info
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(appIcon)
            .setContentTitle("Progreso de tu Reto")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1002, notification)
    }
}
