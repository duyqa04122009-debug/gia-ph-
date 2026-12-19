package com.familydynasty.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Navy = Color(0xFF0F2A44)
val Champagne = Color(0xFFE8D5A3)
val Cream = Color(0xFFFAF4E6)
val Gold = Color(0xFFC9A44C)
val Rose = Color(0xFFC95D63)

private val Scheme = lightColorScheme(
    primary = Navy,
    onPrimary = Cream,
    secondary = Gold,
    tertiary = Rose,
    background = Cream,
    onBackground = Navy,
    surface = Color.White,
    onSurface = Navy,
)

@Composable
fun FamilyDynastyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
