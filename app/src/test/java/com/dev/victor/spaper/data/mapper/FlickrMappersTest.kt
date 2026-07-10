package com.dev.victor.spaper.data.mapper

import com.dev.victor.spaper.data.remote.dto.PhotosResponse
import com.dev.victor.spaper.data.remote.dto.PhotosetPhotosResponse
import com.dev.victor.spaper.data.remote.dto.PhotosetsResponse
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Verifies that real-shaped Flickr JSON decodes with the app's lenient [Json] config and maps to
 * the domain models with correctly built image URLs. Mirrors the parser config in NetworkModule.
 */
class FlickrMappersTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    @Test
    fun `people_getPhotos maps to wallpapers with live_staticflickr urls`() {
        val body = """
            {
              "photos": {
                "page": 1, "pages": 3, "perpage": 100, "total": 250,
                "photo": [
                  {
                    "id": "52530", "owner": "134427773@N06", "secret": "abc123",
                    "server": "65535", "farm": 66, "title": "Sunset",
                    "ispublic": 1, "isfriend": 0, "isfamily": 0,
                    "originalsecret": "zzz", "originalformat": "jpg"
                  }
                ]
              },
              "stat": "ok"
            }
        """.trimIndent()

        val wallpapers = json.decodeFromString<PhotosResponse>(body)
            .photos?.photo.orEmpty().toWallpapers()

        assertEquals(1, wallpapers.size)
        val w = wallpapers.first()
        assertEquals("52530", w.id)
        assertEquals("Sunset", w.title)
        assertEquals("https://live.staticflickr.com/65535/52530_abc123_c.jpg", w.thumbnailUrl)
        assertEquals("https://live.staticflickr.com/65535/52530_abc123_b.jpg", w.largeUrl)
    }

    @Test
    fun `photosets_getList maps to albums using primary photo as cover`() {
        val body = """
            {
              "photosets": {
                "cancreate": 1, "page": 1, "pages": 1, "perpage": 30, "total": 1,
                "photoset": [
                  {
                    "id": "7215767", "primary": "52530", "secret": "def456",
                    "server": "65535", "farm": 66, "photos": 12, "videos": 0,
                    "title": { "_content": "Minimal" },
                    "description": { "_content": "Clean shots" },
                    "count_views": "10"
                  }
                ]
              },
              "stat": "ok"
            }
        """.trimIndent()

        val albums = json.decodeFromString<PhotosetsResponse>(body)
            .photosets?.photoset.orEmpty().toAlbums()

        assertEquals(1, albums.size)
        val a = albums.first()
        assertEquals("7215767", a.id)
        assertEquals("Minimal", a.title)
        assertEquals("Clean shots", a.description)
        assertEquals(12, a.photoCount)
        assertEquals("https://live.staticflickr.com/65535/52530_def456_c.jpg", a.coverUrl)
    }

    @Test
    fun `photosets_getList tolerates photo count encoded as a string`() {
        // Flickr sometimes returns numbers as quoted strings; isLenient must accept it.
        val body = """
            {
              "photosets": {
                "photoset": [
                  {
                    "id": "1", "primary": "2", "secret": "s", "server": "srv", "farm": "9",
                    "photos": "7",
                    "title": { "_content": "T" }, "description": { "_content": "D" }
                  }
                ]
              }
            }
        """.trimIndent()

        val album = json.decodeFromString<PhotosetsResponse>(body)
            .photosets?.photoset.orEmpty().toAlbums().first()

        assertEquals(7, album.photoCount)
    }

    @Test
    fun `photosets_getPhotos maps album photos to wallpapers`() {
        val body = """
            {
              "photoset": {
                "id": "7215767", "primary": "52530", "owner": "134427773@N06",
                "page": 1, "per_page": 500, "perpage": 500, "pages": 1, "total": 1,
                "photo": [
                  {
                    "id": "999", "secret": "sss", "server": "1234", "farm": 5,
                    "title": "One", "isprimary": "1", "ispublic": 1
                  }
                ],
                "title": "Minimal"
              },
              "stat": "ok"
            }
        """.trimIndent()

        val wallpapers = json.decodeFromString<PhotosetPhotosResponse>(body)
            .photoset?.photo.orEmpty().toWallpapers()

        assertEquals(1, wallpapers.size)
        assertEquals("https://live.staticflickr.com/1234/999_sss_c.jpg", wallpapers.first().thumbnailUrl)
    }

    @Test
    fun `error response with no results maps to empty list`() {
        val body = """{ "stat": "fail", "code": 1, "message": "Photoset not found" }"""

        val wallpapers = json.decodeFromString<PhotosResponse>(body)
            .photos?.photo.orEmpty().toWallpapers()

        assertEquals(emptyList<Any>(), wallpapers)
    }
}
