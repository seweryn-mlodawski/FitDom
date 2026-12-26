package pl.sewer.cwiczenia

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import pl.sewer.cwiczenia.notifications.NotificationHelper

@HiltAndroidApp
class FitDomApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
    }
}
