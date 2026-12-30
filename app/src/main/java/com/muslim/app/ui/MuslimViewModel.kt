package com.muslim.app.ui
import androidx.lifecycle.*
import com.muslim.app.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Calendar
import java.util.Locale

class MuslimViewModel(private val repository:DashboardRepository,private val planner:PlannerRepository,private val preferences:UserPreferences):ViewModel() {
    val dashboard=repository.dashboard.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),null)
    val settings=preferences.settings.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),AppSettings())
    val tasks=planner.tasks.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
    val projects=planner.projects.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
    val notes=planner.notes.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
    val events=planner.events.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
    val habits=planner.habits.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
    val allCheckIns=planner.allCheckIns.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
    val focusSessionCount=planner.focusSessionCount.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),0)
    val focusSessionMinutes=planner.focusSessionMinutes.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),0)
    private val todayKey=SimpleDateFormat("yyyy-MM-dd",Locale.US).format(Date())
    val islamicToday=planner.islamicDay(todayKey).stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),null)
    val todayCheckIns=planner.checkIns(todayKey).stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
    private val daysElapsedThisWeek=((Calendar.getInstance().get(Calendar.DAY_OF_WEEK)+5)%7)+1
    private val weekStartKey=SimpleDateFormat("yyyy-MM-dd",Locale.US).format(Calendar.getInstance().apply { val offset=(get(Calendar.DAY_OF_WEEK)+5)%7; add(Calendar.DAY_OF_YEAR,-offset) }.time)
    val weeklyCheckIns=planner.checkInsBetween(weekStartKey,todayKey).stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
    val weeklyIslamicDays=planner.islamicDaysBetween(weekStartKey,todayKey).stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
    val weeklyDaysElapsed=daysElapsedThisWeek

    init { viewModelScope.launch { repository.initialize() } }
    fun renameDashboard(name:String)=viewModelScope.launch { repository.rename(name) }
    fun setLanguage(language:String)=viewModelScope.launch { preferences.setLanguage(language) }
    fun setCompactDashboard(value:Boolean)=viewModelScope.launch { preferences.setCompactDashboard(value) }
    fun setPrayerCity(value:String)=viewModelScope.launch { preferences.setPrayerCity(value) }
    fun setPrayerNotifications(value:Boolean)=viewModelScope.launch { preferences.setPrayerNotifications(value) }
    fun saveTask(id:Long,title:String,description:String,priority:Int,dueDateTime:String,projectId:Long?)=viewModelScope.launch { planner.saveTask(id,title,description,priority,dueDateTime,projectId) }
    fun toggleTask(task:TaskEntity)=viewModelScope.launch { planner.toggleTask(task) }
    fun deleteTask(id:Long)=viewModelScope.launch { planner.deleteTask(id) }
    fun saveProject(id:Long,title:String,description:String)=viewModelScope.launch { planner.saveProject(id,title,description) }
    fun deleteProject(id:Long)=viewModelScope.launch { planner.deleteProject(id) }
    fun saveNote(id:Long,title:String,content:String)=viewModelScope.launch { planner.saveNote(id,title,content) }
    fun deleteNote(id:Long)=viewModelScope.launch { planner.deleteNote(id) }
    fun saveEvent(id:Long,title:String,description:String,dateTime:String)=viewModelScope.launch { planner.saveEvent(id,title,description,dateTime) }
    fun deleteEvent(id:Long)=viewModelScope.launch { planner.deleteEvent(id) }
    fun addHabit(title:String,target:Int)=viewModelScope.launch { planner.addHabit(title,target) }
    fun deleteHabit(id:Long)=viewModelScope.launch { planner.deleteHabit(id) }
    fun setHabitDone(id:Long,done:Boolean)=viewModelScope.launch { planner.setHabitDone(id,todayKey,done) }
    fun saveIslamicDay(log:IslamicDailyLogEntity)=viewModelScope.launch { planner.saveIslamicDay(log) }
    fun recordFocusSession(minutes:Int)=viewModelScope.launch { planner.recordFocusSession(minutes) }
}
class MuslimViewModelFactory(private val repository:DashboardRepository,private val planner:PlannerRepository,private val preferences:UserPreferences):ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T:ViewModel> create(modelClass:Class<T>):T {
        require(modelClass.isAssignableFrom(MuslimViewModel::class.java))
        return MuslimViewModel(repository,planner,preferences) as T
    }
}
