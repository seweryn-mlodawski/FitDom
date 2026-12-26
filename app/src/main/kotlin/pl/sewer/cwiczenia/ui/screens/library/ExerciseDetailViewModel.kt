package pl.sewer.cwiczenia.ui.screens.library

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import pl.sewer.cwiczenia.data.db.ExerciseDao
import pl.sewer.cwiczenia.data.db.ExerciseEntity
import pl.sewer.cwiczenia.data.db.PersonalRecordEntity
import pl.sewer.cwiczenia.data.db.WorkoutDao
import javax.inject.Inject

data class ExerciseDetailUiState(
    val exercise: ExerciseEntity? = null,
    val record: PersonalRecordEntity? = null
)

@HiltViewModel
class ExerciseDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    exerciseDao: ExerciseDao,
    workoutDao: WorkoutDao
) : ViewModel() {

    private val exerciseId: String = checkNotNull(savedStateHandle["exerciseId"])

    val uiState: StateFlow<ExerciseDetailUiState> = combine(
        exerciseDao.observeById(exerciseId),
        workoutDao.observeRecord(exerciseId)
    ) { ex, rec ->
        ExerciseDetailUiState(exercise = ex, record = rec)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExerciseDetailUiState())
}
