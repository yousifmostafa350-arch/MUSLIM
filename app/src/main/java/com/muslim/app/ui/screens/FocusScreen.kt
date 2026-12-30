package com.muslim.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.muslim.app.notifications.FocusTimerStore
import kotlinx.coroutines.delay

@Composable fun FocusScreen(arabic:Boolean,completedSessions:Int,onSessionCompleted:(Int)->Unit) {
 val context=LocalContext.current
 val initial=remember { FocusTimerStore.read(context) }
 var duration by rememberSaveable { mutableIntStateOf(initial.durationMinutes) }
 var remaining by rememberSaveable { mutableLongStateOf(initial.remainingMillis) }
 var deadlineAt by rememberSaveable { mutableLongStateOf(if(initial.running)initial.deadlineAt else initial.deadlineAt) }
 var running by rememberSaveable { mutableStateOf(initial.running) }
 var handled by rememberSaveable { mutableStateOf(initial.handled) }

 LaunchedEffect(running,deadlineAt) {
  while(running) {
   val left=(deadlineAt-System.currentTimeMillis()).coerceAtLeast(0L)
   remaining=left
   if(left==0L) { running=false; break }
   delay(minOf(1000L,left))
  }
 }
 LaunchedEffect(running,remaining,deadlineAt,handled) {
  if(!running && remaining<=0L && deadlineAt>0L && !handled) {
   FocusTimerStore.markHandled(context)
   handled=true
   onSessionCompleted(duration)
  }
 }

 Column(Modifier.fillMaxSize().padding(22.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(20.dp,Alignment.CenterVertically)) {
  Text(if(arabic)"جلسة تركيز" else "Focus session",style=MaterialTheme.typography.headlineMedium)
  Text(if(arabic)"اختار مدة مناسبة وابدأ خطوة واحدة." else "Choose a duration and work on one thing.",color=MaterialTheme.colorScheme.onSurfaceVariant)
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf(15,25,45,60).forEach{v->FilterChip(selected=duration==v,enabled=!running,onClick={
   duration=v;remaining=v*60_000L;deadlineAt=0L;handled=true;FocusTimerStore.reset(context,v)
  },label={Text("$v "+(if(arabic)"د" else "min"))})}}
  Text(String.format(java.util.Locale.US,"%02d:%02d",(remaining/60_000L).toInt(),((remaining%60_000L)/1000L).toInt()/60),style=MaterialTheme.typography.displayLarge,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)
  Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
   Button(onClick={
    if(running) {
     val left=(deadlineAt-System.currentTimeMillis()).coerceAtLeast(0L)
     remaining=left;running=false;FocusTimerStore.pause(context,duration,left)
    } else {
     if(remaining<=0L){remaining=duration*60_000L;handled=true}
     deadlineAt=FocusTimerStore.start(context,duration,remaining,arabic)
     running=true
    }
   },modifier=Modifier.weight(1f)){Text(if(running){if(arabic)"إيقاف مؤقت" else "Pause"}else{if(arabic)"ابدأ" else "Start"})}
   OutlinedButton(onClick={running=false;remaining=duration*60_000L;deadlineAt=0L;handled=true;FocusTimerStore.reset(context,duration)},modifier=Modifier.weight(1f)){Text(if(arabic)"إعادة ضبط" else "Reset")}
  }
  AssistChip(onClick={},label={Text(if(arabic)"جلسات مكتملة: $completedSessions" else "Completed sessions: $completedSessions")})
  Text(if(arabic)"يستمر العدّ عند الخروج من التطبيق، ويصلك إشعار عند انتهاء الجلسة." else "The timer keeps running outside the app and notifies you when the session ends.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
 }
}
