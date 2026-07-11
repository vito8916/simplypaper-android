package com.dev.victor.spaper.ui.downloads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.victor.spaper.domain.model.GRID_COLUMNS_RANGE
import com.dev.victor.spaper.domain.model.Wallpaper
import com.dev.victor.spaper.domain.repository.DownloadsRepository
import com.dev.victor.spaper.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DownloadsUiState {
    data object Loading : DownloadsUiState
    data class Success(val wallpapers: List<Wallpaper>) : DownloadsUiState
    data object Error : DownloadsUiState
}

@HiltViewModel
class DownloadsViewModel @Inject constructor(
    private val downloadsRepository: DownloadsRepository,
    userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DownloadsUiState>(DownloadsUiState.Loading)
    val uiState: StateFlow<DownloadsUiState> = _uiState.asStateFlow()

    val gridColumns: StateFlow<Int> = userPreferencesRepository.userPreferences
        .map { it.gridColumns }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = GRID_COLUMNS_RANGE.first,
        )

    init {
        refresh()
    }

    /** Re-queries MediaStore; called on init and whenever the screen re-enters composition, since files may have been added elsewhere. */
    fun refresh() {
        viewModelScope.launch {
            _uiState.value = DownloadsUiState.Loading
            _uiState.value = runCatching { downloadsRepository.getDownloads() }
                .fold(
                    onSuccess = { DownloadsUiState.Success(it) },
                    onFailure = { DownloadsUiState.Error },
                )
        }
    }
}
