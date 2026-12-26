package pl.sewer.cwiczenia.ui.screens.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import pl.sewer.cwiczenia.data.db.BodyDao
import pl.sewer.cwiczenia.data.db.PlanDao
import pl.sewer.cwiczenia.data.db.PlanDayEntity
import pl.sewer.cwiczenia.data.db.PlanDayExerciseWithInfo
import pl.sewer.cwiczenia.data.db.WorkoutDao
import pl.sewer.cwiczenia.data.db.WorkoutPlanEntity
import pl.sewer.cwiczenia.data.prefs.UserPreferencesRepository
import pl.sewer.cwiczenia.data.prefs.UserProfile
import pl.sewer.cwiczenia.domain.StreakCalculator
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class TodayUiState(
    val profile: UserProfile = UserProfile(),
    val activePlan: WorkoutPlanEntity? = null,
    val todayPlanDay: PlanDayEntity? = null,
    val stretchDayId: Long? = null,
    val exercises: List<PlanDayExerciseWithInfo> = emptyList(),
    val streakDays: Int = 0,
    val totalWorkouts: Int = 0,
    val completedToday: Boolean = false,
    val latestWeightKg: Float = 82f
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class TodayViewModel @Inject constructor(
    prefs: UserPreferencesRepository,
    private val planDao: PlanDao,
    workoutDao: WorkoutDao,
    bodyDao: BodyDao
) : ViewModel() {

    private val todayDow = LocalDate.now().dayOfWeek.value

    private val activePlanFlow = prefs.profileFlow.flatMapLatest { profile ->
        planDao.observePlanById(profile.activePlanId)
    }

    private val activeDaysFlow = prefs.profileFlow.flatMapLatest { profile ->
        planDao.observeDaysForPlan(profile.activePlanId)
    }

    private val stretchDaysFlow = planDao.observeDaysForPlan("stretch_daily_10")

    private val todayExercisesFlow = activeDaysFlow.flatMapLatest { days ->
        val today = days.find { it.dayOfWeek == todayDow }
        if (today == null || today.isRest) flowOf(emptyList()) else planDao.observeExercisesForDay(today.id)
    }

    val uiState: StateFlow<TodayUiState> = combine(
        combine(prefs.profileFlow, activePlanFlow, activeDaysFlow) { p, plan, days -> Triple(p, plan, days) },
        combine(todayExercisesFlow, stretchDaysFlow) { ex, sd -> ex to sd },
        workoutDao.observeAllSessions(),
        bodyDao.observeLatestMeasurement()
    ) { (profile, plan, days), (todayExercises, stretchDays), sessions, latestMeasurement ->
        val zone = ZoneId.systemDefault()
        val todayEpoch = LocalDate.now().toEpochDay()
        val completedDays = sessions.map {
            Instant.ofEpochMilli(it.completedAtMillis).atZone(zone).toLocalDate().toEpochDay()
        }.toSet()

        TodayUiState(
            profile = profile,
            activePlan = plan,
            todayPlanDay = days.find { it.dayOfWeek == todayDow },
            stretchDayId = stretchDays.firstOrNull()?.id,
            exercises = todayExercises,
            streakDays = StreakCalculator.currentStreak(completedDays, todayEpoch),
            totalWorkouts = sessions.size,
            completedToday = completedDays.contains(todayEpoch),
            latestWeightKg = latestMeasurement?.weightKg ?: profile.startWeightKg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TodayUiState())
}
