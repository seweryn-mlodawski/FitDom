package pl.sewer.cwiczenia.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pl.sewer.cwiczenia.data.db.BodyDao
import pl.sewer.cwiczenia.data.db.FitnessTestEntity
import pl.sewer.cwiczenia.data.prefs.UserPreferencesRepository
import pl.sewer.cwiczenia.data.prefs.UserProfile
import pl.sewer.cwiczenia.notifications.ReminderScheduler
import pl.sewer.cwiczenia.tts.TtsManager
import pl.sewer.cwiczenia.tts.TtsStatus
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val prefs: UserPreferencesRepository,
    private val bodyDao: BodyDao,
    private val reminderScheduler: ReminderScheduler,
    private val ttsManager: TtsManager
) : ViewModel() {

    val profile: StateFlow<UserProfile> = prefs.profileFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UserProfile()
    )

    val ttsStatus: StateFlow<TtsStatus> = ttsManager.status

    init {
        ttsManager.ensureInitialized()
    }

    fun updateGoals(name: String, heightCm: Int, targetWeightKg: Float, targetWaistCm: Float) {
        viewModelScope.launch {
            prefs.updateGoals(name, heightCm, targetWeightKg, targetWaistCm)
        }
    }

    fun setTtsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setTtsEnabled(enabled)
            if (enabled) {
                ttsManager.ensureInitialized()
                ttsManager.speak("Lektor głosowy włączony. Gotowy na trening!")
            }
        }
    }

    fun setBeepEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setBeepEnabled(enabled) }
    }

    fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            prefs.setReminder(enabled, hour, minute)
            if (enabled) {
                reminderScheduler.scheduleDaily(hour, minute)
            } else {
                reminderScheduler.cancel()
            }
        }
    }

    fun addFitnessTest(pushupsMax: Int, plankSec: Int, squats60s: Int) {
        viewModelScope.launch {
            bodyDao.insertFitnessTest(
                FitnessTestEntity(
                    dateMillis = System.currentTimeMillis(),
                    pushupsMax = pushupsMax,
                    plankSec = plankSec,
                    squats60s = squats60s
                )
            )
        }
    }
}
