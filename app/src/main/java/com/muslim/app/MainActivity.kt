package com.muslim.app
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.muslim.app.data.*
import com.muslim.app.ui.*
import com.muslim.app.ui.theme.MuslimTheme

class MainActivity:ComponentActivity() {
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        val db=MuslimDatabase.getInstance(applicationContext)
        val repository=DashboardRepository(db.dashboardDao())
        val planner=PlannerRepository(db.plannerDao())
        val preferences=UserPreferences(applicationContext)
        setContent {
            val vm:MuslimViewModel=viewModel(factory=MuslimViewModelFactory(repository,planner,preferences))
            MuslimTheme { MuslimApp(vm) }
        }
    }
}
