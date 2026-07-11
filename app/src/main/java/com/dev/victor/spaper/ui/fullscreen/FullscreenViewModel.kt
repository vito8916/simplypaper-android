package com.dev.victor.spaper.ui.fullscreen

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.palette.graphics.Palette
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.dev.victor.spaper.data.download.WallpaperDownloader
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface FullscreenUiState {
    data object Loading : FullscreenUiState
    data class Content(val bitmap: Bitmap, val accentColor: Color) : FullscreenUiState
    data object Error : FullscreenUiState
}

sealed interface FullscreenEvent {
    data object WallpaperSet : FullscreenEvent
    data object WallpaperSetFailed : FullscreenEvent
    data class Share(val uri: Uri) : FullscreenEvent
    data object ShareFailed : FullscreenEvent
    data object Downloaded : FullscreenEvent
    data object DownloadFailed : FullscreenEvent
}

@HiltViewModel
class FullscreenViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context,
    private val wallpaperDownloader: WallpaperDownloader,
) : ViewModel() {

    val wallpaperTitle: String = checkNotNull(savedStateHandle["wallpaperTitle"])
    private val wallpaperId: String = checkNotNull(savedStateHandle["wallpaperId"])
    private val wallpaperUrl: String = checkNotNull(savedStateHandle["wallpaperUrl"])

    // Wallpapers opened from the Downloads screen point at a content:// Uri already in
    // Pictures/SimplyPaper; downloading again would be redundant (and WallpaperDownloader can't
    // fetch a content Uri over HTTP anyway), so the download action only makes sense for the
    // remote http(s) Flickr URLs.
    val showDownloadAction: Boolean = !wallpaperUrl.startsWith("content://")

    private val _uiState = MutableStateFlow<FullscreenUiState>(FullscreenUiState.Loading)
    val uiState: StateFlow<FullscreenUiState> = _uiState.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _events = Channel<FullscreenEvent>(Channel.BUFFERED)
    val events: Flow<FullscreenEvent> = _events.receiveAsFlow()

    private var loadedBitmap: Bitmap? = null

    init {
        loadImage()
    }

    fun loadImage() {
        viewModelScope.launch {
            _uiState.value = FullscreenUiState.Loading
            _uiState.value = runCatching {
                val bitmap = fetchBitmap(wallpaperUrl)
                loadedBitmap = bitmap
                FullscreenUiState.Content(bitmap, extractAccentColor(bitmap))
            }.getOrElse { FullscreenUiState.Error }
        }
    }

    fun setAsWallpaper() {
        val bitmap = loadedBitmap ?: return
        runBusy {
            val success = runCatching {
                withContext(Dispatchers.IO) {
                    WallpaperManager.getInstance(context).setBitmap(bitmap)
                }
            }.isSuccess
            _events.send(if (success) FullscreenEvent.WallpaperSet else FullscreenEvent.WallpaperSetFailed)
        }
    }

    fun share() {
        val bitmap = loadedBitmap ?: return
        runBusy {
            val uri = runCatching { withContext(Dispatchers.IO) { writeToShareCache(bitmap) } }.getOrNull()
            _events.send(if (uri != null) FullscreenEvent.Share(uri) else FullscreenEvent.ShareFailed)
        }
    }

    fun download() {
        runBusy {
            val extension = wallpaperUrl.substringAfterLast('.', "jpg").substringBefore('?').ifBlank { "jpg" }
            val displayName = "${wallpaperId}_${wallpaperTitle.ifBlank { "wallpaper" }}.$extension"
            val success = wallpaperDownloader.download(wallpaperUrl, displayName).isSuccess
            _events.send(if (success) FullscreenEvent.Downloaded else FullscreenEvent.DownloadFailed)
        }
    }

    fun needsLegacyWritePermission(): Boolean = wallpaperDownloader.needsLegacyWritePermission()

    private fun runBusy(block: suspend () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                block()
            } finally {
                _isBusy.value = false
            }
        }
    }

    private fun writeToShareCache(bitmap: Bitmap): Uri {
        val cacheDir = File(context.cacheDir, "shared_wallpapers").apply { mkdirs() }
        val file = File(cacheDir, "share_wallpaper.jpg")
        FileOutputStream(file).use { output -> bitmap.compress(Bitmap.CompressFormat.JPEG, 95, output) }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    private suspend fun fetchBitmap(url: String): Bitmap {
        // allowHardware(false) forces a software bitmap: hardware bitmaps can't be read by Palette
        // or written back out via WallpaperManager/FileOutputStream.
        val request = ImageRequest.Builder(context)
            .data(url)
            .allowHardware(false)
            .build()
        val result = context.imageLoader.execute(request)
        return (result as? SuccessResult)?.drawable?.toBitmap() ?: error("Failed to load $url")
    }

    private suspend fun extractAccentColor(bitmap: Bitmap): Color = withContext(Dispatchers.Default) {
        val palette = Palette.from(bitmap).generate()
        val swatch = palette.lightMutedSwatch ?: palette.lightVibrantSwatch ?: palette.vibrantSwatch ?: palette.dominantSwatch ?: palette.mutedSwatch
        swatch?.rgb?.let { Color(it) } ?: Color.Black
    }
}
