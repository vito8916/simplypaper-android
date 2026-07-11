package com.dev.victor.spaper.data.download

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

internal const val RELATIVE_DIRECTORY = "SimplyPaper"

/**
 * Downloads a wallpaper and writes it through [MediaStore] into `Pictures/SimplyPaper/`, the
 * scoped-storage-safe replacement for the legacy `AsyncTask` + `HttpURLConnection` +
 * `WRITE_EXTERNAL_STORAGE` file writer.
 */
class WallpaperDownloader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val okHttpClient: OkHttpClient,
) {

    suspend fun download(url: String, displayName: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder().url(url).build()
            okHttpClient.newCall(request).execute().use { response ->
                check(response.isSuccessful) { "HTTP ${response.code}" }
                val body = checkNotNull(response.body) { "Empty response body" }

                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/$RELATIVE_DIRECTORY")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    } else {
                        val dir = File(
                            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                            RELATIVE_DIRECTORY,
                        )
                        if (!dir.exists()) dir.mkdirs()
                        @Suppress("DEPRECATION")
                        put(MediaStore.Images.Media.DATA, File(dir, displayName).absolutePath)
                    }
                }

                val uri = checkNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)) {
                    "MediaStore insert failed"
                }
                resolver.openOutputStream(uri)?.use { output -> body.byteStream().copyTo(output) }
                    ?: error("Could not open output stream for $uri")

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }
            }
        }
    }

    /** Legacy storage writes need a runtime-granted `WRITE_EXTERNAL_STORAGE`; scoped storage (29+) needs nothing. */
    fun needsLegacyWritePermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED
}
