package com.dev.victor.spaper.data.mapper

import com.dev.victor.spaper.data.remote.FlickrImageSize
import com.dev.victor.spaper.data.remote.FlickrImageUrls
import com.dev.victor.spaper.data.remote.dto.PhotoDto
import com.dev.victor.spaper.data.remote.dto.PhotosetDto
import com.dev.victor.spaper.domain.model.Album
import com.dev.victor.spaper.domain.model.Wallpaper

/** Maps a Flickr photo to a [Wallpaper], pre-resolving its image URLs. */
fun PhotoDto.toWallpaper(): Wallpaper = Wallpaper(
    id = id,
    title = title,
    thumbnailUrl = FlickrImageUrls.url(server, id, secret, FlickrImageSize.MEDIUM_800),
    largeUrl = FlickrImageUrls.url(server, id, secret, FlickrImageSize.LARGE_1024),
)

fun List<PhotoDto>.toWallpapers(): List<Wallpaper> = map(PhotoDto::toWallpaper)

/** Maps a Flickr photoset to an [Album], using its primary photo as the cover. */
fun PhotosetDto.toAlbum(): Album = Album(
    id = id,
    title = title.content,
    description = description.content,
    photoCount = photos,
    coverUrl = FlickrImageUrls.url(server, primary, secret, FlickrImageSize.MEDIUM_800),
)

fun List<PhotosetDto>.toAlbums(): List<Album> = map(PhotosetDto::toAlbum)
