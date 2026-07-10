package com.dev.victor.spaper.ui.theme

import androidx.compose.ui.graphics.Color
import com.dev.victor.spaper.domain.model.AccentColor

// Brand palette (blue, matching the launcher icon).
val Blue80 = Color(0xFF9FCBFF)
val Blue40 = Color(0xFF1E88E5)
val BlueGrey80 = Color(0xFFC2CBDA)
val BlueGrey40 = Color(0xFF4E5B6B)
val Teal80 = Color(0xFF80DEEA)
val Teal40 = Color(0xFF00838F)

// Accent swatches carried over from the legacy app's theme presets.
val AccentIndigo = Color(0xFF3F51B5)
val AccentTeal = Color(0xFF009688)
val AccentDeepPurple = Color(0xFF673AB7)
val AccentRed = Color(0xFFAE0000)
val AccentBlueGrey = Color(0xFF455A64)
val AccentDarkGrey = Color(0xFF424242)

/** The seed color for a user-selected accent, or null when [AccentColor.DYNAMIC] is picked. */
val AccentColor.seedColor: Color?
    get() = when (this) {
        AccentColor.DYNAMIC -> null
        AccentColor.INDIGO -> AccentIndigo
        AccentColor.TEAL -> AccentTeal
        AccentColor.DEEP_PURPLE -> AccentDeepPurple
        AccentColor.RED -> AccentRed
        AccentColor.BLUE_GREY -> AccentBlueGrey
        AccentColor.DARK_GREY -> AccentDarkGrey
    }
