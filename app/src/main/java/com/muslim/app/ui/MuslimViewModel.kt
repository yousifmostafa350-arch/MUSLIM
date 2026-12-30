package com.muslim.app.ui
import androidx.lifecycle.*
import com.muslim.app.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MuslimViewModel(private val repository:DashboardRepository,private val planner:PlannerRepository,private val preferences:UserPreferences):ViewModel() {
    val dashboard=repository.dashboard.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),null)
    val settings=preferences.settings.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),AppSettings())
    val tasks=planner.tasks.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
    val projects=planner.projects.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
    val notes=planner.notes.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
    val events=planner.events.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
    val habits=planner.habits.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
    private val todayKey=SimpleDateFormat("yyyy-MM-dd",Locale.US).format(Date())
    val todayCheckIns=planner.checkIns(todayKey).stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())

    init { viewModelScope.launch { repository.initialize() } }
    fun renameDashboard(name:String)=viewModelScope.launch { repository.rename(name) }
    fun setLanguage(language:String)=viewModelScope.launch { preferences.setLanguage(language) }
    fun setCompactDashboard(value:Boolean)=viewModelScope.launch { preferences.setCompactDashboard(value) }
    fun addTask(title:String,description:String)=viewModelScope.launch { planner.addTask(title,description) }
    fun toggleTask(task:TaskEntity)=viewModelScope.launch { planner.toggleTask(task) }
    fun deleteTask(id:Long)=viewModelScope.launch { planner.deleteTask(id) }
    fun addProject(title:String,description:String)=viewModelScope.launch { planner.addProject(title,description) }
    fun deleteProject(id:Long)=viewModelScope.launch { planner.deleteProject(id) }
    fun addNote(title:String,content:String)=viewModelScope.launch { planner.addNote(title,content) }
    fun deleteNote(id:Long)=viewModelScope.launch { planner.deleteNote(id) }
    fun addEvent(title:String,description:String)=viewModelScope.launch { planner.addEvent(title,description) }
    fun deleteEvent(id:Long)=viewModelScope.launch { planner.deleteEvent(id) }
    fun addHabit(title:String,target:Int)=viewModelScope.launch { planner.addHabit(title,target) }
    fun deleteHabit(id:Long)=viewModelScope.launch { planner.deleteHabit(id) }
    fun setHabitDone(id:Long,done:Boolean)=viewModelScope.launch { planner.setHabitDone(id,todayKey,done) }
}
class MuslimViewModelFactory(private val repository:DashboardRepository,private val planner:PlannerRepository,private val preferences:UserPreferences):ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T:ViewModel> create(modelClass:Class<T>):T {
        require(modelClass.isAssignableFrom(MuslimViewModel::class.java))
        return MuslimViewModel(repository,planner,preferences) as T
    }
}
