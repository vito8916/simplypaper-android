package com.dev.victor.spaper.data.remote

/**
 * Builds Flickr static image URLs from a photo's `server`/`id`/`secret`.
 *
 * The legacy app scattered two inconsistent schemes across screens
 * (`farmN.static.flickr.com/...` and `live.staticflickr.com/...`). This is the single place that
 * knows the URL format; everything else uses pre-resolved URLs on the domain models.
 *
 * Format: `https://live.staticflickr.com/{server}/{id}_{secret}_{size}.jpg`
 * Size suffixes: https://www.flickr.com/services/api/misc.urls.html
 */
object FlickrImageUrls {

    fun url(server: String, id: String, secret: String, size: FlickrImageSize): String =
        "https://live.staticflickr.com/$server/${id}_${secret}${size.suffix}.jpg"
}

enum class FlickrImageSize(val suffix: String) {
    SMALL_320("_n"),
    MEDIUM_800("_c"),
    LARGE_1024("_b"),
    LARGE_2048("_k"),
}
