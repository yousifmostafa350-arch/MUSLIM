package com.muslim.app.data
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class DashboardRepository(private val dao: DashboardDao) {
    val dashboard: Flow<DashboardContent?> = combine(dao.observeDashboard(), dao.observeWidgets()) { entity, widgets ->
        entity?.let { DashboardContent(it, widgets) }
    }
    suspend fun initialize() {
        dao.insertDashboard(DashboardEntity())
        if (dao.widgetCount() == 0) dao.insertWidgets(DashboardDefaults.widgets)
    }
    suspend fun rename(name: String) { name.trim().takeIf { it.isNotEmpty() }?.let { dao.renameDashboard(it) } }
}
