package pl.sewer.cwiczenia.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import pl.sewer.cwiczenia.data.prefs.UserPreferencesRepository
import pl.sewer.cwiczenia.data.seed.DatabaseSeeder
import javax.inject.Inject

data class AppStartState(
    val ready: Boolean = false,
    val showOnboarding: Boolean = false
)

@HiltViewModel
class AppStartViewModel @Inject constructor(
    private val seeder: DatabaseSeeder,
    private val prefs: UserPreferencesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AppStartState())
    val state: StateFlow<AppStartState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            seeder.ensureSeeded()
            val profile = prefs.profileFlow.first()
            _state.value = AppStartState(
                ready = true,
                showOnboarding = !profile.onboardingCompleted
            )
        }
    }
}
