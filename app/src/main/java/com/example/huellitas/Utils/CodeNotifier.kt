package com.example.huellitas.utils

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/**
 * Muestra el codigo de recuperacion como notificacion del telefono.
 * Es la forma de "simular" el correo, porque la app no tiene servidor para mandar emails.
 */
object CodeNotifier {

    private const val CHANNEL_ID = "password_reset"
    private const val NOTIFICATION_ID = 1001

    // en Android 13+ hay que pedir permiso para mostrar notificaciones
    fun needsPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED

    // devuelve false si no se pudo mostrar (por ejemplo, el usuario nego el permiso)
    @SuppressLint("MissingPermission")
    fun showCode(context: Context, email: String, code: String): Boolean {
        if (needsPermission(context)) return false

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Password reset",
                NotificationManager.IMPORTANCE_HIGH
            )
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setContentTitle("Huellitas · Password reset")
            .setContentText("Your code is $code")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "Your Huellitas verification code is $code.\n" +
                            "It expires in 10 minutes.\nRequested for $email"
                )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            true
        } catch (e: SecurityException) {
            false
        }
    }
}