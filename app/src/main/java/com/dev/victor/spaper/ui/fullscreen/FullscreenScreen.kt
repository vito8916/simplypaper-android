package com.dev.victor.spaper.ui.fullscreen

import android.Manifest
import android.app.Activity
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dev.victor.spaper.R
import com.dev.victor.spaper.ui.common.PageLoadingIndicator
import kotlinx.coroutines.launch

/**
 * Fullscreen wallpaper viewer: an edge-to-edge, pinch-zoom/pan image with no solid app bar (the
 * legacy app had none either) — just a floating circular back button over the image, plus a
 * Palette-derived accent color and a Material 3 FAB Menu for set-wallpaper / download / share
 * (consolidates the legacy `FullscreenActivity` + `FullScreenActivity2` + `FullscreenDescargas`
 * and their MaterialSheetFab).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FullscreenScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FullscreenViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // The image behind the status bar can be any color, so force light (white) status bar icons
    // for the lifetime of this screen and restore whatever the theme had on the way out.
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.context as Activity).window
        val insetsController = WindowCompat.getInsetsController(window, view)
        val wasLight = insetsController.isAppearanceLightStatusBars
        insetsController.isAppearanceLightStatusBars = false
        onDispose { insetsController.isAppearanceLightStatusBars = wasLight }
    }

    val wallpaperSetMessage = stringResource(R.string.fullscreen_wallpaper_set)
    val wallpaperSetFailedMessage = stringResource(R.string.fullscreen_wallpaper_set_failed)
    val downloadedMessage = stringResource(R.string.fullscreen_download_success)
    val downloadFailedMessage = stringResource(R.string.fullscreen_download_failed)
    val shareFailedMessage = stringResource(R.string.fullscreen_share_failed)
    val writePermissionDeniedMessage = stringResource(R.string.fullscreen_write_permission_denied)
    val shareChooserTitle = stringResource(R.string.action_share)

    val writePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.download()
        } else {
            scope.launch { snackbarHostState.showSnackbar(writePermissionDeniedMessage) }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                FullscreenEvent.WallpaperSet -> snackbarHostState.showSnackbar(wallpaperSetMessage)
                FullscreenEvent.WallpaperSetFailed -> snackbarHostState.showSnackbar(wallpaperSetFailedMessage)
                FullscreenEvent.Downloaded -> snackbarHostState.showSnackbar(downloadedMessage)
                FullscreenEvent.DownloadFailed -> snackbarHostState.showSnackbar(downloadFailedMessage)
                FullscreenEvent.ShareFailed -> snackbarHostState.showSnackbar(shareFailedMessage)
                is FullscreenEvent.Share -> {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "image/jpeg"
                        putExtra(Intent.EXTRA_STREAM, event.uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, shareChooserTitle))
                }
            }
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.navigationBarsPadding()) },
        containerColor = Color.Black,
        // The outer NavHost Scaffold already reserves space for the system bars; without this,
        // this screen's own Scaffold applies those insets a second time, leaving the image
        // letterboxed instead of filling the screen.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (val state = uiState) {
                is FullscreenUiState.Loading -> {
                    PageLoadingIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is FullscreenUiState.Error -> {
                    FullscreenErrorState(
                        onRetry = viewModel::loadImage,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
                is FullscreenUiState.Content -> {
                    ZoomableWallpaperImage(bitmap = state.bitmap, modifier = Modifier.fillMaxSize())
                    FullscreenActionFabMenu(
                        accentColor = state.accentColor,
                        isBusy = isBusy,
                        showDownload = viewModel.showDownloadAction,
                        onSetWallpaper = viewModel::setAsWallpaper,
                        onDownload = {
                            if (viewModel.needsLegacyWritePermission()) {
                                writePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            } else {
                                viewModel.download()
                            }
                        },
                        onShare = viewModel::share,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .navigationBarsPadding()
                            .padding(16.dp),
                    )
                }
            }
            val backControlColor = (uiState as? FullscreenUiState.Content)?.accentColor
                ?: Color.Black.copy(alpha = 0.35f)
            FullscreenBackControl(
                accentColor = backControlColor,
                onBackClick = onBackClick,
                modifier = Modifier.align(Alignment.TopStart),
            )
        }
    }
}

/**
 * A standalone circular scrim button floating directly over the image, standing in for a solid
 * app bar (matches the M3 "buttons over images" pattern rather than a full-width bar). Tinted
 * with the same Palette accent color as the FAB Menu.
 */
@Composable
private fun FullscreenBackControl(accentColor: Color, onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    FilledIconButton(
        onClick = onBackClick,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = accentColor,
            contentColor = accentColor.contrastingContent(),
        ),
        modifier = modifier
            .statusBarsPadding()
            .padding(16.dp),
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.nav_back),
        )
    }
}

@Composable
private fun ZoomableWallpaperImage(bitmap: android.graphics.Bitmap, modifier: Modifier = Modifier) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = null,
        // Wallpapers should fill the screen edge-to-edge rather than letterbox, so crop instead
        // of fit.
        contentScale = ContentScale.Crop,
        modifier = modifier
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val newScale = (scale * zoom).coerceIn(1f, 5f)
                    offset = if (newScale <= 1f) Offset.Zero else offset + pan
                    scale = newScale
                }
            }
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
                translationX = offset.x,
                translationY = offset.y,
            ),
    )
}

/**
 * A Material 3 FAB Menu (https://m3.material.io/components/fab-menu/overview) tinted with the
 * wallpaper's Palette accent color, replacing the legacy MaterialSheetFab.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FullscreenActionFabMenu(
    accentColor: Color,
    isBusy: Boolean,
    showDownload: Boolean,
    onSetWallpaper: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val contentColor = accentColor.contrastingContent()
    BackHandler(expanded) { expanded = false }

    FloatingActionButtonMenu(
        modifier = modifier,
        expanded = expanded,
        button = {
            ToggleFloatingActionButton(
                checked = expanded,
                onCheckedChange = { if (!isBusy) expanded = it },
                containerColor = { accentColor },
            ) {
                if (isBusy) {
                    // Actions collapse the menu immediately on tap, so this spinner is the only
                    // feedback the user gets between tapping an action and its snackbar landing.
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = contentColor,
                        strokeWidth = 2.dp,
                    )
                } else {
                    val icon by remember {
                        derivedStateOf { if (checkedProgress > 0.5f) Icons.Filled.Close else Icons.Filled.Add }
                    }
                    Icon(
                        painter = rememberVectorPainter(icon),
                        contentDescription = stringResource(R.string.fullscreen_actions_toggle),
                        modifier = Modifier.animateIcon({ checkedProgress }, color = { contentColor }),
                    )
                }
            }
        },
    ) {
        FloatingActionButtonMenuItem(
            onClick = {
                expanded = false
                if (!isBusy) onSetWallpaper()
            },
            icon = { Icon(Icons.Filled.Wallpaper, contentDescription = null) },
            text = { Text(stringResource(R.string.action_set_wallpaper)) },
            containerColor = accentColor,
            contentColor = contentColor,
        )
        if (showDownload) {
            FloatingActionButtonMenuItem(
                onClick = {
                    expanded = false
                    if (!isBusy) onDownload()
                },
                icon = { Icon(Icons.Filled.Download, contentDescription = null) },
                text = { Text(stringResource(R.string.action_download)) },
                containerColor = accentColor,
                contentColor = contentColor,
            )
        }
        FloatingActionButtonMenuItem(
            onClick = {
                expanded = false
                if (!isBusy) onShare()
            },
            icon = { Icon(Icons.Filled.Share, contentDescription = null) },
            text = { Text(stringResource(R.string.action_share)) },
            containerColor = accentColor,
            contentColor = contentColor,
        )
    }
}

private fun Color.contrastingContent(): Color = if (luminance() > 0.5f) Color.Black else Color.White

@Composable
private fun FullscreenErrorState(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.fullscreen_error_loading),
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White,
        )
        Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
    }
}
