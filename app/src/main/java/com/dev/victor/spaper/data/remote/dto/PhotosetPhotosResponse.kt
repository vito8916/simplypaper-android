package com.dev.victor.spaper.data.remote.dto

import kotlinx.serialization.Serializable

/** Envelope for `flickr.photosets.getPhotos` (photos inside one album). */
@Serializable
data class PhotosetPhotosResponse(
    val photoset: PhotosetPhotosPage? = null,
    val stat: String? = null,
)

@Serializable
data class PhotosetPhotosPage(
    val id: String = "",
    val title: String = "",
    val page: Int = 0,
    val pages: Int = 0,
    val perpage: Int = 0,
    val photo: List<PhotoDto> = emptyList(),
)
