package com.dev.victor.spaper.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Envelope for `flickr.photosets.getList` (the Categories feed). */
@Serializable
data class PhotosetsResponse(
    val photosets: PhotosetsPage? = null,
    val stat: String? = null,
)

@Serializable
data class PhotosetsPage(
    val photoset: List<PhotosetDto> = emptyList(),
)

@Serializable
data class PhotosetDto(
    val id: String,
    val primary: String = "",
    val secret: String = "",
    val server: String = "",
    val farm: Int = 0,
    val photos: Int = 0,
    val title: ContentDto = ContentDto(),
    val description: ContentDto = ContentDto(),
)

/** Flickr wraps some text values as `{ "_content": "..." }`. */
@Serializable
data class ContentDto(
    @SerialName("_content") val content: String = "",
)
