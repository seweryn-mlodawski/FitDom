package pl.sewer.cwiczenia.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import pl.sewer.cwiczenia.data.db.ExerciseDao
import pl.sewer.cwiczenia.data.db.ExerciseEntity
import javax.inject.Inject

data class LibraryUiState(
    val query: String = "",
    val selectedCategory: String = "ALL",
    val exercises: List<ExerciseEntity> = emptyList(),
    val totalCount: Int = 0
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    exerciseDao: ExerciseDao
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow("ALL")

    val uiState: StateFlow<LibraryUiState> = combine(
        exerciseDao.observeAll(),
        query,
        selectedCategory
    ) { all, q, cat ->
        val filtered = all.filter { ex ->
            val matchesCat = cat == "ALL" || ex.category == cat
            val matchesQuery = q.isBlank() ||
                ex.name.contains(q, ignoreCase = true) ||
                ex.muscleGroups.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }
        LibraryUiState(
            query = q,
            selectedCategory = cat,
            exercises = filtered,
            totalCount = all.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LibraryUiState())

    fun setQuery(value: String) {
        query.value = value
    }

    fun selectCategory(category: String) {
        selectedCategory.value = category
    }
}
