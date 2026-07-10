package com.dev.victor.spaper.ui.album

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.victor.spaper.domain.model.GRID_COLUMNS_RANGE
import com.dev.victor.spaper.domain.model.Wallpaper
import com.dev.victor.spaper.domain.repository.UserPreferencesRepository
import com.dev.victor.spaper.domain.repository.WallpaperRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException

sealed interface AlbumDetailUiState {
    data object Loading : AlbumDetailUiState
    data class Success(val wallpapers: List<Wallpaper>) : AlbumDetailUiState
    data object Error : AlbumDetailUiState
}

@HiltViewModel
class AlbumDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val wallpaperRepository: WallpaperRepository,
    userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val albumId: String = checkNotNull(savedStateHandle["albumId"])

    private val _uiState = MutableStateFlow<AlbumDetailUiState>(AlbumDetailUiState.Loading)
    val uiState: StateFlow<AlbumDetailUiState> = _uiState.asStateFlow()

    val gridColumns: StateFlow<Int> = userPreferencesRepository.userPreferences
        .map { it.gridColumns }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = GRID_COLUMNS_RANGE.first,
        )

    init {
        loadWallpapers()
    }

    fun loadWallpapers() {
        viewModelScope.launch {
            _uiState.value = AlbumDetailUiState.Loading
            _uiState.value = try {
                AlbumDetailUiState.Success(wallpaperRepository.getAlbumWallpapers(albumId))
            } catch (e: IOException) {
                AlbumDetailUiState.Error
            } catch (e: HttpException) {
                AlbumDetailUiState.Error
            }
        }
    }
}
