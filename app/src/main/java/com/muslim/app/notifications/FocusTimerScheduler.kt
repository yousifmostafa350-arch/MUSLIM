package com.muslim.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.muslim.app.focus.FocusSessionEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Legacy entry points kept for existing callers (boot receiver, app resume). The actual focus
 * session state machine lives in [FocusSessionEngine].
 */
object FocusTimerStore {
    internal fun rescheduleFromSavedState(context: Context) {
        FocusSessionEngine.reschedule(context.applicationContext)
    }
}

object FocusCompletion {
    /** Processes any expired focus/break phase and returns true if something was finalised. */
    suspend fun completeIfNeeded(context: Context): Boolean =
        FocusSessionEngine.reconcile(context.applicationContext)
}

class FocusTimerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                FocusSessionEngine.reconcile(context.applicationContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
