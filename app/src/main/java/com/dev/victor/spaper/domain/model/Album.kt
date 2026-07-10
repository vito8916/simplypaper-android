package com.dev.victor.spaper.domain.model

/**
 * A Flickr photoset presented as a wallpaper category.
 *
 * @property coverUrl thumbnail of the album's primary photo.
 * @property photoCount number of wallpapers in the album.
 */
data class Album(
    val id: String,
    val title: String,
    val description: String,
    val photoCount: Int,
    val coverUrl: String,
)
