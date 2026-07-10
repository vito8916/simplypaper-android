package com.dev.victor.spaper.domain.repository

import com.dev.victor.spaper.domain.model.Album
import com.dev.victor.spaper.domain.model.Wallpaper

/**
 * Single source of truth for wallpaper data. Implementations run off the main thread and throw
 * on network/parse failures; callers (ViewModels) translate exceptions into UI error state.
 */
interface WallpaperRepository {

    /** All wallpapers for the configured Flickr account (the "Todas"/"All" tab). */
    suspend fun getAllWallpapers(page: Int = 1, perPage: Int = 100): List<Wallpaper>

    /** The most recently uploaded wallpapers (the "Nuevas"/"New" tab). */
    suspend fun getNewWallpapers(count: Int = 10): List<Wallpaper>

    /** All albums/categories (the "Categorías"/"Categories" tab). */
    suspend fun getAlbums(): List<Album>

    /** Wallpapers inside a single album/category. */
    suspend fun getAlbumWallpapers(albumId: String): List<Wallpaper>
}
