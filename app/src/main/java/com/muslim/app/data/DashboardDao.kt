package com.muslim.app.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DashboardDao {
    @Query("SELECT * FROM dashboards WHERE id = 1") fun observeDashboard(): Flow<DashboardEntity?>
    @Query("SELECT * FROM dashboard_widgets WHERE dashboardId = 1 ORDER BY position ASC") fun observeWidgets(): Flow<List<DashboardWidgetEntity>>
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertDashboard(dashboard: DashboardEntity)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertWidgets(widgets: List<DashboardWidgetEntity>)
    @Query("SELECT COUNT(*) FROM dashboard_widgets WHERE dashboardId = 1") suspend fun widgetCount(): Int
    @Query("UPDATE dashboards SET name = :name WHERE id = 1") suspend fun renameDashboard(name: String)
}
