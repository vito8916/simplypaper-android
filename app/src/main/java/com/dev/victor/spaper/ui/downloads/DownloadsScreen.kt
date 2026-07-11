package com.dev.victor.spaper.ui.downloads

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
import androidx.compose.runtime.LaunchedEffect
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

/** Grid of wallpapers previously saved to `Pictures/SimplyPaper`, read from MediaStore. */
@Composable
fun DownloadsScreen(
    onWallpaperClick: (Wallpaper) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DownloadsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val gridColumns by viewModel.gridColumns.collectAsStateWithLifecycle()

    // Re-query on every visit: a download made elsewhere in the app since the last visit
    // wouldn't otherwise show up, since the ViewModel (and its last-loaded state) can survive
    // across tab switches.
    LaunchedEffect(Unit) { viewModel.refresh() }

    Box(modifier = modifier.fillMaxSize()) {
        when (val state = uiState) {
            is DownloadsUiState.Loading -> {
                PageLoadingIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is DownloadsUiState.Error -> {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(text = stringResource(R.string.error_loading_downloads), style = MaterialTheme.typography.bodyLarge)
                    Button(onClick = viewModel::refresh) { Text(stringResource(R.string.retry)) }
                }
            }
            is DownloadsUiState.Success -> {
                if (state.wallpapers.isEmpty()) {
                    Text(
                        text = stringResource(R.string.downloads_empty_body),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    )
                } else {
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
}
