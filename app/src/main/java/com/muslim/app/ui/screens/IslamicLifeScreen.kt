package com.muslim.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.muslim.app.data.IslamicDailyLogEntity
import com.muslim.app.data.PrayerTimesCalculator
import com.muslim.app.data.egyptPrayerCities
import java.util.Calendar
import java.util.TimeZone
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable fun IslamicLifeScreen(arabic:Boolean,saved:IslamicDailyLogEntity?,onSave:(IslamicDailyLogEntity)->Unit,cityId:String,onCityChange:(String)->Unit,notificationsEnabled:Boolean,onNotificationsChange:(Boolean)->Unit) {
 val key=remember { SimpleDateFormat("yyyy-MM-dd",Locale.US).format(Date()) }
 val context=LocalContext.current
 val permissionLauncher=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> if(granted) onNotificationsChange(true) }
 val log=saved ?: IslamicDailyLogEntity(dateKey=key)
 val prayers=listOf(log.fajr,log.dhuhr,log.asr,log.maghrib,log.isha)
 val names=if(arabic)listOf("الفجر","الظهر","العصر","المغرب","العشاء")else listOf("Fajr","Dhuhr","Asr","Maghrib","Isha")
 fun save(p:List<Boolean> = prayers,pages:Int=log.quranPages,morning:Int=log.morningAdhkar,evening:Int=log.eveningAdhkar) {
  onSave(log.copy(fajr=p[0],dhuhr=p[1],asr=p[2],maghrib=p[3],isha=p[4],quranPages=pages.coerceAtLeast(0),morningAdhkar=morning.coerceAtLeast(0),eveningAdhkar=evening.coerceAtLeast(0)))
 }
 LazyColumn(Modifier.fillMaxSize().padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  item { Text(if(arabic)"حياتي الإسلامية"else"Islamic life",style=MaterialTheme.typography.headlineMedium) }
  item { Text(if(arabic)"سجل يومي محفوظ على جهازك."else"Your daily tracker is saved on this device.",color=MaterialTheme.colorScheme.onSurfaceVariant) }
  item {
   val city=egyptPrayerCities.firstOrNull{it.id==cityId} ?: egyptPrayerCities.first()
   val now=System.currentTimeMillis()
   val zone=TimeZone.getDefault().getOffset(now)/3600000.0
   val times=PrayerTimesCalculator.calculate(Calendar.getInstance(),city.latitude,city.longitude,zone)
   var expanded by remember { mutableStateOf(false) }
   Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
    Text(if(arabic)"مواقيت الصلاة · ${city.nameAr}"else"Prayer times · ${city.nameEn}",style=MaterialTheme.typography.titleLarge)
    Box {
     OutlinedButton(onClick={expanded=true}) { Text(if(arabic)"تغيير المدينة"else"Change city") }
     DropdownMenu(expanded=expanded,onDismissRequest={expanded=false}) {
      egyptPrayerCities.forEach { option -> DropdownMenuItem(text={Text(if(arabic)option.nameAr else option.nameEn)},onClick={onCityChange(option.id);expanded=false}) }
     }
    }
    val labels=if(arabic)listOf("الفجر","الشروق","الظهر","العصر","المغرب","العشاء")else listOf("Fajr","Sunrise","Dhuhr","Asr","Maghrib","Isha")
    times.ordered().forEachIndexed { index,value ->
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
      Text(labels[index]); Text(String.format(Locale.US,"%02d:%02d",value/60,value%60),style=MaterialTheme.typography.titleMedium)
     }
    }
    Text(if(arabic)"طريقة الحساب: الهيئة المصرية العامة للمساحة"else"Calculation: Egyptian General Authority of Survey",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    HorizontalDivider()
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
     Column(Modifier.weight(1f)) {
      Text(if(arabic)"تنبيهات الصلاة"else"Prayer reminders",style=MaterialTheme.typography.titleMedium)
      Text(if(arabic)"تنبيهات تقريبية وقد تتأخر حسب النظام."else"Reminders are approximate and may be delayed by Android.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
     }
     Switch(checked=notificationsEnabled,onCheckedChange={enabled->
      if(!enabled) onNotificationsChange(false)
      else if(Build.VERSION.SDK_INT>=33 && ContextCompat.checkSelfPermission(context,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      else onNotificationsChange(true)
     })
    }
   } }
  }
  item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
   Text(if(arabic)"الصلوات"else"Prayers",style=MaterialTheme.typography.titleLarge)
   names.forEachIndexed { index,name -> Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
    Text(name,Modifier.weight(1f)); Checkbox(checked=prayers[index],onCheckedChange={checked->save(prayers.toMutableList().also{it[index]=checked})})
   } }
   Text(if(arabic)"تم تسجيل ${prayers.count{it}} من 5"else"${prayers.count{it}} of 5 marked")
  } } }
  item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
   Text(if(arabic)"ورد القرآن"else"Quran reading",style=MaterialTheme.typography.titleLarge)
   Text(if(arabic)"عدد الصفحات المقروءة اليوم: ${log.quranPages}"else"Pages read today: ${log.quranPages}")
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
    OutlinedButton(onClick={save(pages=log.quranPages-1)}){Text("−")}
    Button(onClick={save(pages=log.quranPages+1)}){Text(if(arabic)"صفحة +1"else"Page +1")}
   }
  } } }
  item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
   Text(if(arabic)"الأذكار"else"Adhkar",style=MaterialTheme.typography.titleLarge)
   CounterRow(if(arabic)"أذكار الصباح"else"Morning adhkar",log.morningAdhkar,{save(morning=log.morningAdhkar-1)},{save(morning=log.morningAdhkar+1)})
   CounterRow(if(arabic)"أذكار المساء"else"Evening adhkar",log.eveningAdhkar,{save(evening=log.eveningAdhkar-1)},{save(evening=log.eveningAdhkar+1)})
  } } }
 }
}
@Composable private fun CounterRow(title:String,count:Int,onMinus:()->Unit,onPlus:()->Unit) {
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
  Text("$title: $count",Modifier.weight(1f)); OutlinedButton(onClick=onMinus){Text("−")}; Spacer(Modifier.width(6.dp)); Button(onClick=onPlus){Text("+")}
 }
}
