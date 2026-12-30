package com.muslim.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(arabic:Boolean,compact:Boolean,onLanguageChange:(String)->Unit,onCompactChange:(Boolean)->Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(18.dp)) {
        Text(if(arabic) "الإعدادات" else "Settings",style=MaterialTheme.typography.headlineMedium)
        Text(if(arabic) "اللغة" else "Language",style=MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            FilterChip(selected=arabic,onClick={onLanguageChange("ar")},label={Text("العربية")})
            FilterChip(selected=!arabic,onClick={onLanguageChange("en")},label={Text("English")})
        }
        HorizontalDivider()
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(if(arabic) "لوحة مختصرة" else "Compact dashboard",style=MaterialTheme.typography.titleMedium)
                Text(if(arabic) "تقليل المسافات بين البطاقات" else "Reduce spacing between cards",style=MaterialTheme.typography.bodySmall)
            }
            Switch(checked=compact,onCheckedChange=onCompactChange)
        }
        HorizontalDivider()
        Text(if(arabic) "الإصدار 0.1.0 · المرحلة الأولى" else "Version 0.1.0 · Phase 1",color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun SectionScreen(title:String,description:String) {
    Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text(title,style=MaterialTheme.typography.headlineMedium)
        Text(description,style=MaterialTheme.typography.bodyLarge,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
