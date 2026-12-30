package com.muslim.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.muslim.app.data.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(content:DashboardContent?,arabic:Boolean,compact:Boolean,tasks:List<TaskEntity>,habits:List<HabitEntity>,weeklyCheckIns:List<HabitCheckInEntity>,focusSessions:Int,focusMinutes:Int,weeklyIslamicDays:List<IslamicDailyLogEntity>,weeklyDaysElapsed:Int,onRename:(String)->Unit) {
    var editing by remember { mutableStateOf(false) }
    var name by remember(content?.dashboard?.name) { mutableStateOf(content?.dashboard?.name ?: "الرئيسية") }
    val progress = remember(tasks,habits,weeklyCheckIns,focusSessions,focusMinutes,weeklyIslamicDays,weeklyDaysElapsed) { DashboardProgress.calculate(tasks,habits,weeklyCheckIns,focusSessions,focusMinutes,weeklyIslamicDays,weeklyDaysElapsed) }
    val date = remember(arabic) {
        SimpleDateFormat("EEEE، d MMMM yyyy",if(arabic) Locale("ar") else Locale.ENGLISH).format(Date())
    }
    LazyColumn(
        modifier=Modifier.fillMaxSize(),
        contentPadding=PaddingValues(horizontal=20.dp,vertical=24.dp),
        verticalArrangement=Arrangement.spacedBy(if(compact) 10.dp else 16.dp)
    ) {
        item {
            Text(if(arabic) "مساحة يومك" else "Your day, in one place",style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if(arabic) "أهلًا بيك 👋" else "Welcome back 👋",style=MaterialTheme.typography.headlineMedium)
                    Text(date,style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick={editing=true}) { Icon(Icons.Default.Edit,contentDescription=if(arabic) "تعديل الاسم" else "Rename") }
            }
        }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text(if(arabic) "ابدأ يومك بهدوء وتركيز" else "Start with clarity and focus",style=MaterialTheme.typography.titleLarge,color=MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(Modifier.height(6.dp))
                    Text(if(arabic) "رتّب أولوياتك، وخد خطوة واحدة في كل مرة." else "Set your priorities and take one step at a time.",color=MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
        item {
            Text(if(arabic) "ملخص الإنجاز" else "Progress overview",style=MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    ProgressStatCard(
                        if(arabic) "المهام المكتملة" else "Tasks completed",
                        "${progress.completedTasks} / ${progress.totalTasks}",
                        progress.taskRatio, Modifier.weight(1f)
                    )
                    ProgressStatCard(
                        if(arabic) "العادات الأسبوعية" else "Weekly habits",
                        "${progress.completedHabitDays} / ${progress.targetHabitDays}",
                        progress.habitRatio, Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    ProgressStatCard(
                        if(arabic) "جلسات التركيز" else "Focus sessions",
                        "${progress.focusSessions} · ${progress.focusMinutes} ${if(arabic) "دقيقة" else "min"}",
                        null, Modifier.weight(1f)
                    )
                    ProgressStatCard(
                        if(arabic) "الصلوات المسجلة" else "Prayers logged",
                        "${progress.completedPrayers} / ${progress.prayerTarget}",
                        progress.prayerRatio, Modifier.weight(1f)
                    )
                }
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(14.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                        Text(if(arabic) "صفحات القرآن هذا الأسبوع" else "Quran pages this week",style=MaterialTheme.typography.titleSmall)
                        Text(progress.quranPages.toString(),style=MaterialTheme.typography.titleLarge,color=MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        item { Text(if(arabic) "لوحة التحكم" else "Dashboard",style=MaterialTheme.typography.titleLarge) }
        if(content==null) item { CircularProgressIndicator() }
        else items(content.widgets,key={it.id}) { widget ->
            Card(modifier=Modifier.fillMaxWidth()) {
                Column(Modifier.padding(if(compact) 14.dp else 18.dp)) {
                    Text(widget.title,style=MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(widget.subtitle,style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
    if(editing) AlertDialog(
        onDismissRequest={editing=false},
        title={Text(if(arabic) "اسم لوحة التحكم" else "Dashboard name")},
        text={OutlinedTextField(value=name,onValueChange={name=it},singleLine=true)},
        confirmButton={TextButton(onClick={onRename(name);editing=false}){Text(if(arabic) "حفظ" else "Save")}},
        dismissButton={TextButton(onClick={editing=false}){Text(if(arabic) "إلغاء" else "Cancel")}}
    )
}


@Composable
private fun ProgressStatCard(label:String,value:String,progress:Float?,modifier:Modifier=Modifier) {
    Card(modifier) {
        Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Text(label,style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value,style=MaterialTheme.typography.titleMedium)
            if(progress!=null) LinearProgressIndicator(progress={progress},modifier=Modifier.fillMaxWidth())
        }
    }
}
