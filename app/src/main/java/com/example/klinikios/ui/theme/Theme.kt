package com.example.klinikios.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.dimensionResource
import com.example.klinikios.R

private val LightColorScheme = lightColorScheme(
    primary = Biru,
    onPrimary = Putih,
    primaryContainer = BiruMuda,
    onPrimaryContainer = BiruTua,
    secondary = GrafitMuda,
    onSecondary = Putih,
    secondaryContainer = AbuPemisah,
    onSecondaryContainer = Grafit,
    background = LatarTerang,
    onBackground = Grafit,
    surface = Putih,
    onSurface = Grafit,
    surfaceVariant = AbuPemisah,
    onSurfaceVariant = AbuTeks,
    surfaceContainerLowest = Putih,
    surfaceContainerLow = Permukaan1,
    surfaceContainer = Permukaan2,
    surfaceContainerHigh = Permukaan3,
    surfaceContainerHighest = AbuPemisah,
    outline = AbuGaris,
    outlineVariant = AbuPemisah,
    error = MerahGalat
)

// Tema aplikasi selalu terang dengan warna tetap dan sudut membulat dari dimens
@Composable
fun KlinikiOSTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(dimensionResource(R.dimen.sudut_ekstra_kecil)),
            small = RoundedCornerShape(dimensionResource(R.dimen.sudut_kecil)),
            medium = RoundedCornerShape(dimensionResource(R.dimen.sudut_sedang)),
            large = RoundedCornerShape(dimensionResource(R.dimen.sudut_besar)),
            extraLarge = RoundedCornerShape(dimensionResource(R.dimen.sudut_ekstra_besar))
        ),
        content = content
    )
}