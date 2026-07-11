package com.dev.victor.spaper.domain.model

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val gridColumns: Int = 2,
    val hasCompletedOnboarding: Boolean = false,
)

val GRID_COLUMNS_RANGE = 2..5
