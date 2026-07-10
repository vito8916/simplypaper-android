package com.dev.victor.spaper.data.remote.dto

import kotlinx.serialization.Serializable

/** Envelope for `flickr.people.getPhotos` (the All / New feeds). */
@Serializable
data class PhotosResponse(
    val photos: PhotosPage? = null,
    val stat: String? = null,
)

@Serializable
data class PhotosPage(
    val page: Int = 0,
    val pages: Int = 0,
    val perpage: Int = 0,
    val photo: List<PhotoDto> = emptyList(),
)
