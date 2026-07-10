package com.dev.victor.spaper.data.repository

import com.dev.victor.spaper.data.mapper.toAlbums
import com.dev.victor.spaper.data.mapper.toWallpapers
import com.dev.victor.spaper.data.remote.FlickrApi
import com.dev.victor.spaper.di.FlickrUserId
import com.dev.victor.spaper.di.IoDispatcher
import com.dev.victor.spaper.domain.model.Album
import com.dev.victor.spaper.domain.model.Wallpaper
import com.dev.victor.spaper.domain.repository.WallpaperRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WallpaperRepositoryImpl @Inject constructor(
    private val api: FlickrApi,
    @param:FlickrUserId private val userId: String,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : WallpaperRepository {

    override suspend fun getAllWallpapers(page: Int, perPage: Int): List<Wallpaper> =
        withContext(ioDispatcher) {
            api.getPhotos(userId = userId, page = page, perPage = perPage)
                .photos?.photo.orEmpty().toWallpapers()
        }

    override suspend fun getNewWallpapers(count: Int): List<Wallpaper> =
        withContext(ioDispatcher) {
            api.getPhotos(userId = userId, page = 1, perPage = count)
                .photos?.photo.orEmpty().toWallpapers()
        }

    override suspend fun getAlbums(): List<Album> =
        withContext(ioDispatcher) {
            api.getAlbums(userId = userId)
                .photosets?.photoset.orEmpty().toAlbums()
        }

    override suspend fun getAlbumWallpapers(albumId: String): List<Wallpaper> =
        withContext(ioDispatcher) {
            api.getAlbumPhotos(photosetId = albumId, userId = userId)
                .photoset?.photo.orEmpty().toWallpapers()
        }
}
