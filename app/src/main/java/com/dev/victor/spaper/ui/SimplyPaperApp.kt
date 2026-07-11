package com.dev.victor.spaper.ui

import android.net.Uri
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dev.victor.spaper.R
import com.dev.victor.spaper.domain.model.Wallpaper
import com.dev.victor.spaper.ui.about.AboutScreen
import com.dev.victor.spaper.ui.album.AlbumDetailScreen
import com.dev.victor.spaper.ui.collections.CollectionsScreen
import com.dev.victor.spaper.ui.common.PlaceholderScreen
import com.dev.victor.spaper.ui.fullscreen.FullscreenScreen
import com.dev.victor.spaper.ui.home.HomeScreen
import com.dev.victor.spaper.ui.legal.LegalScreen
import com.dev.victor.spaper.ui.navigation.SimplyPaperDestination
import com.dev.victor.spaper.ui.settings.SettingsScreen
import com.dev.victor.spaper.ui.theme.SimplyPaperTheme

private const val ABOUT_ROUTE = "about"
private const val LEGAL_ROUTE = "legal"
private const val ALBUM_ROUTE_PREFIX = "album"
private const val ALBUM_ROUTE = "$ALBUM_ROUTE_PREFIX/{albumId}/{albumTitle}"
private const val FULLSCREEN_ROUTE_PREFIX = "fullscreen"
private const val FULLSCREEN_ROUTE = "$FULLSCREEN_ROUTE_PREFIX/{wallpaperId}/{wallpaperTitle}/{wallpaperUrl}"

private fun albumRoute(albumId: String, albumTitle: String) =
    "$ALBUM_ROUTE_PREFIX/$albumId/${Uri.encode(albumTitle)}"

private fun fullscreenRoute(wallpaper: Wallpaper) =
    "$FULLSCREEN_ROUTE_PREFIX/${wallpaper.id}/${Uri.encode(wallpaper.title)}/${Uri.encode(wallpaper.largeUrl)}"

@Composable
fun SimplyPaperApp(viewModel: AppPreferencesViewModel = hiltViewModel()) {
    val preferences by viewModel.userPreferences.collectAsStateWithLifecycle()

    SimplyPaperTheme(themeMode = preferences.themeMode) {
        SimplyPaperScaffold()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimplyPaperScaffold() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentTopLevelDestination = SimplyPaperDestination.entries.firstOrNull { destination ->
        currentDestination?.hierarchy?.any { it.route == destination.route } == true
    }

    Scaffold(
        topBar = {
            // The fullscreen viewer draws its own floating, edge-to-edge back control over the
            // image instead of a solid app bar.
            if (currentDestination?.route != FULLSCREEN_ROUTE) {
                val title = currentTopLevelDestination?.let { stringResource(it.labelRes) } ?: when (currentDestination?.route) {
                    ABOUT_ROUTE -> stringResource(R.string.settings_about)
                    LEGAL_ROUTE -> stringResource(R.string.settings_terms)
                    ALBUM_ROUTE -> backStackEntry?.arguments?.getString("albumTitle").orEmpty()
                    else -> stringResource(R.string.app_name)
                }
                TopAppBar(
                    title = { Text(title) },
                    navigationIcon = {
                        if (currentTopLevelDestination == null) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.nav_back))
                            }
                        }
                    },
                )
            }
        },
        bottomBar = {
            if (currentTopLevelDestination != null) {
                NavigationBar {
                    SimplyPaperDestination.entries.forEach { destination ->
                        val selected = destination == currentTopLevelDestination
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                    contentDescription = null,
                                )
                            },
                            label = { Text(stringResource(destination.labelRes)) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        // Scaffold still reserves the status-bar inset in innerPadding even with no topBar
        // content, since nothing marks it "consumed" — so the fullscreen viewer, which draws its
        // own edge-to-edge content, opts out of this padding entirely.
        val contentPadding = if (currentDestination?.route == FULLSCREEN_ROUTE) {
            PaddingValues(0.dp)
        } else {
            innerPadding
        }
        NavHost(
            navController = navController,
            startDestination = SimplyPaperDestination.Home.route,
            modifier = Modifier.padding(contentPadding),
        ) {
            composable(SimplyPaperDestination.Home.route) {
                HomeScreen(onWallpaperClick = { wallpaper -> navController.navigate(fullscreenRoute(wallpaper)) })
            }
            composable(SimplyPaperDestination.Collections.route) {
                CollectionsScreen(
                    onAlbumClick = { albumId, albumTitle -> navController.navigate(albumRoute(albumId, albumTitle)) },
                )
            }
            composable(SimplyPaperDestination.Downloads.route) {
                PlaceholderScreen(body = stringResource(R.string.placeholder_downloads_body))
            }
            composable(SimplyPaperDestination.Settings.route) {
                SettingsScreen(
                    onAboutClick = { navController.navigate(ABOUT_ROUTE) },
                    onTermsClick = { navController.navigate(LEGAL_ROUTE) },
                )
            }
            composable(ABOUT_ROUTE) { AboutScreen() }
            composable(LEGAL_ROUTE) { LegalScreen() }
            composable(
                route = ALBUM_ROUTE,
                arguments = listOf(
                    navArgument("albumId") { type = NavType.StringType },
                    navArgument("albumTitle") { type = NavType.StringType },
                ),
            ) {
                AlbumDetailScreen(onWallpaperClick = { wallpaper -> navController.navigate(fullscreenRoute(wallpaper)) })
            }
            composable(
                route = FULLSCREEN_ROUTE,
                arguments = listOf(
                    navArgument("wallpaperId") { type = NavType.StringType },
                    navArgument("wallpaperTitle") { type = NavType.StringType },
                    navArgument("wallpaperUrl") { type = NavType.StringType },
                ),
            ) { FullscreenScreen(onBackClick = { navController.popBackStack() }) }
        }
    }
}
