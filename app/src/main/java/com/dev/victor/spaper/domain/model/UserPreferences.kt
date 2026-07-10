package com.dev.victor.spaper.domain.model

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class AccentColor {
    DYNAMIC,
    INDIGO,
    TEAL,
    DEEP_PURPLE,
    RED,
    BLUE_GREY,
    DARK_GREY,
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentColor: AccentColor = AccentColor.DYNAMIC,
    val gridColumns: Int = 2,
)

val GRID_COLUMNS_RANGE = 2..5
