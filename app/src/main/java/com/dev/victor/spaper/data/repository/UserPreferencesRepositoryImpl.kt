package com.dev.victor.spaper.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dev.victor.spaper.domain.model.AccentColor
import com.dev.victor.spaper.domain.model.GRID_COLUMNS_RANGE
import com.dev.victor.spaper.domain.model.ThemeMode
import com.dev.victor.spaper.domain.model.UserPreferences
import com.dev.victor.spaper.domain.repository.UserPreferencesRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.map

@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : UserPreferencesRepository {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
    }

    override val userPreferences = dataStore.data.map { preferences ->
        UserPreferences(
            themeMode = preferences[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            accentColor = preferences[Keys.ACCENT_COLOR]?.let { runCatching { AccentColor.valueOf(it) }.getOrNull() }
                ?: AccentColor.DYNAMIC,
            gridColumns = preferences[Keys.GRID_COLUMNS]?.coerceIn(GRID_COLUMNS_RANGE.first, GRID_COLUMNS_RANGE.last)
                ?: GRID_COLUMNS_RANGE.first,
        )
    }

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = themeMode.name }
    }

    override suspend fun setAccentColor(accentColor: AccentColor) {
        dataStore.edit { it[Keys.ACCENT_COLOR] = accentColor.name }
    }

    override suspend fun setGridColumns(gridColumns: Int) {
        dataStore.edit {
            it[Keys.GRID_COLUMNS] = gridColumns.coerceIn(GRID_COLUMNS_RANGE.first, GRID_COLUMNS_RANGE.last)
        }
    }
}
