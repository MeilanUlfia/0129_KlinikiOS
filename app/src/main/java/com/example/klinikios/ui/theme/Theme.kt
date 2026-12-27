package com.example.klinikios.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = BiruTerang,
    onPrimary = BiruTua,
    primaryContainer = Biru,
    onPrimaryContainer = Color.White,
    secondary = AbuBiruMuda,
    background = LatarGelap,
    surface = PermukaanGelap
)

private val LightColorScheme = lightColorScheme(
    primary = Biru,
    onPrimary = Color.White,
    primaryContainer = BiruMuda,
    onPrimaryContainer = BiruTua,
    secondary = AbuBiru,
    secondaryContainer = AbuBiruMuda,
    background = LatarTerang,
    surface = Color.White,
    surfaceVariant = PermukaanBiru4,
    onSurfaceVariant = TeksAbu,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = PermukaanBiru1,
    surfaceContainer = PermukaanBiru2,
    surfaceContainerHigh = PermukaanBiru3,
    surfaceContainerHighest = PermukaanBiru4
)

// Tema aplikasi dengan warna biru tetap, tanpa warna dinamis dari wallpaper
@Composable
fun KlinikiOSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}