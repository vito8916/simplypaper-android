package com.dev.victor.spaper.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test

class FlickrImageUrlsTest {

    @Test
    fun `builds live_staticflickr url with the correct size suffix`() {
        val base = "https://live.staticflickr.com/65535/52530_abc123"
        assertEquals("${base}_n.jpg", FlickrImageUrls.url("65535", "52530", "abc123", FlickrImageSize.SMALL_320))
        assertEquals("${base}_c.jpg", FlickrImageUrls.url("65535", "52530", "abc123", FlickrImageSize.MEDIUM_800))
        assertEquals("${base}_b.jpg", FlickrImageUrls.url("65535", "52530", "abc123", FlickrImageSize.LARGE_1024))
        assertEquals("${base}_k.jpg", FlickrImageUrls.url("65535", "52530", "abc123", FlickrImageSize.LARGE_2048))
    }
}
