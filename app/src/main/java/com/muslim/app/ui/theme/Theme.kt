package com.muslim.app.ui.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val colors = darkColorScheme(
    primary=Color(0xFF7895FF), secondary=Color(0xFFAA8BFF),
    background=Color(0xFF090E1B), surface=Color(0xFF141B2D),
    surfaceVariant=Color(0xFF202A40), primaryContainer=Color(0xFF202C50),
    onPrimaryContainer=Color(0xFFF4F6FC), onBackground=Color(0xFFF4F6FC),
    onSurface=Color(0xFFF4F6FC), onSurfaceVariant=Color(0xFFABB5CC)
)
@Composable fun MuslimTheme(content: @Composable () -> Unit) { MaterialTheme(colorScheme=colors, content=content) }
