package com.muslim.app.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.muslim.app.data.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Calendar
import java.util.Locale

private enum class PlannerTab { TASKS,PROJECTS,NOTES,CALENDAR,HABITS,REVIEWS }
private fun dateTimeText(value:Long):String = SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US).format(Date(value))
private fun habitStreak(checkIns:List<HabitCheckInEntity>,habitId:Long):Int {
 val dates=checkIns.asSequence().filter { it.habitId==habitId }.map { it.dateKey }.toSet()
 val cursor=Calendar.getInstance()
 val today=SimpleDateFormat("yyyy-MM-dd",Locale.US).format(cursor.time)
 if(today !in dates) cursor.add(Calendar.DAY_OF_YEAR,-1)
 var streak=0
 while(SimpleDateFormat("yyyy-MM-dd",Locale.US).format(cursor.time) in dates && streak<3660) {
  streak++
  cursor.add(Calendar.DAY_OF_YEAR,-1)
 }
 return streak
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
 arabic:Boolean,tasks:List<TaskEntity>,projects:List<ProjectEntity>,notes:List<NoteEntity>,events:List<PlannerEventEntity>,habits:List<HabitEntity>,allCheckIns:List<HabitCheckInEntity>,checkIns:List<HabitCheckInEntity>,weeklyCheckIns:List<HabitCheckInEntity>,
 onSaveTask:(Long,String,String,Int,String,Long?)->Unit,onToggleTask:(TaskEntity)->Unit,onDeleteTask:(Long)->Unit,
 onSaveProject:(Long,String,String)->Unit,onDeleteProject:(Long)->Unit,onSaveNote:(Long,String,String)->Unit,onDeleteNote:(Long)->Unit,
 onSaveEvent:(Long,String,String,String)->Unit,onDeleteEvent:(Long)->Unit,onAddHabit:(String,Int)->Unit,onDeleteHabit:(Long)->Unit,onHabitDone:(Long,Boolean)->Unit
) {
 var tab by remember { mutableStateOf(PlannerTab.TASKS) }
 var showAdd by remember { mutableStateOf(false) }
 var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
 var editingProject by remember { mutableStateOf<ProjectEntity?>(null) }
 var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
 var editingEvent by remember { mutableStateOf<PlannerEventEntity?>(null) }
 var noteQuery by remember { mutableStateOf("") }
 var calendarRange by remember { mutableStateOf("WEEK") }
 var reviewMode by remember { mutableStateOf("DAY") }
 var reviewWins by remember { mutableStateOf("") }
 var reviewLessons by remember { mutableStateOf("") }
 var reviewNext by remember { mutableStateOf("") }
 val reviewDate=SimpleDateFormat("yyyy-MM-dd",Locale.US).format(if(reviewMode=="DAY") Date() else Calendar.getInstance().apply { val offset=(get(Calendar.DAY_OF_WEEK)+5)%7; add(Calendar.DAY_OF_YEAR,-offset) }.time)
 val reviewPrefix=if(reviewMode=="DAY") "[DAILY REVIEW] " else "[WEEKLY REVIEW] "
 val reviewTitle=reviewPrefix+reviewDate
 Column(Modifier.fillMaxSize().padding(horizontal=16.dp,vertical=12.dp)) {
  Row(verticalAlignment=Alignment.CenterVertically) {
   Column(Modifier.weight(1f)) {
    Text(if(arabic)"مساحة الإنجاز" else "Productivity space",style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.primary)
    Text(if(arabic)"خطط يومك ونفّذ أولوياتك" else "Plan your day and move priorities forward",style=MaterialTheme.typography.headlineSmall)
   }
   FilledTonalIconButton(enabled=tab!=PlannerTab.REVIEWS,onClick={showAdd=true}){Icon(Icons.Default.Add,contentDescription=if(arabic)"إضافة" else "Add")}
  }
  ScrollableTabRow(selectedTabIndex=tab.ordinal,edgePadding=0.dp) {
   PlannerTab.values().forEach { item -> Tab(selected=tab==item,onClick={tab=item},text={Text(when(item){
    PlannerTab.TASKS->if(arabic)"المهام" else "Tasks"
    PlannerTab.PROJECTS->if(arabic)"المشروعات" else "Projects"
    PlannerTab.NOTES->if(arabic)"ملاحظات" else "Notes"
    PlannerTab.CALENDAR->if(arabic)"التقويم" else "Calendar"
    PlannerTab.HABITS->if(arabic)"العادات" else "Habits"
    PlannerTab.REVIEWS->if(arabic)"المراجعة" else "Reviews"
   })}) }
  }
  Spacer(Modifier.height(12.dp))
  when(tab) {
   PlannerTab.TASKS -> LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
    item { SummaryCard(if(arabic)"المهام المفتوحة" else "Open tasks","${tasks.count{!it.isCompleted}} / ${tasks.size}") }
    items(tasks,key={it.id}) { task -> Card(Modifier.fillMaxWidth()) {
     Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
      Checkbox(checked=task.isCompleted,onCheckedChange={onToggleTask(task)})
      Column(Modifier.weight(1f)) {
       Text(task.title,style=MaterialTheme.typography.titleMedium)
       task.projectId?.let { pid -> projects.firstOrNull{it.id==pid}?.let { Text("📁 "+it.title,style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.secondary) } }
       if(task.description.isNotBlank()) Text(task.description,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
       Text((if(task.priority==2)if(arabic)"أولوية عالية" else "High priority" else if(task.priority==0)if(arabic)"أولوية منخفضة" else "Low priority" else if(arabic)"أولوية عادية" else "Normal priority") + (task.dueAt?.let{" · "+dateTimeText(it)} ?: ""),style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
      }
      IconButton(onClick={editingTask=task}){Icon(Icons.Default.Edit,contentDescription=if(arabic)"تعديل" else "Edit")}
      IconButton(onClick={onDeleteTask(task.id)}){Icon(Icons.Default.Delete,contentDescription=if(arabic)"حذف" else "Delete")}
     }
    } }
    if(tasks.isEmpty()) item { EmptyState(if(arabic)"مفيش مهام لسه" else "No tasks yet",if(arabic)"اضغط + وأضف أول مهمة." else "Tap + to add your first task.") }
   }
   PlannerTab.PROJECTS -> LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
    items(projects,key={it.id}) { p -> Card(Modifier.fillMaxWidth()){Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){
     Column(Modifier.weight(1f)){
      val linked=tasks.filter{it.projectId==p.id};val done=linked.count{it.isCompleted};val progress=if(linked.isEmpty())0f else done.toFloat()/linked.size
      Text(p.title,style=MaterialTheme.typography.titleMedium)
      if(p.description.isNotBlank())Text(p.description,color=MaterialTheme.colorScheme.onSurfaceVariant)
      Text(if(arabic)"$done من ${linked.size} مهمة مكتملة" else "$done of ${linked.size} tasks completed",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
      LinearProgressIndicator(progress={progress},modifier=Modifier.fillMaxWidth().padding(top=5.dp))
     }
     IconButton(onClick={editingProject=p}){Icon(Icons.Default.Edit,contentDescription=if(arabic)"تعديل" else "Edit")}
     IconButton(onClick={onDeleteProject(p.id)}){Icon(Icons.Default.Delete,contentDescription=null)}
    }} }
    if(projects.isEmpty()) item { EmptyState(if(arabic)"ابدأ مشروعك الأول" else "Start your first project",if(arabic)"قسّم أهدافك الكبيرة لمشروعات واضحة." else "Turn a bigger goal into a project.") }
   }
   PlannerTab.NOTES -> LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
    item { OutlinedTextField(value=noteQuery,onValueChange={noteQuery=it},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text(if(arabic)"ابحث في الملاحظات" else "Search notes")}) }
    items(notes.filter { !it.title.startsWith("[DAILY REVIEW] ") && !it.title.startsWith("[WEEKLY REVIEW] ") && (noteQuery.isBlank() || it.title.contains(noteQuery,true) || it.content.contains(noteQuery,true)) },key={it.id}) { n -> Card(Modifier.fillMaxWidth()){Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){
     Column(Modifier.weight(1f)){Text(n.title,style=MaterialTheme.typography.titleMedium);Text(n.content,maxLines=4,color=MaterialTheme.colorScheme.onSurfaceVariant)}
     IconButton(onClick={editingNote=n}){Icon(Icons.Default.Edit,contentDescription=if(arabic)"تعديل" else "Edit")}
     IconButton(onClick={onDeleteNote(n.id)}){Icon(Icons.Default.Delete,contentDescription=null)}
    }} }
    if(notes.isEmpty()) item { EmptyState(if(arabic)"احفظ أفكارك هنا" else "Keep your thoughts here",if(arabic)"ملاحظاتك هتفضل محفوظة على الجهاز." else "Your notes stay saved on this device.") }
   }
   PlannerTab.CALENDAR -> {
    val start=Calendar.getInstance().apply {
     set(Calendar.HOUR_OF_DAY,0);set(Calendar.MINUTE,0);set(Calendar.SECOND,0);set(Calendar.MILLISECOND,0)
     when(calendarRange) {
      "DAY" -> Unit
      "WEEK" -> { val offset=(get(Calendar.DAY_OF_WEEK)+5)%7; add(Calendar.DAY_OF_YEAR,-offset) }
      else -> { set(Calendar.DAY_OF_MONTH,1) }
     }
    }
    val finish=(start.clone() as Calendar).apply { when(calendarRange) { "DAY"->add(Calendar.DAY_OF_YEAR,1); "WEEK"->add(Calendar.DAY_OF_YEAR,7); else->add(Calendar.MONTH,1) } }
    val visibleEvents=events.filter { it.startsAt>=start.timeInMillis && it.startsAt<finish.timeInMillis }
    LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
     item {
      Row(horizontalArrangement=Arrangement.spacedBy(6.dp),modifier=Modifier.fillMaxWidth()) {
       FilterChip(selected=calendarRange=="DAY",onClick={calendarRange="DAY"},label={Text(if(arabic)"اليوم" else "Day")})
       FilterChip(selected=calendarRange=="WEEK",onClick={calendarRange="WEEK"},label={Text(if(arabic)"الأسبوع" else "Week")})
       FilterChip(selected=calendarRange=="MONTH",onClick={calendarRange="MONTH"},label={Text(if(arabic)"الشهر" else "Month")})
      }
     }
     item { SummaryCard(if(arabic)"المواعيد في الفترة" else "Events in this period",visibleEvents.size.toString()) }
     items(visibleEvents,key={it.id}) { e -> Card(Modifier.fillMaxWidth()){Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){
      Column(Modifier.weight(1f)){Text(e.title,style=MaterialTheme.typography.titleMedium);Text(dateTimeText(e.startsAt),color=MaterialTheme.colorScheme.primary);if(e.description.isNotBlank())Text(e.description,color=MaterialTheme.colorScheme.onSurfaceVariant)}
      IconButton(onClick={editingEvent=e}){Icon(Icons.Default.Edit,contentDescription=if(arabic)"تعديل" else "Edit")}
      IconButton(onClick={onDeleteEvent(e.id)}){Icon(Icons.Default.Delete,contentDescription=null)}
     }} }
     if(visibleEvents.isEmpty()) item { EmptyState(if(arabic)"مفيش مواعيد في الفترة دي" else "No events in this period",if(arabic)"غيّر الفترة أو أضف موعدًا جديدًا." else "Change the range or add a new event.") }
    }
   }
   PlannerTab.REVIEWS -> {
    val existingReview=notes.firstOrNull { it.title==reviewTitle }
    LaunchedEffect(reviewTitle,existingReview?.updatedAt) {
     val sections=existingReview?.content?.split("\n\n").orEmpty()
     reviewWins=sections.getOrNull(0)?.substringAfter(":\n","") ?: ""
     reviewLessons=sections.getOrNull(1)?.substringAfter(":\n","") ?: ""
     reviewNext=sections.getOrNull(2)?.substringAfter(":\n","") ?: ""
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)) {
     Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
      FilterChip(selected=reviewMode=="DAY",onClick={reviewMode="DAY";reviewWins="";reviewLessons="";reviewNext=""},label={Text(if(arabic)"يومية" else "Daily")})
      FilterChip(selected=reviewMode=="WEEK",onClick={reviewMode="WEEK";reviewWins="";reviewLessons="";reviewNext=""},label={Text(if(arabic)"أسبوعية" else "Weekly")})
     }
     Text(if(arabic)"راجع بهدوء، من غير جلد ذات. الهدف إنك تتعلم وتحسّن الخطوة الجاية." else "Review honestly, without self-judgment. Learn and improve the next step.",style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
     OutlinedTextField(value=reviewWins,onValueChange={reviewWins=it},modifier=Modifier.fillMaxWidth(),label={Text(if(arabic)"إيه اللي أنجزته؟" else "What went well?")},minLines=2)
     OutlinedTextField(value=reviewLessons,onValueChange={reviewLessons=it},modifier=Modifier.fillMaxWidth(),label={Text(if(arabic)"إيه اللي محتاج يتحسّن؟" else "What could improve?")},minLines=2)
     OutlinedTextField(value=reviewNext,onValueChange={reviewNext=it},modifier=Modifier.fillMaxWidth(),label={Text(if(arabic)"أهم خطوة جاية" else "Most important next step")},minLines=2)
     Button(enabled=reviewWins.isNotBlank() || reviewLessons.isNotBlank() || reviewNext.isNotBlank(),onClick={
      val body=(if(arabic)"الإنجازات:\n" else "Wins:\n")+reviewWins.trim()+"\n\n"+(if(arabic)"التحسين:\n" else "Improvements:\n")+reviewLessons.trim()+"\n\n"+(if(arabic)"الخطوة القادمة:\n" else "Next step:\n")+reviewNext.trim()
      onSaveNote(existingReview?.id?:0L,reviewTitle,body)
     },modifier=Modifier.fillMaxWidth()) { Text(if(arabic)"حفظ المراجعة" else "Save review") }
     Text(if(arabic)"مراجعاتك السابقة" else "Previous reviews",style=MaterialTheme.typography.titleMedium)
     val savedReviews=notes.filter { it.title.startsWith("[DAILY REVIEW] ") || it.title.startsWith("[WEEKLY REVIEW] ") }.sortedByDescending { it.updatedAt }
     if(savedReviews.isEmpty()) Text(if(arabic)"لسه مفيش مراجعات محفوظة." else "No saved reviews yet.",color=MaterialTheme.colorScheme.onSurfaceVariant)
     savedReviews.forEach { review -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) { Text(review.title.removePrefix("[DAILY REVIEW] ").let { if(review.title.startsWith("[DAILY REVIEW] ")) (if(arabic)"مراجعة يومية · " else "Daily review · ")+it else (if(arabic)"مراجعة أسبوعية · " else "Weekly review · ")+it },style=MaterialTheme.typography.titleSmall); Text(review.content,style=MaterialTheme.typography.bodySmall) } } }
    }
   }
   PlannerTab.HABITS -> LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
    item { SummaryCard(if(arabic)"إنجاز عادات النهارده" else "Today's habit progress","${checkIns.size} / ${habits.size}") }
    items(habits,key={it.id}) { h -> val done=checkIns.any{it.habitId==h.id};Card(Modifier.fillMaxWidth()){Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically){
     Checkbox(checked=done,onCheckedChange={onHabitDone(h.id,it)})
     Column(Modifier.weight(1f)){
      val weeklyDone=weeklyCheckIns.count{it.habitId==h.id}
      Text(h.title,style=MaterialTheme.typography.titleMedium)
      Text(if(arabic)"الأسبوع ده: $weeklyDone / ${h.weeklyTarget} أيام" else "This week: $weeklyDone / ${h.weeklyTarget} days",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
      val streak=habitStreak(allCheckIns,h.id)
      Text(if(arabic)"السلسلة الحالية: $streak يوم" else "Current streak: $streak days",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
      LinearProgressIndicator(progress={(weeklyDone.toFloat()/h.weeklyTarget).coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth().padding(top=5.dp))
     }
     IconButton(onClick={onDeleteHabit(h.id)}){Icon(Icons.Default.Delete,contentDescription=null)}
    }} }
    if(habits.isEmpty()) item { EmptyState(if(arabic)"ابنِ عادة كويسة" else "Build a good habit",if(arabic)"ابدأ بعادة صغيرة تقدر تلتزم بيها." else "Start with a small habit you can keep.") }
   }
  }
 }
 if(showAdd || editingTask!=null || editingProject!=null || editingNote!=null || editingEvent!=null) {
  val task=editingTask; val project=editingProject; val note=editingNote; val event=editingEvent
  val activeTab=when { task!=null->PlannerTab.TASKS;project!=null->PlannerTab.PROJECTS;note!=null->PlannerTab.NOTES;event!=null->PlannerTab.CALENDAR;else->tab }
  AddPlannerItemDialog(activeTab,arabic,task,project,note,event,projects,onDismiss={showAdd=false;editingTask=null;editingProject=null;editingNote=null;editingEvent=null},onSave={a,b,c,d,e,f ->
   when(activeTab){
    PlannerTab.TASKS->onSaveTask(task?.id?:0L,a,b,c,d,f.toLongOrNull())
    PlannerTab.PROJECTS->onSaveProject(project?.id?:0L,a,b)
    PlannerTab.NOTES->onSaveNote(note?.id?:0L,a,b)
    PlannerTab.CALENDAR->onSaveEvent(event?.id?:0L,a,b,d)
    PlannerTab.HABITS->onAddHabit(a,e.toIntOrNull()?:7)
    PlannerTab.REVIEWS->Unit
   }
   showAdd=false;editingTask=null;editingProject=null;editingNote=null;editingEvent=null
  })
 }
}

@Composable private fun DateTimePickerField(value:String,onValueChange:(String)->Unit,arabic:Boolean,label:String,allowClear:Boolean) {
 val context=LocalContext.current
 OutlinedTextField(
  value=value,
  onValueChange={},
  readOnly=true,
  modifier=Modifier.fillMaxWidth(),
  label={Text(label)},
  singleLine=true,
  placeholder={Text(if(arabic)"اختار التاريخ والوقت" else "Choose date and time")},
  trailingIcon={
   Row(verticalAlignment=Alignment.CenterVertically) {
    if(allowClear && value.isNotBlank()) TextButton(onClick={onValueChange("")}) { Text(if(arabic)"مسح" else "Clear") }
    TextButton(onClick={
     val current=PlannerValidation.parseDateTime(value)?.let { Calendar.getInstance().apply { timeInMillis=it } } ?: Calendar.getInstance()
     DatePickerDialog(context,{_,year,month,day ->
      val selected=Calendar.getInstance().apply {
       set(Calendar.YEAR,year);set(Calendar.MONTH,month);set(Calendar.DAY_OF_MONTH,day)
       set(Calendar.SECOND,0);set(Calendar.MILLISECOND,0)
      }
      TimePickerDialog(context,{_,hour,minute ->
       selected.set(Calendar.HOUR_OF_DAY,hour);selected.set(Calendar.MINUTE,minute)
       onValueChange(SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US).format(selected.time))
      },current.get(Calendar.HOUR_OF_DAY),current.get(Calendar.MINUTE),true).show()
     },current.get(Calendar.YEAR),current.get(Calendar.MONTH),current.get(Calendar.DAY_OF_MONTH)).show()
    }) { Text(if(arabic)"اختيار" else "Pick") }
   }
  },
  supportingText={Text(if(arabic)"اختار التاريخ وبعده الوقت من القوائم." else "Choose a date, then choose the time.")}
 )
}

@Composable private fun SummaryCard(label:String,value:String) {
 Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primaryContainer)) {
  Row(Modifier.padding(16.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text(label,color=MaterialTheme.colorScheme.onPrimaryContainer);Text(value,style=MaterialTheme.typography.titleLarge,color=MaterialTheme.colorScheme.onPrimaryContainer)}
 }
}
@Composable private fun EmptyState(title:String,body:String) {
 Column(Modifier.fillMaxWidth().padding(vertical=36.dp),horizontalAlignment=Alignment.CenterHorizontally){Text(title,style=MaterialTheme.typography.titleMedium);Text(body,color=MaterialTheme.colorScheme.onSurfaceVariant)}
}

@Composable private fun AddPlannerItemDialog(
 tab:PlannerTab,arabic:Boolean,task:TaskEntity?,project:ProjectEntity?,note:NoteEntity?,event:PlannerEventEntity?,projects:List<ProjectEntity>,onDismiss:()->Unit,onSave:(String,String,Int,String,String,String)->Unit
) {
 var title by remember(task,note,event,tab){mutableStateOf(task?.title?:project?.title?:note?.title?:event?.title?:"")}
 var detail by remember(task,note,event,tab){mutableStateOf(task?.description?:project?.description?:note?.content?:event?.description?:"")}
 var target by remember{mutableStateOf("7")}
 var selectedProject by remember(task){mutableStateOf(task?.projectId?.toString()?: "")}
 var projectExpanded by remember{mutableStateOf(false)}
 var priority by remember(task){mutableIntStateOf(task?.priority?:1)}
 var due by remember(task,event){mutableStateOf(task?.dueAt?.let(::dateTimeText)?:event?.startsAt?.let(::dateTimeText)?:"")}
 var priorityExpanded by remember{mutableStateOf(false)}
 val editing=task!=null || project!=null || note!=null || event!=null
 val dialogTitle=when(tab){
  PlannerTab.TASKS->if(arabic)if(editing)"تعديل المهمة" else "مهمة جديدة" else if(editing)"Edit task" else "New task"
  PlannerTab.PROJECTS->if(arabic)if(editing)"تعديل المشروع" else "مشروع جديد" else if(editing)"Edit project" else "New project"
  PlannerTab.NOTES->if(arabic)if(editing)"تعديل الملاحظة" else "ملاحظة جديدة" else if(editing)"Edit note" else "New note"
  PlannerTab.CALENDAR->if(arabic)if(editing)"تعديل الموعد" else "موعد جديد" else if(editing)"Edit event" else "New event"
  PlannerTab.HABITS->if(arabic)"عادة جديدة" else "New habit"
  PlannerTab.REVIEWS->if(arabic)"مراجعة" else "Review"
 }
 AlertDialog(onDismissRequest=onDismiss,title={Text(dialogTitle)},text={Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
  OutlinedTextField(value=title,onValueChange={title=it},label={Text(if(arabic)"العنوان" else "Title")},singleLine=true)
  if(tab!=PlannerTab.HABITS) OutlinedTextField(value=detail,onValueChange={detail=it},label={Text(when(tab){PlannerTab.TASKS->if(arabic)"تفاصيل المهمة" else "Description";PlannerTab.PROJECTS->if(arabic)"وصف المشروع" else "Project description";PlannerTab.NOTES->if(arabic)"المحتوى" else "Content";else->if(arabic)"تفاصيل الموعد" else "Event details"})},minLines=2)
  if(tab==PlannerTab.TASKS) {
   Box { TextButton(onClick={priorityExpanded=true}){Text((if(arabic)"الأولوية: " else "Priority: ")+when(priority){2->if(arabic)"عالية" else "High";0->if(arabic)"منخفضة" else "Low";else->if(arabic)"عادية" else "Normal"})};DropdownMenu(expanded=priorityExpanded,onDismissRequest={priorityExpanded=false}){listOf(2,1,0).forEach{p->DropdownMenuItem(text={Text(when(p){2->if(arabic)"عالية" else "High";0->if(arabic)"منخفضة" else "Low";else->if(arabic)"عادية" else "Normal"})},onClick={priority=p;priorityExpanded=false})}} }
   DateTimePickerField(value=due,onValueChange={due=it},arabic=arabic,label=if(arabic)"الموعد النهائي — اختياري" else "Due date — optional",allowClear=true)
  }
  if(tab==PlannerTab.TASKS && projects.isNotEmpty()) {
   Box { OutlinedButton(onClick={projectExpanded=true},modifier=Modifier.fillMaxWidth()) { Text(if(selectedProject.isBlank()) (if(arabic)"بدون مشروع" else "No project") else projects.firstOrNull{it.id.toString()==selectedProject}?.title ?: (if(arabic)"بدون مشروع" else "No project")) }; DropdownMenu(expanded=projectExpanded,onDismissRequest={projectExpanded=false}) {
    DropdownMenuItem(text={Text(if(arabic)"بدون مشروع" else "No project")},onClick={selectedProject="";projectExpanded=false})
    projects.forEach { item -> DropdownMenuItem(text={Text(item.title)},onClick={selectedProject=item.id.toString();projectExpanded=false}) }
   } }
  }
  if(tab==PlannerTab.CALENDAR) DateTimePickerField(value=due,onValueChange={due=it},arabic=arabic,label=if(arabic)"التاريخ والوقت" else "Date and time",allowClear=false)
  if(tab==PlannerTab.HABITS) OutlinedTextField(value=target,onValueChange={target=it.filter(Char::isDigit).take(1)},label={Text(if(arabic)"الهدف الأسبوعي (1–7)" else "Weekly target (1–7)")},singleLine=true)
 }},confirmButton={TextButton(enabled=title.isNotBlank() && (tab!=PlannerTab.CALENDAR || due.matches(Regex("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}"))) && (tab!=PlannerTab.TASKS || due.isBlank() || due.matches(Regex("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}"))),onClick={onSave(title,detail,priority,due,target,selectedProject)}){Text(if(arabic)"حفظ" else "Save")}},dismissButton={TextButton(onClick=onDismiss){Text(if(arabic)"إلغاء" else "Cancel")}})
}
