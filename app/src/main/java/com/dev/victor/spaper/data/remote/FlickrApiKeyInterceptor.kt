package com.dev.victor.spaper.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Appends the parameters every Flickr REST call needs — `api_key`, `format=json`,
 * `nojsoncallback=1` — so the [FlickrApi] interface stays clean and the key lives in one place.
 */
class FlickrApiKeyInterceptor(
    private val apiKey: String,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val url = original.url.newBuilder()
            .addQueryParameter("api_key", apiKey)
            .addQueryParameter("format", "json")
            .addQueryParameter("nojsoncallback", "1")
            .build()
        return chain.proceed(original.newBuilder().url(url).build())
    }
}
