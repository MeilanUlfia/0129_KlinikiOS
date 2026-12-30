package com.example.klinikios.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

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

// Tema aplikasi selalu terang dengan warna tetap, tidak mengikuti mode gelap perangkat
@Composable
fun KlinikiOSTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}