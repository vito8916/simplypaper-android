package com.dev.victor.spaper.ui.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.victor.spaper.domain.model.Album
import com.dev.victor.spaper.domain.repository.WallpaperRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

sealed interface CollectionsUiState {
    data object Loading : CollectionsUiState
    data class Success(val albums: List<Album>) : CollectionsUiState
    data object Error : CollectionsUiState
}

@HiltViewModel
class CollectionsViewModel @Inject constructor(
    private val wallpaperRepository: WallpaperRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<CollectionsUiState>(CollectionsUiState.Loading)
    val uiState: StateFlow<CollectionsUiState> = _uiState.asStateFlow()

    init {
        loadAlbums()
    }

    fun loadAlbums() {
        viewModelScope.launch {
            _uiState.value = CollectionsUiState.Loading
            _uiState.value = try {
                CollectionsUiState.Success(wallpaperRepository.getAlbums())
            } catch (e: IOException) {
                CollectionsUiState.Error
            } catch (e: HttpException) {
                CollectionsUiState.Error
            }
        }
    }
}
