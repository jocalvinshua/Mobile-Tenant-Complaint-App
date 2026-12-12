package com.example.tenantcomplaintapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val KostPrimary = Color(0xFF1B6B5A)       // Hijau teal tenang
val KostOnPrimary = Color(0xFFFFFFFF)
val KostSecondary = Color(0xFFE07A5F)     // Terakota hangat
val KostBackground = Color(0xFFF6F8F7)
val KostSurface = Color(0xFFFFFFFF)
val KostError = Color(0xFFBA1A1A)

// Warna indikator status komplain
val StatusPendingColor = Color(0xFFD97706)    // Belum Dikerjakan
val StatusInProgressColor = Color(0xFF2563EB) // Sedang Dikerjakan
val StatusDoneColor = Color(0xFF15803D)       // Sudah Selesai

private val KostCareColorScheme = lightColorScheme(
    primary = KostPrimary,
    onPrimary = KostOnPrimary,
    secondary = KostSecondary,
    background = KostBackground,
    surface = KostSurface,
    error = KostError
)

private val KostCareTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp
    )
)

@Composable
fun KostCareTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KostCareColorScheme,
        typography = KostCareTypography,
        content = content
    )
}
