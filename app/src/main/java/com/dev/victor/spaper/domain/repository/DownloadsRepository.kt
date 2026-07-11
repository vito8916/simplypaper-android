package com.dev.victor.spaper.domain.repository

import com.dev.victor.spaper.domain.model.Wallpaper

/** Wallpapers previously saved to `Pictures/SimplyPaper` via [com.dev.victor.spaper.data.download.WallpaperDownloader]. */
interface DownloadsRepository {

    /** Downloaded wallpapers, newest first. */
    suspend fun getDownloads(): List<Wallpaper>
}
