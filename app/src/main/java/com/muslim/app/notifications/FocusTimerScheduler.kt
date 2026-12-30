package com.muslim.app.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object FocusTimerStore {
    private const val PREFS = "focus_timer_state"
    data class State(val durationMinutes:Int, val remainingMillis:Long, val deadlineAt:Long, val running:Boolean, val handled:Boolean)

    fun read(context:Context):State {
        val prefs=context.getSharedPreferences(PREFS,Context.MODE_PRIVATE)
        val duration=prefs.getInt("duration",25).coerceIn(1,180)
        val deadline=prefs.getLong("deadline_at",0L)
        val wasRunning=prefs.getBoolean("running",false)
        val now=System.currentTimeMillis()
        val running=wasRunning && deadline>now
        val expired=wasRunning && deadline>0L && deadline<=now
        val saved=prefs.getLong("remaining_ms",duration*60_000L)
        val remaining=when { running -> deadline-now; expired -> 0L; else -> saved.coerceAtLeast(0L) }
        return State(duration,remaining,deadline,running,prefs.getBoolean("handled",true))
    }

    fun start(context:Context,duration:Int,remainingMillis:Long,arabic:Boolean):Long {
        val deadline=System.currentTimeMillis()+remainingMillis.coerceAtLeast(1_000L)
        context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit()
            .putInt("duration",duration).putLong("remaining_ms",remainingMillis)
            .putLong("deadline_at",deadline).putBoolean("running",true).putBoolean("handled",false).putBoolean("arabic",arabic).apply()
        schedule(context,deadline,duration,arabic)
        return deadline
    }

    fun pause(context:Context,duration:Int,remainingMillis:Long) {
        cancel(context)
        context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit()
            .putInt("duration",duration).putLong("remaining_ms",remainingMillis.coerceAtLeast(0L))
            .putBoolean("running",false).apply()
    }

    fun reset(context:Context,duration:Int) {
        cancel(context)
        context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit()
            .putInt("duration",duration).putLong("remaining_ms",duration*60_000L)
            .putLong("deadline_at",0L).putBoolean("running",false).putBoolean("handled",true).apply()
    }

    fun markHandled(context:Context) {
        context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit().putBoolean("handled",true).putBoolean("running",false).putLong("remaining_ms",0L).apply()
    }

    private fun schedule(context:Context,deadline:Long,duration:Int,arabic:Boolean) {
        val alarm=context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent=Intent(context,FocusTimerReceiver::class.java).setAction("com.muslim.app.FOCUS_FINISHED")
            .putExtra("duration",duration).putExtra("arabic",arabic)
        val pending=PendingIntent.getBroadcast(context,7101,intent,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,deadline,pending)
    }

    internal fun rescheduleFromSavedState(context:Context) {\n        val state=read(context)\n        if(state.running) {\n            val arabic=context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).getBoolean("arabic",true)\n            schedule(context,state.deadlineAt,state.durationMinutes,arabic)\n        }\n    }\n\n    fun cancel(context:Context) {
        val intent=Intent(context,FocusTimerReceiver::class.java).setAction("com.muslim.app.FOCUS_FINISHED")
        val pending=PendingIntent.getBroadcast(context,7101,intent,PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
        if(pending!=null){(context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending);pending.cancel()}
    }

    internal fun notifyFinished(context:Context,duration:Int,arabic:Boolean) {
        if(Build.VERSION.SDK_INT>=33 && ContextCompat.checkSelfPermission(context,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return
        val channel="focus_completed"
        val manager=context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if(Build.VERSION.SDK_INT>=26)manager.createNotificationChannel(NotificationChannel(channel,if(arabic)"جلسات التركيز" else "Focus sessions",NotificationManager.IMPORTANCE_DEFAULT))
        val notification=NotificationCompat.Builder(context,channel)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(if(arabic)"أحسنت! انتهت جلسة التركيز" else "Well done! Focus session completed")
            .setContentText(if(arabic)"أكملت $duration دقيقة من التركيز." else "You completed $duration minutes of focus.")
            .setAutoCancel(true).build()
        NotificationManagerCompat.from(context).notify(7101,notification)
    }
}

class FocusTimerReceiver:BroadcastReceiver() {
    override fun onReceive(context:Context,intent:Intent) {
        FocusTimerStore.notifyFinished(context,intent.getIntExtra("duration",25),intent.getBooleanExtra("arabic",true))
    }
}
