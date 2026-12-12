package com.example.gestionu.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Couleurs = lightColorScheme(
    primary = Color(0xFF173F73), onPrimary = Color.White,
    secondary = Color(0xFFF2B632), onSecondary = Color(0xFF1C2430),
    background = Color(0xFFF5F7FB), onBackground = Color(0xFF1C2430),
    surface = Color.White, onSurface = Color(0xFF1C2430)
)

private val Police = Typography(
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 24.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
)

@Composable
fun GestionUTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = Couleurs, typography = Police, content = content)