package com.muslim.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
@Composable fun FocusScreen(arabic:Boolean,completedSessions:Int,onSessionCompleted:(Int)->Unit) {
 var duration by rememberSaveable { mutableIntStateOf(25) }
 var remaining by rememberSaveable { mutableIntStateOf(1500) }
 var running by rememberSaveable { mutableStateOf(false) }
 
 LaunchedEffect(running) { while(running && remaining>0){delay(1000);remaining=(remaining-1).coerceAtLeast(0)};if(running && remaining==0){running=false;onSessionCompleted(duration)} }
 Column(Modifier.fillMaxSize().padding(22.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(20.dp,Alignment.CenterVertically)) {
  Text(if(arabic)"جلسة تركيز" else "Focus session",style=MaterialTheme.typography.headlineMedium)
  Text(if(arabic)"اختار مدة مناسبة وابدأ خطوة واحدة." else "Choose a duration and work on one thing.",color=MaterialTheme.colorScheme.onSurfaceVariant)
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf(15,25,45,60).forEach{v->FilterChip(selected=duration==v,enabled=!running,onClick={duration=v;remaining=v*60},label={Text("$v "+(if(arabic)"د" else "min"))})}}
  Text(String.format(java.util.Locale.US,"%02d:%02d",remaining/60,remaining%60),style=MaterialTheme.typography.displayLarge,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)
  Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
   Button(onClick={if(remaining==0)remaining=duration*60;running=!running},modifier=Modifier.weight(1f)){Text(if(running){if(arabic)"إيقاف مؤقت" else "Pause"}else{if(arabic)"ابدأ" else "Start"})}
   OutlinedButton(onClick={running=false;remaining=duration*60},modifier=Modifier.weight(1f)){Text(if(arabic)"إعادة ضبط" else "Reset")}
  }
  AssistChip(onClick={},label={Text(if(arabic)"جلسات مكتملة: $completedSessions" else "Completed sessions: $completedSessions")})
 }
}