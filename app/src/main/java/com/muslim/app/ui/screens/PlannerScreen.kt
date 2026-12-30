package com.muslim.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.muslim.app.data.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class PlannerTab { TASKS,PROJECTS,NOTES,CALENDAR,HABITS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
 arabic:Boolean,tasks:List<TaskEntity>,projects:List<ProjectEntity>,notes:List<NoteEntity>,events:List<PlannerEventEntity>,habits:List<HabitEntity>,checkIns:List<HabitCheckInEntity>,
 onAddTask:(String,String)->Unit,onToggleTask:(TaskEntity)->Unit,onDeleteTask:(Long)->Unit,
 onAddProject:(String,String)->Unit,onDeleteProject:(Long)->Unit,onAddNote:(String,String)->Unit,onDeleteNote:(Long)->Unit,
 onAddEvent:(String,String)->Unit,onDeleteEvent:(Long)->Unit,onAddHabit:(String,Int)->Unit,onDeleteHabit:(Long)->Unit,onHabitDone:(Long,Boolean)->Unit
) {
 var tab by remember { mutableStateOf(PlannerTab.TASKS) }
 var showAdd by remember { mutableStateOf(false) }
 Column(Modifier.fillMaxSize().padding(horizontal=16.dp,vertical=12.dp)) {
  Row(verticalAlignment=Alignment.CenterVertically) {
   Column(Modifier.weight(1f)) {
    Text(if(arabic)"مساحة الإنجاز" else "Productivity space",style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.primary)
    Text(if(arabic)"خطط يومك ونفّذ أولوياتك" else "Plan your day and move priorities forward",style=MaterialTheme.typography.headlineSmall)
   }
   FilledTonalIconButton(onClick={showAdd=true}){Icon(Icons.Default.Add,contentDescription=if(arabic)"إضافة" else "Add")}
  }
  ScrollableTabRow(selectedTabIndex=tab.ordinal,edgePadding=0.dp) {
   PlannerTab.values().forEach { item -> Tab(selected=tab==item,onClick={tab=item},text={Text(when(item){
    PlannerTab.TASKS->if(arabic)"المهام" else "Tasks"
    PlannerTab.PROJECTS->if(arabic)"المشروعات" else "Projects"
    PlannerTab.NOTES->if(arabic)"ملاحظات" else "Notes"
    PlannerTab.CALENDAR->if(arabic)"التقويم" else "Calendar"
    PlannerTab.HABITS->if(arabic)"العادات" else "Habits"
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
       if(task.description.isNotBlank()) Text(task.description,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
       Text(if(task.priority==2)if(arabic)"أولوية عالية" else "High priority" else if(task.priority==0)if(arabic)"أولوية منخفضة" else "Low priority" else if(arabic)"أولوية عادية" else "Normal priority",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
      }
      IconButton(onClick={onDeleteTask(task.id)}){Icon(Icons.Default.Delete,contentDescription=if(arabic)"حذف" else "Delete")}
     }
    } }
    if(tasks.isEmpty()) item { EmptyState(if(arabic)"مفيش مهام لسه" else "No tasks yet",if(arabic)"اضغط + وأضف أول مهمة." else "Tap + to add your first task.") }
   }
   PlannerTab.PROJECTS -> LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
    items(projects,key={it.id}) { p -> Card(Modifier.fillMaxWidth()){Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){
     Column(Modifier.weight(1f)){Text(p.title,style=MaterialTheme.typography.titleMedium);if(p.description.isNotBlank())Text(p.description,color=MaterialTheme.colorScheme.onSurfaceVariant)}
     IconButton(onClick={onDeleteProject(p.id)}){Icon(Icons.Default.Delete,contentDescription=null)}
    }} }
    if(projects.isEmpty()) item { EmptyState(if(arabic)"ابدأ مشروعك الأول" else "Start your first project",if(arabic)"قسّم أهدافك الكبيرة لمشروعات واضحة." else "Turn a bigger goal into a project.") }
   }
   PlannerTab.NOTES -> LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
    items(notes,key={it.id}) { n -> Card(Modifier.fillMaxWidth()){Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){
     Column(Modifier.weight(1f)){Text(n.title,style=MaterialTheme.typography.titleMedium);Text(n.content,maxLines=4,color=MaterialTheme.colorScheme.onSurfaceVariant)}
     IconButton(onClick={onDeleteNote(n.id)}){Icon(Icons.Default.Delete,contentDescription=null)}
    }} }
    if(notes.isEmpty()) item { EmptyState(if(arabic)"احفظ أفكارك هنا" else "Keep your thoughts here",if(arabic)"ملاحظاتك هتفضل محفوظة على الجهاز." else "Your notes stay saved on this device.") }
   }
   PlannerTab.CALENDAR -> LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
    item { SummaryCard(if(arabic)"مواعيدك المسجلة" else "Scheduled events",events.size.toString()) }
    items(events,key={it.id}) { e -> Card(Modifier.fillMaxWidth()){Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){
     Column(Modifier.weight(1f)){Text(e.title,style=MaterialTheme.typography.titleMedium);Text(SimpleDateFormat("EEE, d MMM · h:mm a",Locale.getDefault()).format(Date(e.startsAt)),color=MaterialTheme.colorScheme.primary);if(e.description.isNotBlank())Text(e.description,color=MaterialTheme.colorScheme.onSurfaceVariant)}
     IconButton(onClick={onDeleteEvent(e.id)}){Icon(Icons.Default.Delete,contentDescription=null)}
    }} }
    if(events.isEmpty()) item { EmptyState(if(arabic)"التقويم فاضي" else "Your calendar is clear",if(arabic)"أضف موعدًا عشان تفتكره." else "Add an event so you don't forget it.") }
   }
   PlannerTab.HABITS -> LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
    item { SummaryCard(if(arabic)"إنجاز عادات النهارده" else "Today's habit progress","${checkIns.size} / ${habits.size}") }
    items(habits,key={it.id}) { h -> val done=checkIns.any{it.habitId==h.id};Card(Modifier.fillMaxWidth()){Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically){
     Checkbox(checked=done,onCheckedChange={onHabitDone(h.id,it)})
     Column(Modifier.weight(1f)){Text(h.title,style=MaterialTheme.typography.titleMedium);Text(if(arabic)"الهدف: ${h.weeklyTarget} أيام أسبوعيًا" else "Target: ${h.weeklyTarget} days/week",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)}
     IconButton(onClick={onDeleteHabit(h.id)}){Icon(Icons.Default.Delete,contentDescription=null)}
    }} }
    if(habits.isEmpty()) item { EmptyState(if(arabic)"ابنِ عادة كويسة" else "Build a good habit",if(arabic)"ابدأ بعادة صغيرة تقدر تلتزم بيها." else "Start with a small habit you can keep.") }
   }
  }
 }
 if(showAdd) AddPlannerItemDialog(tab,arabic,onDismiss={showAdd=false},onSave={a,b,c ->
  when(tab){PlannerTab.TASKS->onAddTask(a,b);PlannerTab.PROJECTS->onAddProject(a,b);PlannerTab.NOTES->onAddNote(a,b);PlannerTab.CALENDAR->onAddEvent(a,b);PlannerTab.HABITS->onAddHabit(a,c.toIntOrNull()?:7)}
  showAdd=false
 })
}

@Composable private fun SummaryCard(label:String,value:String) {
 Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primaryContainer)) {
  Row(Modifier.padding(16.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text(label,color=MaterialTheme.colorScheme.onPrimaryContainer);Text(value,style=MaterialTheme.typography.titleLarge,color=MaterialTheme.colorScheme.onPrimaryContainer)}
 }
}
@Composable private fun EmptyState(title:String,body:String) {
 Column(Modifier.fillMaxWidth().padding(vertical=36.dp),horizontalAlignment=Alignment.CenterHorizontally){Text(title,style=MaterialTheme.typography.titleMedium);Text(body,color=MaterialTheme.colorScheme.onSurfaceVariant)}
}
@Composable private fun AddPlannerItemDialog(tab:PlannerTab,arabic:Boolean,onDismiss:()->Unit,onSave:(String,String,String)->Unit) {
 var title by remember{mutableStateOf("")};var detail by remember{mutableStateOf("")};var target by remember{mutableStateOf("7")}
 val dialogTitle=when(tab){PlannerTab.TASKS->if(arabic)"مهمة جديدة" else "New task";PlannerTab.PROJECTS->if(arabic)"مشروع جديد" else "New project";PlannerTab.NOTES->if(arabic)"ملاحظة جديدة" else "New note";PlannerTab.CALENDAR->if(arabic)"موعد جديد" else "New event";PlannerTab.HABITS->if(arabic)"عادة جديدة" else "New habit"}
 AlertDialog(onDismissRequest=onDismiss,title={Text(dialogTitle)},text={Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
  OutlinedTextField(value=title,onValueChange={title=it},label={Text(if(arabic)"العنوان" else "Title")},singleLine=true)
  if(tab!=PlannerTab.HABITS) OutlinedTextField(value=detail,onValueChange={detail=it},label={Text(when(tab){PlannerTab.TASKS->if(arabic)"تفاصيل المهمة" else "Description";PlannerTab.PROJECTS->if(arabic)"وصف المشروع" else "Project description";PlannerTab.NOTES->if(arabic)"المحتوى" else "Content";else->if(arabic)"تفاصيل الموعد" else "Event details"})},minLines=2)
  if(tab==PlannerTab.HABITS) OutlinedTextField(value=target,onValueChange={target=it.filter(Char::isDigit).take(1)},label={Text(if(arabic)"الهدف الأسبوعي (1–7)" else "Weekly target (1–7)")},singleLine=true)
 }},confirmButton={TextButton(enabled=title.isNotBlank(),onClick={onSave(title,detail,target)}){Text(if(arabic)"حفظ" else "Save")}},dismissButton={TextButton(onClick=onDismiss){Text(if(arabic)"إلغاء" else "Cancel")}})
}
