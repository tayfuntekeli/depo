package com.malkabul.takip.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PrimaryTeal = Color(0xFF0F4C5C)
val SecondaryTeal = Color(0xFF1B9AAA)
val AccentAmber = Color(0xFFE07A5F)
val OkGreen = Color(0xFF2E7D32)
val ErrRed = Color(0xFFC62828)
val SurfaceBg = Color(0xFFF4F6F8)

private val AppColorScheme = lightColorScheme(
    primary = PrimaryTeal,
    secondary = SecondaryTeal,
    tertiary = AccentAmber,
    background = SurfaceBg,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF1A202C),
    onSurface = Color(0xFF1A202C)
)

@Composable
fun MalKabulTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        content = content
    )
}
