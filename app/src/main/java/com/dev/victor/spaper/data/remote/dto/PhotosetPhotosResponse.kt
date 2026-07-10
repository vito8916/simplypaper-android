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
    val photo: List<PhotoDto> = emptyList(),
)
