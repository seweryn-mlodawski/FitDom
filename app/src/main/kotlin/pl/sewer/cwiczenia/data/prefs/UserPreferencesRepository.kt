package pl.sewer.cwiczenia.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "fitdom_prefs")

data class UserProfile(
    val onboardingCompleted: Boolean = false,
    val name: String = "",
    val heightCm: Int = 178,
    val startWeightKg: Float = 82f,
    val targetWeightKg: Float = 76f,
    val targetWaistCm: Float = 88f,
    val activePlanId: String = "start_8w",
    val ttsEnabled: Boolean = true,
    val soundBeepEnabled: Boolean = true,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val NAME = stringPreferencesKey("name")
        val HEIGHT_CM = intPreferencesKey("height_cm")
        val START_WEIGHT_KG = floatPreferencesKey("start_weight_kg")
        val TARGET_WEIGHT_KG = floatPreferencesKey("target_weight_kg")
        val TARGET_WAIST_CM = floatPreferencesKey("target_waist_cm")
        val ACTIVE_PLAN_ID = stringPreferencesKey("active_plan_id")
        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
        val BEEP_ENABLED = booleanPreferencesKey("beep_enabled")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
    }

    val profileFlow: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        UserProfile(
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            name = prefs[Keys.NAME] ?: "",
            heightCm = prefs[Keys.HEIGHT_CM] ?: 178,
            startWeightKg = prefs[Keys.START_WEIGHT_KG] ?: 82f,
            targetWeightKg = prefs[Keys.TARGET_WEIGHT_KG] ?: 76f,
            targetWaistCm = prefs[Keys.TARGET_WAIST_CM] ?: 88f,
            activePlanId = prefs[Keys.ACTIVE_PLAN_ID] ?: "start_8w",
            ttsEnabled = prefs[Keys.TTS_ENABLED] ?: true,
            soundBeepEnabled = prefs[Keys.BEEP_ENABLED] ?: true,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 18,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0
        )
    }

    suspend fun completeOnboarding(
        name: String,
        heightCm: Int,
        currentWeightKg: Float,
        targetWeightKg: Float,
        targetWaistCm: Float
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = true
            prefs[Keys.NAME] = name.trim()
            prefs[Keys.HEIGHT_CM] = heightCm
            prefs[Keys.START_WEIGHT_KG] = currentWeightKg
            prefs[Keys.TARGET_WEIGHT_KG] = targetWeightKg
            prefs[Keys.TARGET_WAIST_CM] = targetWaistCm
        }
    }

    suspend fun updateGoals(
        name: String,
        heightCm: Int,
        targetWeightKg: Float,
        targetWaistCm: Float
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NAME] = name.trim()
            prefs[Keys.HEIGHT_CM] = heightCm
            prefs[Keys.TARGET_WEIGHT_KG] = targetWeightKg
            prefs[Keys.TARGET_WAIST_CM] = targetWaistCm
        }
    }

    suspend fun setActivePlan(planId: String) {
        context.dataStore.edit { it[Keys.ACTIVE_PLAN_ID] = planId }
    }

    suspend fun setTtsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TTS_ENABLED] = enabled }
    }

    suspend fun setBeepEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BEEP_ENABLED] = enabled }
    }

    suspend fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.REMINDER_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
        }
    }
}
