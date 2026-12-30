package com.muslim.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable fun IslamicLifeScreen(arabic:Boolean) {
 val names=if(arabic)listOf("الفجر","الظهر","العصر","المغرب","العشاء")else listOf("Fajr","Dhuhr","Asr","Maghrib","Isha")
 var prayers by rememberSaveable { mutableStateOf(List(5){false}) }
 var pages by rememberSaveable { mutableIntStateOf(0) }
 var morning by rememberSaveable { mutableIntStateOf(0) }
 var evening by rememberSaveable { mutableIntStateOf(0) }
 LazyColumn(Modifier.fillMaxSize().padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
  item{Text(if(arabic)"حياتي الإسلامية"else"Islamic life",style=MaterialTheme.typography.headlineMedium)}
  item{Text(if(arabic)"متابعة يومية بسيطة — علّم ما أنجزته بنفسك."else"A simple daily tracker — mark what you complete.",color=MaterialTheme.colorScheme.onSurfaceVariant)}
  item{Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
   Text(if(arabic)"الصلوات"else"Prayers",style=MaterialTheme.typography.titleLarge)
   names.forEachIndexed{i,n->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(n,modifier=Modifier.weight(1f));Checkbox(checked=prayers[i],onCheckedChange={v->prayers=prayers.toMutableList().also{it[i]=v}})}}
   Text(if(arabic)"تم تسجيل ${prayers.count{it}} من 5"else"${prayers.count{it}} of 5 marked")
  }}}
  item{Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
   Text(if(arabic)"ورد القرآن"else"Quran reading",style=MaterialTheme.typography.titleLarge)
   Text(if(arabic)"عدد الصفحات المقروءة اليوم: $pages"else"Pages read today: $pages")
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedButton(onClick={pages=(pages-1).coerceAtLeast(0)}){Text("−")};Button(onClick={pages+=1}){Text(if(arabic)"صفحة +1"else"Page +1")}}
  }}}
  item{Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
   Text(if(arabic)"الأذكار"else"Adhkar",style=MaterialTheme.typography.titleLarge)
   CounterRow(if(arabic)"أذكار الصباح"else"Morning adhkar",morning,{morning=(morning-1).coerceAtLeast(0)},{morning+=1})
   CounterRow(if(arabic)"أذكار المساء"else"Evening adhkar",evening,{evening=(evening-1).coerceAtLeast(0)},{evening+=1})
  }}}
  item{Text(if(arabic)"تنبيه: البيانات مؤقتة داخل الجلسة؛ الحفظ الدائم ومواقيت الصلاة الدقيقة والتنبيهات تحتاج تنفيذًا واختبارًا منفصلًا."else"Note: data is session-only; persistent history and accurate prayer-time alerts need separate implementation and verification.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)}
 }
}
@Composable private fun CounterRow(title:String,count:Int,onMinus:()->Unit,onPlus:()->Unit){Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("$title: $count",modifier=Modifier.weight(1f));OutlinedButton(onClick=onMinus){Text("−")};Spacer(Modifier.width(6.dp));Button(onClick=onPlus){Text("+")}}}