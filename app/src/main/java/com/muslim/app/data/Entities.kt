package com.muslim.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dashboards")
data class DashboardEntity(@PrimaryKey val id: Int = 1, val name: String = "الرئيسية", val createdAt: Long = System.currentTimeMillis())

@Entity(tableName = "dashboard_widgets")
data class DashboardWidgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dashboardId: Int = 1,
    val title: String,
    val subtitle: String,
    val position: Int
)

data class DashboardContent(val dashboard: DashboardEntity, val widgets: List<DashboardWidgetEntity>)

object DashboardDefaults {
    val widgets = listOf(
        DashboardWidgetEntity(title="مهام اليوم", subtitle="مساحتك لتنظيم يومك", position=0),
        DashboardWidgetEntity(title="جلسة التركيز", subtitle="ابدأ بخطوة صغيرة", position=1),
        DashboardWidgetEntity(title="ورد القرآن", subtitle="تابع تقدمك اليومي", position=2)
    )
}
