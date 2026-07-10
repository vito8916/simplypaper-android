package com.dev.victor.spaper.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * A single photo as returned by `flickr.people.getPhotos` and `flickr.photosets.getPhotos`.
 *
 * Flickr is inconsistent about number-vs-string encoding, so the JSON parser is configured with
 * `isLenient = true` (see NetworkModule) to accept e.g. `"farm": 5` or `"farm": "5"`.
 */
@Serializable
data class PhotoDto(
    val id: String,
    val secret: String = "",
    val server: String = "",
    val farm: Int = 0,
    val title: String = "",
)
