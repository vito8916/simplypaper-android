package com.dev.victor.spaper.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.dev.victor.spaper.data.mapper.toWallpapers
import com.dev.victor.spaper.data.remote.FlickrApi
import com.dev.victor.spaper.domain.model.Wallpaper
import java.io.IOException
import retrofit2.HttpException

/**
 * Pages through Flickr wallpapers one page at a time — `flickr.people.getPhotos` for the full
 * feed, or `flickr.photosets.getPhotos` for a single album when [albumId] is set.
 */
class WallpaperPagingSource(
    private val api: FlickrApi,
    private val userId: String,
    private val albumId: String? = null,
) : PagingSource<Int, Wallpaper>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Wallpaper> {
        val page = params.key ?: 1
        return try {
            val (wallpapers, totalPages) = if (albumId == null) {
                val photosPage = api.getPhotos(userId = userId, page = page, perPage = params.loadSize).photos
                photosPage?.photo.orEmpty().toWallpapers() to (photosPage?.pages ?: 0)
            } else {
                val photosetPage = api.getAlbumPhotos(
                    photosetId = albumId,
                    userId = userId,
                    page = page,
                    perPage = params.loadSize,
                ).photoset
                photosetPage?.photo.orEmpty().toWallpapers() to (photosetPage?.pages ?: 0)
            }
            val hasMorePages = wallpapers.isNotEmpty() && (totalPages <= 0 || page < totalPages)
            LoadResult.Page(
                data = wallpapers,
                prevKey = if (page <= 1) null else page - 1,
                nextKey = if (hasMorePages) page + 1 else null,
            )
        } catch (e: IOException) {
            LoadResult.Error(e)
        } catch (e: HttpException) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Wallpaper>): Int? {
        val anchorPosition = state.anchorPosition ?: return null
        val anchorPage = state.closestPageToPosition(anchorPosition) ?: return null
        return anchorPage.prevKey?.plus(1) ?: anchorPage.nextKey?.minus(1)
    }
}
