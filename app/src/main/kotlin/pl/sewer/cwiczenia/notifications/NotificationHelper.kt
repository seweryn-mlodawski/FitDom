package pl.sewer.cwiczenia.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object NotificationHelper {
    const val CHANNEL_REMINDERS = "workout_reminders"
    const val NOTIFICATION_REMINDER_ID = 1001

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_REMINDERS,
                "Przypomnienia o treningu",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Codzienne przypomnienia o zaplanowanym treningu i rozciąganiu"
            }
            manager.createNotificationChannel(channel)
        }
    }
}
