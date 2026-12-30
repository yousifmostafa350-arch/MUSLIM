package com.muslim.app.ui
import androidx.lifecycle.*
import com.muslim.app.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MuslimViewModel(private val repository: DashboardRepository, private val preferences: UserPreferences) : ViewModel() {
    val dashboard = repository.dashboard.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val settings = preferences.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())
    init { viewModelScope.launch { repository.initialize() } }
    fun renameDashboard(name: String) { viewModelScope.launch { repository.rename(name) } }
    fun setLanguage(language: String) { viewModelScope.launch { preferences.setLanguage(language) } }
    fun setCompactDashboard(value: Boolean) { viewModelScope.launch { preferences.setCompactDashboard(value) } }
}
class MuslimViewModelFactory(private val repository: DashboardRepository, private val preferences: UserPreferences) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(MuslimViewModel::class.java))
        return MuslimViewModel(repository, preferences) as T
    }
}
