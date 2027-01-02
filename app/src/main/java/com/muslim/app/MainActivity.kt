package com.muslim.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.muslim.app.data.DashboardRepository
import com.muslim.app.data.InboxRepository
import com.muslim.app.data.LifeRepository
import com.muslim.app.data.MuslimDatabase
import com.muslim.app.data.PlannerRepository
import com.muslim.app.data.UserPreferences
import com.muslim.app.focus.FocusRepository
import com.muslim.app.ui.MuslimApp
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.MuslimViewModelFactory
import com.muslim.app.ui.theme.MuslimTheme

class MainActivity : ComponentActivity() {
    companion object {
        const val EXTRA_OPEN_FOCUS = "open_focus"
    }

    private val factory: MuslimViewModelFactory by lazy {
        val db = MuslimDatabase.getInstance(applicationContext)
        MuslimViewModelFactory(
            context = applicationContext,
            dashboardRepository = DashboardRepository(db.dashboardDao()),
            planner = PlannerRepository(db.plannerDao()),
            life = LifeRepository(db.lifeDao()),
            inbox = InboxRepository(db.inboxDao()),
            preferences = UserPreferences(applicationContext),
            automationDao = db.automationDao(),
            focusRepository = FocusRepository(applicationContext, db)
        )
    }
    private val viewModel: MuslimViewModel by viewModels { factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIntent(intent)
        setContent {
            val settings by viewModel.settings.collectAsState()
            MuslimTheme(themeMode = settings.themeMode) {
                MuslimApp(viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(EXTRA_OPEN_FOCUS, false)) {
            intent.removeExtra(EXTRA_OPEN_FOCUS)
            viewModel.openRoute("focus")
        }
        if (intent.action == Intent.ACTION_SEND) {
            val type = intent.type.orEmpty()
            if (!type.startsWith("text/")) return
            val text = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim().orEmpty()
            if (text.isEmpty()) return
            val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT)?.trim().orEmpty()
            viewModel.importSharedMessage(text, subject)
            // Avoid importing the same shared text again on configuration changes.
            intent.removeExtra(Intent.EXTRA_TEXT)
        }
    }
}
