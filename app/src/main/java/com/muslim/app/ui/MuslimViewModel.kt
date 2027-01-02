package com.muslim.app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.muslim.app.ai.AiConfig
import com.muslim.app.ai.AiMessage
import com.muslim.app.ai.AssistantIntent
import com.muslim.app.ai.AssistantTaskMatcher
import com.muslim.app.ai.CloudAssistant
import com.muslim.app.ai.LocalAssistant
import com.muslim.app.ai.ProposedAction
import com.muslim.app.ai.SecureSecretStore
import com.muslim.app.data.*
import com.muslim.app.focus.CityActionResult
import com.muslim.app.focus.ExitProtection
import com.muslim.app.focus.FocusOverview
import com.muslim.app.focus.FocusOverviewBuilder
import com.muslim.app.focus.FocusPrefs
import com.muslim.app.focus.FocusRepository
import com.muslim.app.focus.FocusSessionEngine
import com.muslim.app.focus.FocusSettings
import com.muslim.app.focus.PendingCelebration
import com.muslim.app.focus.SessionConfig
import com.muslim.app.focus.SessionSnapshot
import com.muslim.app.notifications.AutomationScheduler
import com.muslim.app.notifications.FocusTimerStore
import com.muslim.app.operator.PhoneOperator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class PendingAssistantAction(
    val action: ProposedAction,
    val taskId: Long? = null,
    val taskTitle: String = ""
)

class MuslimViewModel(
    context: Context,
    private val dashboardRepository: DashboardRepository,
    private val planner: PlannerRepository,
    private val life: LifeRepository,
    private val inbox: InboxRepository,
    private val preferences: UserPreferences,
    private val automationDao: AutomationDao,
    private val focusRepository: FocusRepository
) : ViewModel() {
    private val appContext = context.applicationContext
    private val automation = AutomationEngine(appContext)

    val dashboard = dashboardRepository.dashboard.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val settings = preferences.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    val tasks = planner.tasks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val subtasks = planner.subtasks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val projects = planner.projects.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val milestones = planner.milestones.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val notes = planner.notes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val events = planner.events.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val habits = planner.habits.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allCheckIns = planner.allCheckIns.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val focusSessionCount = life.focusSessionCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
    val focusSessionMinutes = life.focusSessionMinutes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
    val focusSessions = life.recentFocusSessions().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val quranBookmarks = life.quranBookmarks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val notifications = inbox.notifications.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val communications = inbox.communications.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val automationRules = automationDao.observeRules().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val automationLogs = automationDao.observeLogs().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val operatorLogs = automationDao.observeOperatorLogs().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val assistantMessages = automationDao.observeAssistantMessages().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val todayKey = dayKey()
    val islamicToday = life.islamicDay(todayKey).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val dhikrCountsToday = life.dhikrCounts(todayKey).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val todayCheckIns = planner.checkIns(todayKey).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val daysElapsedThisWeek = ((Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
    private val weekStartKey = dayKey(Calendar.getInstance().apply {
        val offset = (get(Calendar.DAY_OF_WEEK) + 5) % 7
        add(Calendar.DAY_OF_YEAR, -offset)
    })
    val weeklyCheckIns = planner.checkInsBetween(weekStartKey, todayKey)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val weeklyIslamicDays = life.islamicDaysBetween(weekStartKey, todayKey)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val weeklyDaysElapsed = daysElapsedThisWeek

    private val _aiKeyConfigured = MutableStateFlow(SecureSecretStore.hasSecret(appContext))
    val aiKeyConfigured: StateFlow<Boolean> = _aiKeyConfigured.asStateFlow()

    private val _pendingAction = MutableStateFlow<PendingAssistantAction?>(null)
    val pendingAction: StateFlow<PendingAssistantAction?> = _pendingAction.asStateFlow()

    private val _assistantBusy = MutableStateFlow(false)
    val assistantBusy: StateFlow<Boolean> = _assistantBusy.asStateFlow()

    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    private val _operatorMessage = MutableStateFlow<String?>(null)
    val operatorMessage: StateFlow<String?> = _operatorMessage.asStateFlow()

    private val _sharedRoute = MutableStateFlow<String?>(null)
    val sharedRoute: StateFlow<String?> = _sharedRoute.asStateFlow()

    // ---------- Gamified focus & Focus City ----------
    private val initialOverview = FocusOverviewBuilder.build(null, emptyList(), emptyList(), emptyList(), emptyList())
    val focusOverview: StateFlow<FocusOverview> = focusRepository.observeOverview()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initialOverview)
    val focusRewardEvents: StateFlow<List<com.muslim.app.data.RewardEventEntity>> =
        focusRepository.observeRewardEvents(40)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _focusSettings = MutableStateFlow(FocusPrefs.readSettings(appContext))
    val focusSettings: StateFlow<FocusSettings> = _focusSettings.asStateFlow()

    private val _activeSession = MutableStateFlow<SessionSnapshot?>(null)
    val activeSession: StateFlow<SessionSnapshot?> = _activeSession.asStateFlow()

    private val _celebration = MutableStateFlow(FocusPrefs.readPendingCelebration(appContext))
    val celebration: StateFlow<PendingCelebration?> = _celebration.asStateFlow()

    private val _cityEvent = MutableStateFlow<CityActionResult?>(null)
    val cityEvent: StateFlow<CityActionResult?> = _cityEvent.asStateFlow()

    private val _placingItemId = MutableStateFlow<Long?>(null)
    val placingItemId: StateFlow<Long?> = _placingItemId.asStateFlow()

    private val _requestCityShop = MutableStateFlow(false)
    val requestCityShop: StateFlow<Boolean> = _requestCityShop.asStateFlow()

    private var lastTaskId: Long? = null

    init {
        viewModelScope.launch { dashboardRepository.initialize() }
        refreshFocusState()
        viewModelScope.launch {
            runCatching { FocusSessionEngine.reconcile(appContext) }
            refreshFocusState()
        }
    }

    fun consumeUiMessage() { _uiMessage.value = null }
    fun consumeOperatorMessage() { _operatorMessage.value = null }
    fun consumeSharedRoute() { _sharedRoute.value = null }
    fun openRoute(route: String) { _sharedRoute.value = route }

    // ---------- Dashboard & settings ----------
    fun renameDashboard(name: String) = viewModelScope.launch { dashboardRepository.rename(name) }
    fun setLanguage(language: String) = viewModelScope.launch { preferences.setLanguage(language) }
    fun setCompactDashboard(value: Boolean) = viewModelScope.launch { preferences.setCompactDashboard(value) }
    fun setThemeMode(value: String) = viewModelScope.launch { preferences.setThemeMode(value) }
    fun setPrayerCity(value: String) {
        viewModelScope.launch {
            preferences.setPrayerCity(value)
            val city = findPrayerCity(value)
            preferences.setPrayerMethod(city.recommendedMethod)
        }
    }
    fun setPrayerMethod(value: String) = viewModelScope.launch { preferences.setPrayerMethod(value) }
    fun setPrayerNotifications(value: Boolean) = viewModelScope.launch { preferences.setPrayerNotifications(value) }
    fun setTaskNotifications(value: Boolean) = viewModelScope.launch { preferences.setTaskNotifications(value) }
    fun setFocusNotifications(value: Boolean) = viewModelScope.launch { preferences.setFocusNotifications(value) }
    fun setAutomationNotifications(value: Boolean) = viewModelScope.launch { preferences.setAutomationNotifications(value) }
    fun setHabitNotifications(value: Boolean) = viewModelScope.launch { preferences.setHabitNotifications(value) }
    fun setQuietHoursEnabled(value: Boolean) = viewModelScope.launch { preferences.setQuietHoursEnabled(value) }
    fun setQuietStart(value: String) = viewModelScope.launch { preferences.setQuietStart(value) }
    fun setQuietEnd(value: String) = viewModelScope.launch { preferences.setQuietEnd(value) }
    fun setQuranDailyTarget(value: Int) = viewModelScope.launch { preferences.setQuranDailyTarget(value) }
    fun setMorningAdhkarTarget(value: Int) = viewModelScope.launch { preferences.setMorningAdhkarTarget(value) }
    fun setEveningAdhkarTarget(value: Int) = viewModelScope.launch { preferences.setEveningAdhkarTarget(value) }
    fun setOnboardingDone(value: Boolean) = viewModelScope.launch { preferences.setOnboardingDone(value) }

    // ---------- Planner ----------
    fun saveTask(draft: TaskDraft) = viewModelScope.launch {
        val id = planner.saveTask(draft)
        if (id == null) _uiMessage.value = if (settings.value.language == "ar") "تعذر حفظ المهمة. راجع العنوان والتاريخ." else "Could not save the task. Check the title and date."
    }
    fun toggleTask(task: TaskEntity) = viewModelScope.launch {
        val completed = planner.toggleTask(task)
        if (completed) automation.fire("TASK_COMPLETED", mapOf("task" to task.title))
    }
    fun deleteTask(id: Long) = viewModelScope.launch { planner.deleteTask(id) }
    fun archiveCompletedTasks() = viewModelScope.launch { planner.archiveCompletedTasks() }
    fun addSubtask(taskId: Long, title: String) = viewModelScope.launch { planner.addSubtask(taskId, title) }
    fun toggleSubtask(subtask: SubtaskEntity) = viewModelScope.launch { planner.toggleSubtask(subtask) }
    fun deleteSubtask(id: Long) = viewModelScope.launch { planner.deleteSubtask(id) }

    fun saveProject(draft: ProjectDraft) = viewModelScope.launch {
        val id = planner.saveProject(draft)
        if (id != null && draft.id == 0L) {
            automation.fire("PROJECT_CREATED", mapOf("project" to draft.title.trim()))
        } else if (id == null) {
            _uiMessage.value = if (settings.value.language == "ar") "تعذر حفظ المشروع. راجع البيانات." else "Could not save the project. Check the fields."
        }
    }
    fun deleteProject(id: Long) = viewModelScope.launch { planner.deleteProject(id) }
    fun addMilestone(projectId: Long, title: String, due: String) = viewModelScope.launch { planner.addMilestone(projectId, title, due) }
    fun toggleMilestone(milestone: MilestoneEntity) = viewModelScope.launch { planner.toggleMilestone(milestone) }
    fun deleteMilestone(id: Long) = viewModelScope.launch { planner.deleteMilestone(id) }

    fun saveNote(draft: NoteDraft) = viewModelScope.launch {
        if (planner.saveNote(draft) == null) _uiMessage.value = if (settings.value.language == "ar") "تعذر حفظ الملاحظة." else "Could not save the note."
    }
    fun setNotePinned(id: Long, pinned: Boolean) = viewModelScope.launch { planner.setNotePinned(id, pinned) }
    fun deleteNote(id: Long) = viewModelScope.launch { planner.deleteNote(id) }

    fun saveEvent(draft: EventDraft) = viewModelScope.launch {
        if (planner.saveEvent(draft) == null) _uiMessage.value = if (settings.value.language == "ar") "تعذر حفظ الموعد. راجع العنوان والتاريخ." else "Could not save the event. Check the title and date."
    }
    fun deleteEvent(id: Long) = viewModelScope.launch { planner.deleteEvent(id) }

    fun addHabit(title: String, target: Int, reminderMinute: Int?) = viewModelScope.launch { planner.addHabit(title, target, reminderMinute) }
    fun deleteHabit(id: Long) = viewModelScope.launch { planner.deleteHabit(id) }
    fun setHabitDone(habitId: Long, done: Boolean) = viewModelScope.launch {
        val habit = habits.value.firstOrNull { it.id == habitId }
        val created = planner.setHabitDone(habitId, todayKey, done)
        if (created && habit != null) automation.fire("HABIT_COMPLETED", mapOf("habit" to habit.title))
    }

    // ---------- Islamic life ----------
    fun saveIslamicDay(log: IslamicDailyLogEntity) = viewModelScope.launch { life.saveIslamicDay(log) }
    fun addQuranBookmark(surah: String, ayah: Int, note: String) = viewModelScope.launch {
        if (!life.addQuranBookmark(surah, ayah, note)) _uiMessage.value = if (settings.value.language == "ar") "اكتب اسم السورة ورقم آية صحيح." else "Enter a surah name and a valid ayah number."
    }
    fun deleteQuranBookmark(id: Long) = viewModelScope.launch { life.deleteQuranBookmark(id) }
    fun incrementDhikr(dhikrId: String, delta: Int) = viewModelScope.launch { life.incrementDhikr(todayKey, dhikrId, delta) }
    fun resetDhikr(dhikrId: String) = viewModelScope.launch { life.resetDhikr(todayKey, dhikrId) }

    // ---------- Inbox & communications ----------
    fun markNotificationRead(id: Long) = viewModelScope.launch { inbox.markNotificationRead(id) }
    fun markAllNotificationsRead() = viewModelScope.launch { inbox.markAllNotificationsRead() }
    fun clearReadNotifications() = viewModelScope.launch { inbox.clearReadNotifications() }
    fun deleteNotification(id: Long) = viewModelScope.launch { inbox.deleteNotification(id) }

    fun captureCommunication(sender: String, source: String, body: String) {
        if (body.isBlank()) return
        viewModelScope.launch {
            inbox.captureCommunication(sender, source, body, settings.value.language == "ar")
        }
    }
    fun markCommunicationRead(id: Long) = viewModelScope.launch { inbox.markCommunicationRead(id) }
    fun deleteCommunication(id: Long) = viewModelScope.launch { inbox.deleteCommunication(id) }
    fun communicationToTask(id: Long) = viewModelScope.launch {
        val message = inbox.communication(id) ?: return@launch
        val arabic = settings.value.language == "ar"
        val title = (if (arabic) "متابعة: " else "Follow up: ") + message.summary.take(90)
        val description = "${message.sender}: ${message.body}"
        val taskId = planner.saveTask(TaskDraft(
            title = title,
            description = description.take(600),
            priority = if (message.priority == CommunicationAnalyzer.PRIORITY_HIGH) 2 else 1
        ))
        if (taskId != null) inbox.linkCommunicationToTask(id, taskId)
    }

    fun importSharedMessage(text: String, subject: String = "") {
        if (text.isBlank()) return
        viewModelScope.launch {
            inbox.captureCommunication(
                sender = subject.ifBlank { if (settings.value.language == "ar") "مشاركة من تطبيق آخر" else "Shared from another app" },
                source = "share",
                body = text,
                arabic = settings.value.language == "ar"
            )
            _sharedRoute.value = "communications"
        }
    }

    // ---------- Automations ----------
    fun addAutomationRule(name: String, triggerType: String, triggerValue: String, actionType: String, actionValue: String) {
        val arabic = settings.value.language == "ar"
        val error = if (AutomationValidation.validName(name) == null) {
            if (arabic) "اكتب اسمًا للقاعدة" else "Enter a rule name"
        } else AutomationValidation.validateValue(triggerType, triggerValue, actionType, actionValue, arabic)
        if (error != null) {
            _uiMessage.value = error
            return
        }
        viewModelScope.launch {
            automationDao.insertRule(AutomationRuleEntity(
                name = name.trim().take(80),
                triggerType = triggerType,
                triggerValue = triggerValue.trim(),
                actionType = actionType,
                actionValue = actionValue.trim()
            ))
        }
    }
    fun toggleAutomationRule(rule: AutomationRuleEntity) = viewModelScope.launch {
        automationDao.updateRule(rule.copy(enabled = !rule.enabled))
    }
    fun deleteAutomationRule(id: Long) = viewModelScope.launch { automationDao.deleteRule(id) }

    // ---------- Phone operator ----------
    fun executeOperator(type: String, target: String, detail: String) {
        viewModelScope.launch {
            val result = PhoneOperator.launch(appContext, type, target, detail)
            val arabic = settings.value.language == "ar"
            val description = when (type) {
                PhoneOperator.OPEN_APP -> (if (arabic) "فتح تطبيق: " else "Open app: ") + target
                PhoneOperator.WEB_SEARCH -> (if (arabic) "بحث ويب: " else "Web search: ") + target
                PhoneOperator.MAPS -> (if (arabic) "بحث خرائط: " else "Maps: ") + target
                PhoneOperator.DIAL -> (if (arabic) "فتح الاتصال: " else "Dial: ") + target
                PhoneOperator.SMS -> (if (arabic) "رسالة إلى: " else "SMS to: ") + target
                PhoneOperator.EMAIL -> (if (arabic) "بريد إلى: " else "Email to: ") + target
                else -> type
            }
            val success = result.isSuccess
            automationDao.insertOperatorLog(OperatorLogEntity(
                actionType = type, target = target.take(200), description = description, success = success
            ))
            _operatorMessage.value = if (success) {
                if (arabic) "تم فتح الإجراء: $description" else "Action launched: $description"
            } else {
                if (arabic) "تعذر تنفيذ الإجراء: ${result.exceptionOrNull()?.message.orEmpty()}" else "Could not launch action: ${result.exceptionOrNull()?.message.orEmpty()}"
            }
        }
    }

    // ---------- Gamified focus & Focus City ----------
    private fun refreshFocusSettings() {
        _focusSettings.value = FocusPrefs.readSettings(appContext)
    }

    private fun syncFocusStateFromDisk() {
        _activeSession.value = FocusSessionEngine.snapshot(appContext)
        val pending = FocusPrefs.readPendingCelebration(appContext)
        if (pending != null) {
            if (_celebration.value?.sessionKey != pending.sessionKey) _celebration.value = pending
        } else if (_celebration.value != null && FocusSessionEngine.snapshot(appContext) == null) {
            // The pending reward was dismissed elsewhere (or already consumed): mirror that in UI.
            _celebration.value = null
        }
    }

    /** Called by the focus UI ticker (about twice per second) and after state changes. */
    fun refreshFocusState() {
        syncFocusStateFromDisk()
        val settings = FocusPrefs.readSettings(appContext)
        if (settings != _focusSettings.value) _focusSettings.value = settings
    }

    /** Called when the app comes to the foreground: finalises any session that expired while away. */
    fun onAppForeground() {
        viewModelScope.launch {
            runCatching { FocusSessionEngine.reconcile(appContext) }
            syncFocusStateFromDisk()
        }
    }

    fun startFocusSession() {
        val current = _focusSettings.value
        val taskId = null
        val config = SessionConfig(
            plannedMinutes = current.durationMinutes,
            breakEnabled = current.breakEnabled,
            breakMinutes = current.breakMinutes,
            deepFocus = current.deepFocus,
            exitProtected = current.exitProtectionMode == ExitProtection.PASSWORD && current.hasPassword,
            taskId = taskId,
            arabic = settings.value.language == "ar"
        )
        val started = FocusSessionEngine.start(appContext, config)
        if (!started) {
            _uiMessage.value = if (settings.value.language == "ar") "توجد جلسة نشطة بالفعل" else "A session is already active"
        }
        syncFocusStateFromDisk()
    }

    fun startFocusSession(plannedMinutes: Int, breakEnabled: Boolean, breakMinutes: Int, deepFocus: Boolean, taskId: Long? = null) {
        val current = _focusSettings.value
        val config = SessionConfig(
            plannedMinutes = plannedMinutes,
            breakEnabled = breakEnabled,
            breakMinutes = breakMinutes,
            deepFocus = deepFocus,
            exitProtected = current.exitProtectionMode == ExitProtection.PASSWORD && current.hasPassword,
            taskId = taskId,
            arabic = settings.value.language == "ar"
        )
        val started = FocusSessionEngine.start(appContext, config)
        if (!started) {
            _uiMessage.value = if (settings.value.language == "ar") "توجد جلسة نشطة بالفعل" else "A session is already active"
        }
        syncFocusStateFromDisk()
    }

    fun pauseFocusSession() {
        FocusSessionEngine.pause(appContext)
        refreshFocusState()
    }

    fun resumeFocusSession() {
        FocusSessionEngine.resume(appContext)
        refreshFocusState()
    }

    fun endFocusSession() {
        val arabic = settings.value.language == "ar"
        viewModelScope.launch {
            val result = runCatching { FocusSessionEngine.endSession(appContext) }.getOrNull()
            if (result?.outcome == com.muslim.app.focus.EndOutcome.TOO_SHORT) {
                _uiMessage.value = if (arabic) {
                    "الجلسة أقصر من 5 دقائق، لم تُسجَّل ولم تُمنح مكافآت."
                } else {
                    "Session was shorter than 5 minutes — nothing was recorded and no rewards were given."
                }
            }
            refreshFocusState()
        }
    }

    fun dismissCelebration() {
        FocusPrefs.clearPendingCelebration(appContext)
        _celebration.value = null
    }

    fun openCityShopFromCelebration() {
        dismissCelebration()
        _requestCityShop.value = true
    }

    fun consumeCityShopRequest() { _requestCityShop.value = false }
    fun consumeCityEvent() { _cityEvent.value = null }

    fun cancelPlacement() { _placingItemId.value = null }

    fun setFocusDuration(minutes: Int) {
        FocusPrefs.setDuration(appContext, minutes)
        refreshFocusSettings()
    }

    fun setFocusBreakEnabled(enabled: Boolean) {
        FocusPrefs.setBreakEnabled(appContext, enabled)
        refreshFocusSettings()
    }

    fun setFocusBreakMinutes(minutes: Int) {
        FocusPrefs.setBreakMinutes(appContext, minutes)
        refreshFocusSettings()
    }

    fun setFocusDeepFocus(enabled: Boolean) {
        FocusPrefs.setDeepFocus(appContext, enabled)
        refreshFocusSettings()
    }

    fun setFocusExitProtection(mode: String) {
        val current = _focusSettings.value
        if (mode == ExitProtection.PASSWORD && !current.hasPassword) return
        FocusPrefs.setExitProtectionMode(appContext, mode)
        refreshFocusSettings()
    }

    fun setFocusExitPassword(password: String): Boolean {
        val ok = FocusPrefs.setExitPassword(appContext, password)
        refreshFocusSettings()
        return ok
    }

    fun clearFocusExitPassword() {
        FocusPrefs.clearExitPassword(appContext)
        refreshFocusSettings()
    }

    fun setFocusAllowedPackages(packages: Set<String>) {
        FocusPrefs.setAllowedPackages(appContext, packages)
        refreshFocusSettings()
    }

    fun setFocusReminders(enabled: Boolean) {
        FocusPrefs.setRemindersEnabled(appContext, enabled)
        refreshFocusSettings()
    }

    fun setFocusDailySummary(enabled: Boolean) {
        FocusPrefs.setDailySummaryEnabled(appContext, enabled)
        refreshFocusSettings()
    }

    fun markFocusOnboardingSeen() {
        FocusPrefs.setOnboardingSeen(appContext)
        refreshFocusSettings()
    }

    // ---------- Focus City actions ----------
    private fun errorText(result: CityActionResult): String? {
        val arabic = settings.value.language == "ar"
        val text = if (arabic) result.errorAr else result.errorEn
        return text ?: if (!result.ok) (if (arabic) "تعذر تنفيذ العملية" else "Could not complete that action") else null
    }

    private fun publishCityResult(result: CityActionResult) {
        val error = errorText(result)
        if (error != null) {
            _uiMessage.value = error
        } else if (result.unlockedAchievements.isNotEmpty() || result.cityLeveledUp || result.newStageUnlocked) {
            _cityEvent.value = result
        }
    }

    fun buyCityItem(itemId: String) {
        viewModelScope.launch {
            val result = focusRepository.buyItem(itemId)
            if (result.ok && result.newItemId != null) {
                _placingItemId.value = result.newItemId
                if (result.unlockedAchievements.isNotEmpty()) _cityEvent.value = result
            } else {
                publishCityResult(result)
            }
        }
    }

    fun beginPlacingItem(id: Long) { _placingItemId.value = id }

    fun placeCityItem(id: Long, x: Int, y: Int) {
        viewModelScope.launch {
            val result = focusRepository.placeItem(id, x, y)
            if (result.ok) {
                if (_placingItemId.value == id) _placingItemId.value = null
                publishCityResult(result)
            } else {
                publishCityResult(result)
            }
        }
    }

    fun storeCityItem(id: Long) {
        val arabic = settings.value.language == "ar"
        viewModelScope.launch {
            val result = focusRepository.storeItem(id)
            if (result.ok) {
                if (_placingItemId.value == id) _placingItemId.value = null
                _uiMessage.value = if (arabic) "تم نقل العنصر إلى المخزن" else "Item moved to storage"
            } else {
                publishCityResult(result)
            }
        }
    }

    fun rotateCityItem(id: Long) {
        viewModelScope.launch { publishCityResult(focusRepository.rotateItem(id)) }
    }

    fun upgradeCityItem(id: Long) {
        viewModelScope.launch { publishCityResult(focusRepository.upgradeItem(id)) }
    }

    // ---------- AI assistant ----------
    fun sendAssistantMessage(raw: String) {
        val text = raw.trim()
        if (text.isEmpty() || _assistantBusy.value) return
        val arabic = settings.value.language == "ar"
        viewModelScope.launch {
            _assistantBusy.value = true
            try {
                automationDao.insertAssistantMessage(AssistantMessageEntity(role = "user", content = text))
                val intent = LocalAssistant.parse(text, System.currentTimeMillis())
                if (intent !is AssistantIntent.Unknown) {
                    handleLocalIntent(intent, arabic)
                } else {
                    handleCloudOrFallback(text, arabic)
                }
            } catch (error: Exception) {
                appendAssistant("assistant", if (arabic) "حصل خطأ غير متوقع أثناء تنفيذ الطلب." else "Something went wrong while handling that request.")
            } finally {
                _assistantBusy.value = false
            }
        }
    }

    private suspend fun appendAssistant(role: String, content: String) {
        automationDao.insertAssistantMessage(AssistantMessageEntity(role = role, content = content))
    }

    private suspend fun handleLocalIntent(intent: AssistantIntent, arabic: Boolean) {
        val now = System.currentTimeMillis()
        when (intent) {
            is AssistantIntent.AddTask -> {
                val draft = TaskDraft(
                    title = intent.title,
                    dueDateTime = intent.dueAt?.let(PlannerValidation::formatDateTime).orEmpty(),
                    priority = intent.priority
                )
                val id = planner.saveTask(draft)
                if (id == null) {
                    appendAssistant("assistant", if (arabic) "تعذر إنشاء المهمة. جرّب صياغة أوضح." else "Could not create the task. Try a clearer title.")
                } else {
                    lastTaskId = id
                    val dueText = intent.dueAt?.let {
                        (if (arabic) " — الموعد: " else " — due: ") + PlannerValidation.formatDateTime(it)
                    } ?: ""
                    appendAssistant("assistant", if (arabic) "تمام ✅ ضفت مهمة «${intent.title}»$dueText." else "Done ✅ Added task \"${intent.title}\"$dueText.")
                }
            }
            is AssistantIntent.AddProject -> {
                val id = planner.saveProject(ProjectDraft(title = intent.title))
                if (id == null) {
                    appendAssistant("assistant", if (arabic) "تعذر إنشاء المشروع." else "Could not create the project.")
                } else {
                    automation.fire("PROJECT_CREATED", mapOf("project" to intent.title))
                    appendAssistant("assistant", if (arabic) "اتعمل المشروع «${intent.title}» ✅ تقدر تضيف له مهام من المخطط." else "Project \"${intent.title}\" created ✅ You can add tasks to it from Planner.")
                }
            }
            is AssistantIntent.AddEvent -> {
                val draft = EventDraft(title = intent.title, dateTime = PlannerValidation.formatDateTime(intent.startsAt))
                val id = planner.saveEvent(draft)
                if (id == null) {
                    appendAssistant("assistant", if (arabic) "تعذر إنشاء الموعد." else "Could not create the event.")
                } else {
                    appendAssistant("assistant", if (arabic) "اتسجل الموعد «${intent.title}» في ${PlannerValidation.formatDateTime(intent.startsAt)} ✅" else "Event \"${intent.title}\" saved for ${PlannerValidation.formatDateTime(intent.startsAt)} ✅")
                }
            }
            is AssistantIntent.AddNote -> {
                val id = planner.saveNote(NoteDraft(title = intent.title, content = intent.content))
                if (id == null) appendAssistant("assistant", if (arabic) "تعذر حفظ الملاحظة." else "Could not save the note.")
                else appendAssistant("assistant", if (arabic) "حفظت الملاحظة «${intent.title}» ✅" else "Saved note \"${intent.title}\" ✅")
            }
            is AssistantIntent.CompleteTask -> {
                val open = tasks.value.filter { !it.isCompleted }
                val task = AssistantTaskMatcher.findBest(open, intent.query, lastTaskId)
                if (task == null) {
                    val hint = if (intent.query == null) {
                        if (arabic) "قولي اسم المهمة اللي خلصتها، أو افتح المخطط وحددها." else "Tell me which task you finished, or mark it in Planner."
                    } else {
                        if (arabic) "مفيش مهمة مفتوحة بالاسم «${intent.query}». جرّب اسم أقرب للمهمة." else "No open task matches \"${intent.query}\". Try a closer title."
                    }
                    appendAssistant("assistant", hint)
                } else {
                    val completed = planner.toggleTask(task)
                    lastTaskId = task.id
                    if (completed) {
                        automation.fire("TASK_COMPLETED", mapOf("task" to task.title))
                        appendAssistant("assistant", if (arabic) "تمام ✅ علّمت «${task.title}» كمكتملة." else "Done ✅ Marked \"${task.title}\" as completed.")
                    } else {
                        appendAssistant("assistant", if (arabic) "المهمة «${task.title}» كانت مفتوحة تاني؟ راجع المخطط." else "Task \"${task.title}\" state changed. Check Planner.")
                    }
                }
            }
            is AssistantIntent.DeleteTask -> {
                val candidates = tasks.value.filter { !it.isArchived }
                val task = AssistantTaskMatcher.findBest(candidates, intent.query, lastTaskId)
                if (task == null) {
                    appendAssistant("assistant", if (arabic) "مش لاقي المهمة المطلوبة. اكتب عنوانها بشكل أوضح." else "I couldn't find that task. Try a clearer title.")
                } else {
                    _pendingAction.value = PendingAssistantAction(
                        action = ProposedAction("delete_task", mapOf("query" to task.title)), taskId = task.id, taskTitle = task.title
                    )
                    appendAssistant("assistant", if (arabic) "هحذف المهمة «${task.title}». الحذف نهائي — أكد أو الغِ من الأزرار تحت." else "I'll delete the task \"${task.title}\". This is permanent — confirm or cancel below.")
                }
            }
            is AssistantIntent.TopPriorities -> {
                val focus = topTasks(intent.dayStart, intent.dayEnd, intent.count, now)
                if (focus.isEmpty()) {
                    appendAssistant("assistant", if (arabic) "مفيش مهام مفتوحة مطابقة حاليًا. ضيف مهامك الأول وأنا أرتبها لك." else "No matching open tasks right now. Add some tasks and I'll rank them for you.")
                } else {
                    val lines = focus.mapIndexed { index, task ->
                        val meta = taskMeta(task, now, arabic)
                        "${index + 1}. ${task.title}$meta"
                    }.joinToString("\n")
                    appendAssistant("assistant", (if (arabic) "أهم ${focus.size} حاجات دلوقتي:\n" else "Your top ${focus.size} priorities now:\n") + lines)
                }
            }
            is AssistantIntent.PlanDay -> {
                val open = tasks.value.filter { !it.isCompleted && !it.isArchived }
                val inDay = open.filter { task ->
                    val due = task.dueAt
                    (due != null && due >= intent.dayStart && due < intent.dayEnd) ||
                        (due != null && due < intent.dayStart && intent.dayOffset == 0) ||
                        (due == null && task.priority == 2)
                }.sortedByDescending { urgency(it, now) }.take(5)
                val fixedEvents = events.value.flatMap { event ->
                    PlannerValidation.occurrencesBetween(event, intent.dayStart, intent.dayEnd).map { event to it }
                }.sortedBy { it.second }.take(4)
                val calendar = Calendar.getInstance().apply { timeInMillis = intent.dayStart }
                val label = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(intent.dayStart))
                val lines = mutableListOf<String>()
                fixedEvents.forEach { (event, at) ->
                    lines.add("• ${SimpleDateFormat("HH:mm", Locale.US).format(Date(at))} — ${event.title}")
                }
                var cursor = Calendar.getInstance().apply {
                    timeInMillis = maxOf(intent.dayStart + 9 * 3_600_000L, if (intent.dayOffset == 0) now + 30 * 60_000L else 0L)
                    set(Calendar.MINUTE, ((get(Calendar.MINUTE) + 14) / 15) * 15)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                inDay.forEachIndexed { index, task ->
                    val start = cursor.timeInMillis
                    val end = start + 45 * 60_000L
                    lines.add("${index + 1}. ${SimpleDateFormat("HH:mm", Locale.US).format(Date(start))}–${SimpleDateFormat("HH:mm", Locale.US).format(Date(end))} — ${task.title}")
                    cursor = (cursor.clone() as Calendar).apply { timeInMillis = end + 10 * 60_000L }
                }
                if (lines.isEmpty()) {
                    appendAssistant("assistant", if (arabic) "يوم $label فاضي من المهام والمواعيد. لو تحب، ضيف مهمة أو موعد وأنا أرتّبهم." else "$label has no scheduled tasks or events yet. Add a task or event and I'll organize it.")
                } else {
                    appendAssistant("assistant", (if (arabic) "خطة مقترحة ليوم $label (تقدر تعدّلها):\n" else "Suggested plan for $label (adjust as you like):\n") + lines.joinToString("\n"))
                }
            }
            is AssistantIntent.WeeklyReview -> {
                val calendar = Calendar.getInstance().apply {
                    val offset = (get(Calendar.DAY_OF_WEEK) + 5) % 7
                    add(Calendar.DAY_OF_YEAR, -offset)
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }
                val weekStart = calendar.timeInMillis
                val open = tasks.value.filter { !it.isCompleted }
                val completed = tasks.value.count { it.isCompleted }
                val habitDone = allCheckIns.value.count { it.dateKey >= weekStartKey && it.dateKey <= todayKey }
                val focusMin = focusSessions.value.filter { it.completedAt >= weekStart }.sumOf { it.durationMinutes }
                val prayers = weeklyIslamicDays.value.sumOf { day ->
                    listOf(day.fajr, day.dhuhr, day.asr, day.maghrib, day.isha).count { it }
                }
                val pages = weeklyIslamicDays.value.sumOf { it.quranPages }
                val overdue = open.count { it.dueAt != null && it.dueAt < now }
                appendAssistant("assistant", if (arabic) {
                    "مراجعة الأسبوع:\n• المهام: $completed مكتملة و${open.size} مفتوحة (منها $overdue متأخرة)\n• العادات: $habitDone تسجيل هذا الأسبوع\n• التركيز: $focusMin دقيقة\n• الصلوات المسجلة: $prayers / ${weeklyDaysElapsed * 5}\n• ورد القرآن: $pages صفحة\nخطوة الأسبوع الجاي: اختار أهم 3 مهام وابدأ بالأصعب بدري."
                } else {
                    "Weekly review:\n• Tasks: $completed completed, ${open.size} open ($overdue overdue)\n• Habits: $habitDone check-ins this week\n• Focus: $focusMin minutes\n• Prayers logged: $prayers / ${weeklyDaysElapsed * 5}\n• Quran: $pages pages\nNext week's step: pick your top 3 tasks and start with the hardest one early."
                })
            }
            is AssistantIntent.OverdueTasks -> {
                val overdue = tasks.value.filter { !it.isCompleted && it.dueAt != null && it.dueAt < now }.sortedBy { it.dueAt }
                if (overdue.isEmpty()) appendAssistant("assistant", if (arabic) "مفيش مهام متأخرة حاليًا 👌" else "No overdue tasks right now 👌")
                else {
                    val lines = overdue.take(8).joinToString("\n") { "• ${it.title} — ${PlannerValidation.formatDateTime(it.dueAt!!)}" }
                    appendAssistant("assistant", (if (arabic) "عندك ${overdue.size} مهمة متأخرة:\n" else "You have ${overdue.size} overdue tasks:\n") + lines)
                }
            }
            is AssistantIntent.SearchNotes -> {
                val needle = LocalAssistant.normalize(intent.query).lowercase(Locale.ROOT)
                val results = notes.value.filter {
                    !it.title.startsWith("[DAILY REVIEW]") && !it.title.startsWith("[WEEKLY REVIEW]") &&
                        (LocalAssistant.normalize(it.title).lowercase(Locale.ROOT).contains(needle) ||
                            LocalAssistant.normalize(it.content).lowercase(Locale.ROOT).contains(needle))
                }.take(5)
                if (results.isEmpty()) appendAssistant("assistant", if (arabic) "مفيش ملاحظات فيها «${intent.query}»." else "No notes match \"${intent.query}\".")
                else appendAssistant("assistant", (if (arabic) "لقيت ${results.size} ملاحظة:\n" else "Found ${results.size} notes:\n") + results.joinToString("\n") { "• ${it.title} — ${it.content.replace('\n', ' ').take(80)}" })
            }
            is AssistantIntent.DailySummary -> {
                val open = tasks.value.filter { !it.isCompleted }
                val startToday = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
                val endToday = startToday + 24 * 3_600_000L
                val dueToday = open.count { it.dueAt != null && it.dueAt >= startToday && it.dueAt < endToday }
                val overdue = open.count { it.dueAt != null && it.dueAt < now }
                val habitsDone = todayCheckIns.value.size
                val nextEvent = events.value.flatMap { event -> PlannerValidation.occurrencesBetween(event, now, endToday).map { event to it } }.minByOrNull { it.second }
                val prayers = islamicToday.value?.let { listOf(it.fajr, it.dhuhr, it.asr, it.maghrib, it.isha).count { p -> p } } ?: 0
                val eventLine = nextEvent?.let { (event, at) ->
                    if (arabic) "\n• أقرب موعد: ${event.title} الساعة ${SimpleDateFormat("HH:mm", Locale.US).format(Date(at))}"
                    else "\n• Next event: ${event.title} at ${SimpleDateFormat("HH:mm", Locale.US).format(Date(at))}"
                }.orEmpty()
                appendAssistant("assistant", if (arabic) {
                    "ملخص يومك:\n• مهام مفتوحة: ${open.size} (مستحقة النهارده: $dueToday، متأخرة: $overdue)\n• عادات تمت النهارده: $habitsDone / ${habits.value.size}\n• الصلوات المسجلة: $prayers / 5$eventLine"
                } else {
                    "Your day:\n• Open tasks: ${open.size} (due today: $dueToday, overdue: $overdue)\n• Habits done today: $habitsDone / ${habits.value.size}\n• Prayers logged: $prayers / 5$eventLine"
                })
            }
            AssistantIntent.Help -> appendAssistant("assistant", helpText(arabic))
            AssistantIntent.Unknown -> handleCloudOrFallback("", arabic)
        }
    }

    private suspend fun handleCloudOrFallback(text: String, arabic: Boolean) {
        val settingsNow = settings.value
        val config = AiConfig(
            baseUrl = settingsNow.aiBaseUrl,
            model = settingsNow.aiModel,
            apiKey = SecureSecretStore.read(appContext),
            enabled = settingsNow.aiEnabled
        )
        if (!config.isUsable) {
            appendAssistant("assistant", offlineHelp(text, arabic))
            return
        }
        val contextSummary = CloudAssistant.buildContext(
            System.currentTimeMillis(), tasks.value, projects.value, notes.value, events.value, habits.value
        )
        val history = assistantMessages.value.takeLast(12).map { AiMessage(it.role, it.content) }
        val result = CloudAssistant.complete(config, CloudAssistant.buildSystemPrompt(arabic, contextSummary), history, arabic)
        result.onSuccess { content ->
            val parsed = CloudAssistant.parseReply(content, arabic)
            val action = parsed.action
            if (action == null) {
                appendAssistant("assistant", parsed.reply)
            } else if (action.type == "delete_task") {
                val query = action.args["query"].orEmpty()
                val task = AssistantTaskMatcher.findBest(tasks.value.filter { !it.isArchived }, query, lastTaskId)
                if (task == null) {
                    appendAssistant("assistant", parsed.reply + "\n" + (if (arabic) "مش لاقي المهمة المطلوبة للحذف." else "I couldn't find that task to delete."))
                } else {
                    _pendingAction.value = PendingAssistantAction(action, task.id, task.title)
                    appendAssistant("assistant", parsed.reply + "\n" + (if (arabic) "أكد حذف «${task.title}» من الأزرار تحت." else "Confirm deleting \"${task.title}\" below."))
                }
            } else {
                val outcome = executeProposedAction(action, arabic)
                appendAssistant("assistant", parsed.reply + "\n" + outcome)
            }
        }.onFailure { error ->
            appendAssistant("assistant", (error.message ?: "AI error") + "\n\n" + offlineHelp(text, arabic))
        }
    }

    private suspend fun executeProposedAction(action: ProposedAction, arabic: Boolean): String {
        return when (action.type) {
            "create_task" -> {
                val draft = CloudAssistant.taskDraft(action)
                val id = if (draft != null) planner.saveTask(draft) else null
                if (draft != null && id != null) {
                    lastTaskId = id
                    if (arabic) "تم إنشاء المهمة «${draft.title}» ✅" else "Task \"${draft.title}\" created ✅"
                } else if (arabic) "تعذر إنشاء المهمة." else "Could not create the task."
            }
            "complete_task" -> {
                val query = action.args["query"].orEmpty()
                val task = AssistantTaskMatcher.findBest(tasks.value.filter { !it.isCompleted }, query, lastTaskId)
                if (task == null) {
                    if (arabic) "مفيش مهمة مفتوحة مطابقة لـ «$query»." else "No open task matches \"$query\"."
                } else {
                    val completed = planner.toggleTask(task)
                    lastTaskId = task.id
                    if (completed) automation.fire("TASK_COMPLETED", mapOf("task" to task.title))
                    if (arabic) "تم إكمال «${task.title}» ✅" else "Marked \"${task.title}\" completed ✅"
                }
            }
            "create_project" -> {
                val draft = CloudAssistant.projectDraft(action)
                val id = if (draft != null) planner.saveProject(draft) else null
                if (draft != null && id != null) {
                    automation.fire("PROJECT_CREATED", mapOf("project" to draft.title.trim()))
                    if (arabic) "تم إنشاء المشروع «${draft.title}» ✅" else "Project \"${draft.title}\" created ✅"
                } else if (arabic) "تعذر إنشاء المشروع." else "Could not create the project."
            }
            "create_event" -> {
                val draft = CloudAssistant.eventDraft(action)
                val id = if (draft != null) planner.saveEvent(draft) else null
                if (draft != null && id != null) (if (arabic) "تم حفظ الموعد «${draft.title}» ✅" else "Event \"${draft.title}\" saved ✅")
                else (if (arabic) "تعذر حفظ الموعد: التاريخ غير صالح." else "Could not save the event: invalid date.")
            }
            "create_note" -> {
                val draft = CloudAssistant.noteDraft(action)
                val id = if (draft != null) planner.saveNote(draft) else null
                if (draft != null && id != null) (if (arabic) "تم حفظ الملاحظة «${draft.title}» ✅" else "Note \"${draft.title}\" saved ✅")
                else (if (arabic) "تعذر حفظ الملاحظة." else "Could not save the note.")
            }
            else -> if (arabic) "إجراء غير مدعوم." else "Unsupported action."
        }
    }

    fun confirmPendingAction() {
        val pending = _pendingAction.value ?: return
        _pendingAction.value = null
        val arabic = settings.value.language == "ar"
        viewModelScope.launch {
            val taskId = pending.taskId
            if (taskId == null) {
                appendAssistant("assistant", if (arabic) "الإجراء ملغي." else "Action cancelled.")
                return@launch
            }
            planner.deleteTask(taskId)
            if (lastTaskId == taskId) lastTaskId = null
            appendAssistant("assistant", if (arabic) "تم حذف المهمة «${pending.taskTitle}»." else "Task \"${pending.taskTitle}\" deleted.")
        }
    }

    fun cancelPendingAction() {
        if (_pendingAction.value == null) return
        _pendingAction.value = null
        val arabic = settings.value.language == "ar"
        viewModelScope.launch { appendAssistant("assistant", if (arabic) "تمام، لغيت الحذف." else "Okay, deletion cancelled.") }
    }

    fun clearAssistant() {
        viewModelScope.launch {
            _pendingAction.value = null
            lastTaskId = null
            automationDao.clearAssistantMessages()
        }
    }

    fun saveAiConfig(baseUrl: String, model: String, newKey: String?, enabled: Boolean, clearKey: Boolean = false) {
        viewModelScope.launch {
            preferences.setAiBaseUrl(baseUrl.trim())
            preferences.setAiModel(model.trim())
            preferences.setAiEnabled(enabled)
            if (clearKey) {
                SecureSecretStore.save(appContext, "")
            } else if (newKey != null && newKey.isNotBlank()) {
                SecureSecretStore.save(appContext, newKey.trim())
            }
            _aiKeyConfigured.value = SecureSecretStore.hasSecret(appContext)
        }
    }

    private fun helpText(arabic: Boolean): String = if (arabic) {
        "أقدر أساعدك محليًا من غير إنترنت في:\n• «ضيف مهمة مذاكرة الفيزياء الساعة 5»\n• «خلصت مهمة مذاكرة الفيزياء»\n• «إيه أهم 3 حاجات لازم أعملها النهارده؟»\n• «نظملي يومي بكرة»\n• «راجع معايا إنجاز الأسبوع»\n• «اعمل مشروع جديد لتنظيم المذاكرة»\n• «اكتب ملاحظة: فكرة جديدة»\n• «دور على ملاحظات عن الفيزياء»\n• «المهام المتأخرة»\nوللأسئلة المفتوحة، فعّل مساعد الذكاء الاصطناعي من الإعدادات."
    } else {
        "Offline I can handle:\n• \"Add task study physics at 5\"\n• \"Complete task study physics\"\n• \"What are my top 3 priorities today?\"\n• \"Plan my day tomorrow\"\n• \"Weekly review\"\n• \"Create project study plan\"\n• \"Add note: new idea\"\n• \"Search notes for physics\"\n• \"Overdue tasks\"\nFor open-ended questions, enable the cloud AI assistant in Settings."
    }

    private fun offlineHelp(text: String, arabic: Boolean): String {
        val prefix = if (text.isBlank()) "" else if (arabic) "مش فاهم الطلب ده محليًا." else "I couldn't match that locally."
        return prefix + (if (prefix.isEmpty()) "" else "\n\n") + helpText(arabic)
    }

    private fun urgency(task: TaskEntity, now: Long): Int {
        val startToday = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val endToday = startToday + 24 * 3_600_000L
        val base = when {
            task.dueAt != null && task.dueAt < now -> 400
            task.dueAt != null && task.dueAt < endToday -> 300
            task.dueAt != null -> 200
            else -> 100
        }
        return base + task.priority * 20
    }

    private fun topTasks(dayStart: Long?, dayEnd: Long?, count: Int, now: Long): List<TaskEntity> {
        var open = tasks.value.filter { !it.isCompleted && !it.isArchived }
        if (dayStart != null && dayEnd != null) {
            open = open.filter { task ->
                task.dueAt == null || task.dueAt < dayEnd
            }
        }
        return open.sortedWith(
            compareByDescending<TaskEntity> { urgency(it, now) }
                .thenBy { it.dueAt ?: Long.MAX_VALUE }
                .thenBy { it.createdAt }
        ).take(count)
    }

    private fun taskMeta(task: TaskEntity, now: Long, arabic: Boolean): String {
        val bits = mutableListOf<String>()
        when {
            task.dueAt != null && task.dueAt < now -> bits.add(if (arabic) "متأخرة" else "overdue")
            task.dueAt != null -> bits.add(PlannerValidation.formatDateTime(task.dueAt))
        }
        if (task.priority == 2) bits.add(if (arabic) "أولوية عالية" else "high priority")
        else if (task.priority == 0) bits.add(if (arabic) "أولوية منخفضة" else "low priority")
        return if (bits.isEmpty()) "" else " (${bits.joinToString(" · ")})"
    }
}

class MuslimViewModelFactory(
    private val context: Context,
    private val dashboardRepository: DashboardRepository,
    private val planner: PlannerRepository,
    private val life: LifeRepository,
    private val inbox: InboxRepository,
    private val preferences: UserPreferences,
    private val automationDao: AutomationDao,
    private val focusRepository: FocusRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(MuslimViewModel::class.java))
        return MuslimViewModel(context, dashboardRepository, planner, life, inbox, preferences, automationDao, focusRepository) as T
    }
}
