package pl.sewer.cwiczenia.ui.screens.plans

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pl.sewer.cwiczenia.data.db.PlanDao
import pl.sewer.cwiczenia.data.db.PlanDayEntity
import pl.sewer.cwiczenia.data.db.PlanDayExerciseWithInfo
import pl.sewer.cwiczenia.data.db.WorkoutPlanEntity
import pl.sewer.cwiczenia.data.prefs.UserPreferencesRepository
import java.time.LocalDate
import javax.inject.Inject

data class PlansUiState(
    val plans: List<WorkoutPlanEntity> = emptyList(),
    val activePlanId: String = "start_8w",
    val selectedDayOfWeek: Int = LocalDate.now().dayOfWeek.value,
    val days: List<PlanDayEntity> = emptyList(),
    val selectedDayExercises: List<PlanDayExerciseWithInfo> = emptyList()
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class PlansViewModel @Inject constructor(
    private val planDao: PlanDao,
    private val prefs: UserPreferencesRepository
) : ViewModel() {

    private val selectedDay = MutableStateFlow(LocalDate.now().dayOfWeek.value)

    private val activePlanDaysFlow = prefs.profileFlow.flatMapLatest { profile ->
        planDao.observeDaysForPlan(profile.activePlanId)
    }

    private val selectedDayExercisesFlow = combine(
        activePlanDaysFlow,
        selectedDay
    ) { days, dow ->
        days.find { it.dayOfWeek == dow }?.id
    }.flatMapLatest { dayId ->
        if (dayId == null) flowOf(emptyList()) else planDao.observeExercisesForDay(dayId)
    }

    val uiState: StateFlow<PlansUiState> = combine(
        planDao.observeAllPlans(),
        prefs.profileFlow,
        selectedDay,
        activePlanDaysFlow,
        selectedDayExercisesFlow
    ) { plans, profile, dow, days, exercises ->
        PlansUiState(
            plans = plans,
            activePlanId = profile.activePlanId,
            selectedDayOfWeek = dow,
            days = days,
            selectedDayExercises = exercises
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlansUiState())

    fun selectPlan(planId: String) {
        viewModelScope.launch { prefs.setActivePlan(planId) }
    }

    fun selectDay(dayOfWeek: Int) {
        selectedDay.value = dayOfWeek
    }
}
