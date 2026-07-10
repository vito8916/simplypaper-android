package com.dev.victor.spaper.domain.model

/**
 * A single wallpaper. URLs are pre-resolved by the data layer so the UI never has to know about
 * Flickr's URL scheme (see `data/remote/FlickrImageUrls.kt`).
 *
 * @property thumbnailUrl medium image used in grids.
 * @property largeUrl large image used in the fullscreen viewer / set-wallpaper flow.
 */
data class Wallpaper(
    val id: String,
    val title: String,
    val thumbnailUrl: String,
    val largeUrl: String,
)
