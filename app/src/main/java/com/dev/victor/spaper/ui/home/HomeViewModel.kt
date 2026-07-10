package com.dev.victor.spaper.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.dev.victor.spaper.domain.model.Album
import com.dev.victor.spaper.domain.model.GRID_COLUMNS_RANGE
import com.dev.victor.spaper.domain.model.Wallpaper
import com.dev.victor.spaper.domain.repository.UserPreferencesRepository
import com.dev.victor.spaper.domain.repository.WallpaperRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val wallpaperRepository: WallpaperRepository,
    userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val _selectedAlbumId = MutableStateFlow<String?>(null)
    val selectedAlbumId: StateFlow<String?> = _selectedAlbumId.asStateFlow()

    private val _albums = MutableStateFlow<List<Album>>(emptyList())
    val albums: StateFlow<List<Album>> = _albums.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val wallpapers: Flow<PagingData<Wallpaper>> = _selectedAlbumId
        .flatMapLatest { albumId -> wallpaperRepository.getWallpapersPaged(albumId = albumId) }
        .cachedIn(viewModelScope)

    val gridColumns: StateFlow<Int> = userPreferencesRepository.userPreferences
        .map { it.gridColumns }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = GRID_COLUMNS_RANGE.first,
        )

    init {
        viewModelScope.launch {
            _albums.value = runCatching { wallpaperRepository.getAlbums() }.getOrDefault(emptyList())
        }
    }

    fun onAlbumSelected(albumId: String?) {
        _selectedAlbumId.value = albumId
    }
}
