package com.dev.victor.spaper.data.remote

import com.dev.victor.spaper.data.remote.dto.PhotosResponse
import com.dev.victor.spaper.data.remote.dto.PhotosetPhotosResponse
import com.dev.victor.spaper.data.remote.dto.PhotosetsResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Flickr REST API. `api_key`, `format=json` and `nojsoncallback=1` are attached to every request
 * by [FlickrApiKeyInterceptor], so methods here only declare the parameters that vary.
 *
 * Base URL: https://api.flickr.com/
 */
interface FlickrApi {

    /** `flickr.people.getPhotos` — all photos for a user (also used for "new" via [perPage]). */
    @GET("services/rest/?method=flickr.people.getPhotos")
    suspend fun getPhotos(
        @Query("user_id") userId: String,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 100,
        @Query("extras") extras: String = "original_format",
    ): PhotosResponse

    /** `flickr.photosets.getList` — the user's albums/categories. */
    @GET("services/rest/?method=flickr.photosets.getList")
    suspend fun getAlbums(
        @Query("user_id") userId: String,
    ): PhotosetsResponse

    /** `flickr.photosets.getPhotos` — photos inside one album. */
    @GET("services/rest/?method=flickr.photosets.getPhotos")
    suspend fun getAlbumPhotos(
        @Query("photoset_id") photosetId: String,
        @Query("user_id") userId: String,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 100,
        @Query("extras") extras: String = "original_format",
    ): PhotosetPhotosResponse
}
