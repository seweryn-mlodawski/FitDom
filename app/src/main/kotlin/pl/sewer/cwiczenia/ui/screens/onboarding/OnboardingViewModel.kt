package pl.sewer.cwiczenia.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import pl.sewer.cwiczenia.data.db.BodyDao
import pl.sewer.cwiczenia.data.db.BodyMeasurementEntity
import pl.sewer.cwiczenia.data.db.FitnessTestEntity
import pl.sewer.cwiczenia.data.prefs.UserPreferencesRepository
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val prefs: UserPreferencesRepository,
    private val bodyDao: BodyDao
) : ViewModel() {

    fun saveAndFinish(
        name: String,
        heightCm: Int,
        currentWeightKg: Float,
        targetWeightKg: Float,
        waistCm: Float?,
        targetWaistCm: Float,
        pushupsMax: Int,
        plankSec: Int,
        squats60s: Int,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            prefs.completeOnboarding(
                name = name,
                heightCm = heightCm,
                currentWeightKg = currentWeightKg,
                targetWeightKg = targetWeightKg,
                targetWaistCm = targetWaistCm
            )
            bodyDao.insertMeasurement(
                BodyMeasurementEntity(
                    dateMillis = now,
                    weightKg = currentWeightKg,
                    waistCm = waistCm
                )
            )
            if (pushupsMax > 0 || plankSec > 0 || squats60s > 0) {
                bodyDao.insertFitnessTest(
                    FitnessTestEntity(
                        dateMillis = now,
                        pushupsMax = pushupsMax,
                        plankSec = plankSec,
                        squats60s = squats60s
                    )
                )
            }
            onDone()
        }
    }
}
