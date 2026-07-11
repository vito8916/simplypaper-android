package com.dev.victor.spaper.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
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
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
    }

    override val userPreferences = dataStore.data.map { preferences ->
        UserPreferences(
            themeMode = preferences[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            gridColumns = preferences[Keys.GRID_COLUMNS]?.coerceIn(GRID_COLUMNS_RANGE.first, GRID_COLUMNS_RANGE.last)
                ?: GRID_COLUMNS_RANGE.first,
            hasCompletedOnboarding = preferences[Keys.HAS_COMPLETED_ONBOARDING] ?: false,
        )
    }

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = themeMode.name }
    }

    override suspend fun setGridColumns(gridColumns: Int) {
        dataStore.edit {
            it[Keys.GRID_COLUMNS] = gridColumns.coerceIn(GRID_COLUMNS_RANGE.first, GRID_COLUMNS_RANGE.last)
        }
    }

    override suspend fun setOnboardingCompleted() {
        dataStore.edit { it[Keys.HAS_COMPLETED_ONBOARDING] = true }
    }
}
