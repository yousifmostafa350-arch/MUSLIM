package com.muslim.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import android.Manifest
import com.muslim.app.R
import com.muslim.app.data.PrayerTimesCalculator
import com.muslim.app.data.egyptPrayerCities
import java.util.Calendar
import java.util.TimeZone

object PrayerReminderScheduler {
    private const val CHANNEL_ID="prayer_times"
    private const val ACTION="com.muslim.app.PRAYER_REMINDER"
    private const val PREFS="prayer_reminder_state"

    fun schedule(context:Context,cityId:String,arabic:Boolean) {
        val city=egyptPrayerCities.firstOrNull{it.id==cityId} ?: egyptPrayerCities.first()
        val alarm=context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelPending(context,alarm)
        val now=System.currentTimeMillis()
        val zone=TimeZone.getDefault().getOffset(now)/3600000.0
        val labelsAr=listOf("الفجر","الظهر","العصر","المغرب","العشاء")
        val labelsEn=listOf("Fajr","Dhuhr","Asr","Maghrib","Isha")
        repeat(2) { dayOffset ->
            val date=Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR,dayOffset) }
            val times=PrayerTimesCalculator.calculate(date,city.latitude,city.longitude,zone)
            val prayerMinutes=listOf(times.fajr,times.dhuhr,times.asr,times.maghrib,times.isha)
            prayerMinutes.forEachIndexed { index,minute ->
                val trigger=Calendar.getInstance().apply {
                    timeInMillis=date.timeInMillis
                    set(Calendar.HOUR_OF_DAY,minute/60)
                    set(Calendar.MINUTE,minute%60)
                    set(Calendar.SECOND,0)
                    set(Calendar.MILLISECOND,0)
                }.timeInMillis
                if(trigger>now+30_000L) {
                    val requestCode=200+dayOffset*10+index
                    val intent=Intent(context,PrayerReminderReceiver::class.java).setAction(ACTION)
                        .putExtra("prayer_index",index).putExtra("city_id",city.id).putExtra("arabic",arabic)
                    val pending=PendingIntent.getBroadcast(context,requestCode,intent,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                    alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,trigger,pending)
                }
            }
        }
        context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit()
            .putBoolean("enabled",true).putString("city_id",city.id).putBoolean("arabic",arabic).apply()
    }

    fun cancel(context:Context) {
        val alarm=context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelPending(context,alarm)
        context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit().putBoolean("enabled",false).apply()
    }

    private fun cancelPending(context:Context,alarm:AlarmManager) {
        repeat(20) { index ->
            val intent=Intent(context,PrayerReminderReceiver::class.java).setAction(ACTION)
            val pending=PendingIntent.getBroadcast(context,200+index,intent,PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
            if(pending!=null){alarm.cancel(pending);pending.cancel()}
        }
    }

    internal fun rescheduleFromSavedState(context:Context) {
        val prefs=context.getSharedPreferences(PREFS,Context.MODE_PRIVATE)
        if(prefs.getBoolean("enabled",false)) schedule(context,prefs.getString("city_id","suez") ?: "suez",prefs.getBoolean("arabic",true))
    }

    internal fun showNotification(context:Context,index:Int,arabic:Boolean) {
        if(Build.VERSION.SDK_INT>=33 && ContextCompat.checkSelfPermission(context,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return
        val cityLabelsAr=listOf("الفجر","الظهر","العصر","المغرب","العشاء")
        val cityLabelsEn=listOf("Fajr","Dhuhr","Asr","Maghrib","Isha")
        val prayer=if(arabic)cityLabelsAr.getOrElse(index){cityLabelsAr[0]}else cityLabelsEn.getOrElse(index){cityLabelsEn[0]}
        val manager=context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if(Build.VERSION.SDK_INT>=26)manager.createNotificationChannel(NotificationChannel(CHANNEL_ID,if(arabic)"تنبيهات الصلاة" else "Prayer reminders",NotificationManager.IMPORTANCE_DEFAULT))
        val notification=NotificationCompat.Builder(context,CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(if(arabic)"حان وقت صلاة $prayer" else "It's time for $prayer")
            .setContentText(if(arabic)"حيّ على الصلاة" else "Time to pray")
            .setAutoCancel(true).build()
        NotificationManagerCompat.from(context).notify(300+index,notification)
    }
}

class PrayerReminderReceiver:BroadcastReceiver() {
    override fun onReceive(context:Context,intent:Intent) {
        PrayerReminderScheduler.showNotification(context,intent.getIntExtra("prayer_index",0),intent.getBooleanExtra("arabic",true))
        PrayerReminderScheduler.rescheduleFromSavedState(context)
    }
}

class PrayerReminderBootReceiver:BroadcastReceiver() {
    override fun onReceive(context:Context,intent:Intent) {
        if(intent.action==Intent.ACTION_BOOT_COMPLETED || intent.action==Intent.ACTION_TIME_CHANGED || intent.action==Intent.ACTION_TIMEZONE_CHANGED) {
            PrayerReminderScheduler.rescheduleFromSavedState(context)
            TaskReminderScheduler.rescheduleFromSavedState(context)
        }
    }
}
