package com.dev.victor.spaper.domain.repository

import com.dev.victor.spaper.domain.model.AccentColor
import com.dev.victor.spaper.domain.model.ThemeMode
import com.dev.victor.spaper.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val userPreferences: Flow<UserPreferences>

    suspend fun setThemeMode(themeMode: ThemeMode)

    suspend fun setAccentColor(accentColor: AccentColor)

    suspend fun setGridColumns(gridColumns: Int)
}
