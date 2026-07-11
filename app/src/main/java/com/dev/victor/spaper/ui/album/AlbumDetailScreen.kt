package com.dev.victor.spaper.ui.album

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dev.victor.spaper.R
import com.dev.victor.spaper.domain.model.Wallpaper
import com.dev.victor.spaper.ui.common.PageLoadingIndicator
import com.dev.victor.spaper.ui.common.WallpaperGridItem

/** Wallpapers inside a single album. */
@Composable
fun AlbumDetailScreen(
    onWallpaperClick: (Wallpaper) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AlbumDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val gridColumns by viewModel.gridColumns.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize()) {
        when (val state = uiState) {
            is AlbumDetailUiState.Loading -> {
                PageLoadingIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is AlbumDetailUiState.Error -> {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(text = stringResource(R.string.error_loading_wallpapers), style = MaterialTheme.typography.bodyLarge)
                    Button(onClick = viewModel::loadWallpapers) { Text(stringResource(R.string.retry)) }
                }
            }
            is AlbumDetailUiState.Success -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumns),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.wallpapers, key = Wallpaper::id) { wallpaper ->
                        WallpaperGridItem(
                            imageUrl = wallpaper.thumbnailUrl,
                            contentDescription = wallpaper.title,
                            onClick = { onWallpaperClick(wallpaper) },
                        )
                    }
                }
            }
        }
    }
}
