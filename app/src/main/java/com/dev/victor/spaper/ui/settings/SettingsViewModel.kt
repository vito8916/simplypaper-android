package com.dev.victor.spaper.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.victor.spaper.domain.model.AccentColor
import com.dev.victor.spaper.domain.model.ThemeMode
import com.dev.victor.spaper.domain.model.UserPreferences
import com.dev.victor.spaper.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    val userPreferences: StateFlow<UserPreferences> = userPreferencesRepository.userPreferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences(),
        )

    fun onThemeModeSelected(themeMode: ThemeMode) {
        viewModelScope.launch { userPreferencesRepository.setThemeMode(themeMode) }
    }

    fun onAccentColorSelected(accentColor: AccentColor) {
        viewModelScope.launch { userPreferencesRepository.setAccentColor(accentColor) }
    }

    fun onGridColumnsChanged(gridColumns: Int) {
        viewModelScope.launch { userPreferencesRepository.setGridColumns(gridColumns) }
    }
}
