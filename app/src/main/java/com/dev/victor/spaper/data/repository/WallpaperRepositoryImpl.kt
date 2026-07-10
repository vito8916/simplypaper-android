package com.dev.victor.spaper.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.dev.victor.spaper.data.mapper.toAlbums
import com.dev.victor.spaper.data.mapper.toWallpapers
import com.dev.victor.spaper.data.paging.WallpaperPagingSource
import com.dev.victor.spaper.data.remote.FlickrApi
import com.dev.victor.spaper.di.FlickrUserId
import com.dev.victor.spaper.di.IoDispatcher
import com.dev.victor.spaper.domain.model.Album
import com.dev.victor.spaper.domain.model.Wallpaper
import com.dev.victor.spaper.domain.repository.WallpaperRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

@Singleton
class WallpaperRepositoryImpl @Inject constructor(
    private val api: FlickrApi,
    @param:FlickrUserId private val userId: String,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : WallpaperRepository {

    override fun getWallpapersPaged(albumId: String?, pageSize: Int): Flow<PagingData<Wallpaper>> =
        Pager(
            config = PagingConfig(pageSize = pageSize, enablePlaceholders = false),
            pagingSourceFactory = { WallpaperPagingSource(api, userId, albumId) },
        ).flow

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
