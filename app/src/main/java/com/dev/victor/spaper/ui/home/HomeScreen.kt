package com.dev.victor.spaper.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LoadingIndicator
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
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.dev.victor.spaper.R
import com.dev.victor.spaper.domain.model.Album
import com.dev.victor.spaper.domain.model.Wallpaper
import com.dev.victor.spaper.ui.common.WallpaperGridItem

/**
 * Infinite-scrolling grid of Flickr wallpapers, optionally filtered to a single album. Tapping a
 * wallpaper to view it fullscreen lands in Phase 4.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeScreen(modifier: Modifier = Modifier, viewModel: HomeViewModel = hiltViewModel()) {
    val wallpapers = viewModel.wallpapers.collectAsLazyPagingItems()
    val gridColumns by viewModel.gridColumns.collectAsStateWithLifecycle()
    val albums by viewModel.albums.collectAsStateWithLifecycle()
    val selectedAlbumId by viewModel.selectedAlbumId.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        if (albums.isNotEmpty()) {
            AlbumFilterRow(
                albums = albums,
                selectedAlbumId = selectedAlbumId,
                onAlbumSelected = viewModel::onAlbumSelected,
            )
        }
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            when {
                wallpapers.loadState.refresh is LoadState.Loading && wallpapers.itemCount == 0 -> {
                    LoadingIndicator(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(84.dp)
                    )
                }
                wallpapers.loadState.refresh is LoadState.Error && wallpapers.itemCount == 0 -> {
                    ErrorState(
                        modifier = Modifier.align(Alignment.Center),
                        onRetry = wallpapers::retry,
                    )
                }
                else -> {
                    WallpaperGrid(wallpapers = wallpapers, gridColumns = gridColumns)
                }
            }
        }
    }
}

@Composable
private fun AlbumFilterRow(
    albums: List<Album>,
    selectedAlbumId: String?,
    onAlbumSelected: (String?) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        item(key = "all") {
            FilterChip(
                selected = selectedAlbumId == null,
                onClick = { onAlbumSelected(null) },
                label = { Text(stringResource(R.string.filter_all)) },
            )
        }
        items(albums, key = Album::id) { album ->
            FilterChip(
                selected = selectedAlbumId == album.id,
                onClick = { onAlbumSelected(album.id) },
                label = { Text(album.title) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun WallpaperGrid(wallpapers: LazyPagingItems<Wallpaper>, gridColumns: Int) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(gridColumns),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(count = wallpapers.itemCount, key = wallpapers.itemKey { it.id }) { index ->
            val wallpaper = wallpapers[index]
            if (wallpaper != null) {
                WallpaperGridItem(
                    imageUrl = wallpaper.thumbnailUrl,
                    contentDescription = wallpaper.title,
                )
            }
        }

        if (wallpapers.loadState.append is LoadState.Loading) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    LoadingIndicator(modifier = Modifier.size(84.dp))
                }
            }
        }
    }
}

@Composable
private fun ErrorState(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = stringResource(R.string.error_loading_wallpapers), style = MaterialTheme.typography.bodyLarge)
        Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
    }
}
