package com.dev.victor.spaper.domain.repository

import androidx.paging.PagingData
import com.dev.victor.spaper.domain.model.Album
import com.dev.victor.spaper.domain.model.Wallpaper
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for wallpaper data. Implementations run off the main thread and throw
 * on network/parse failures; callers (ViewModels) translate exceptions into UI error state.
 */
interface WallpaperRepository {

    /**
     * Infinite-scrolling stream of wallpapers. Pass [albumId] to scope the stream to a single
     * album/collection; leave it null for the full Flickr feed.
     */
    fun getWallpapersPaged(albumId: String? = null, pageSize: Int = 30): Flow<PagingData<Wallpaper>>

    /** All albums/collections. */
    suspend fun getAlbums(): List<Album>

    /** Wallpapers inside a single album. */
    suspend fun getAlbumWallpapers(albumId: String): List<Wallpaper>
}
