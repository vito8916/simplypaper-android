package com.dev.victor.spaper.data.download

import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import com.dev.victor.spaper.di.IoDispatcher
import com.dev.victor.spaper.domain.model.Wallpaper
import com.dev.victor.spaper.domain.repository.DownloadsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Lists wallpapers previously saved into `Pictures/SimplyPaper` by querying [MediaStore] instead
 * of scanning the folder directly (the legacy `Fragmento_descargas` behavior) — this also works
 * under scoped storage, and needs no extra runtime permission since the app only ever reads
 * media it inserted itself.
 */
class DownloadsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : DownloadsRepository {

    override suspend fun getDownloads(): List<Wallpaper> = withContext(ioDispatcher) {
        val projection = arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME)
        val (selection, selectionArgs) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "${MediaStore.Images.Media.RELATIVE_PATH} = ?" to arrayOf("Pictures/$RELATIVE_DIRECTORY/")
        } else {
            "${MediaStore.Images.Media.DATA} LIKE ?" to arrayOf("%/$RELATIVE_DIRECTORY/%")
        }

        val wallpapers = mutableListOf<Wallpaper>()
        context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            "${MediaStore.Images.Media.DATE_ADDED} DESC",
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id).toString()
                wallpapers += Wallpaper(
                    id = id.toString(),
                    title = cursor.getString(nameColumn).orEmpty(),
                    thumbnailUrl = uri,
                    largeUrl = uri,
                )
            }
        }
        wallpapers
    }
}
