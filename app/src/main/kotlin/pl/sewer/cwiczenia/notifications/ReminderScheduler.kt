package pl.sewer.cwiczenia.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val workName = "fitdom_daily_reminder"
    private val microBreakWorkName = "fitdom_micro_breaks"

    fun scheduleDaily(hour: Int, minute: Int) {
        val now = LocalDateTime.now()
        var target = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        val initialDelayMinutes = Duration.between(now, target).toMinutes().coerceAtLeast(1)

        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            workName,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(workName)
    }

    fun scheduleMicroBreaks(intervalHours: Long = 3) {
        val request = PeriodicWorkRequestBuilder<MicroBreakWorker>(intervalHours, TimeUnit.HOURS)
            .setInitialDelay(intervalHours, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            microBreakWorkName,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelMicroBreaks() {
        WorkManager.getInstance(context).cancelUniqueWork(microBreakWorkName)
    }
}
