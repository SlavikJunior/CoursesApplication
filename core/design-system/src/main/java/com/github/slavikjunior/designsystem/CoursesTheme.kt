package com.github.slavikjunior.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val colorScheme = darkColorScheme(
    primary = CoursesColors.primary,
    background = CoursesColors.background,
    surface = CoursesColors.cardBackground,
)

@Composable
fun CoursesApplicationTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
