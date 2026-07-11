package com.dev.victor.spaper.ui

import android.net.Uri
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.dev.victor.spaper.domain.model.ThemeMode
import com.dev.victor.spaper.domain.model.Wallpaper
import com.dev.victor.spaper.ui.about.AboutScreen
import com.dev.victor.spaper.ui.album.AlbumDetailScreen
import com.dev.victor.spaper.ui.collections.CollectionsScreen
import com.dev.victor.spaper.ui.downloads.DownloadsScreen
import com.dev.victor.spaper.ui.fullscreen.FullscreenScreen
import com.dev.victor.spaper.ui.help.HelpScreen
import com.dev.victor.spaper.ui.home.HomeScreen
import com.dev.victor.spaper.ui.legal.LegalScreen
import com.dev.victor.spaper.ui.navigation.SimplyPaperDestination
import com.dev.victor.spaper.ui.onboarding.OnboardingScreen
import com.dev.victor.spaper.ui.settings.SettingsScreen
import com.dev.victor.spaper.ui.theme.SimplyPaperTheme

private const val ONBOARDING_ROUTE = "onboarding"
private const val ABOUT_ROUTE = "about"
private const val LEGAL_ROUTE = "legal"
private const val HELP_ROUTE = "help"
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

    // Wait for the first DataStore read before deciding the start destination, so returning
    // users never flash the onboarding flow while the default value is still in effect.
    val currentPreferences = preferences
    SimplyPaperTheme(themeMode = currentPreferences?.themeMode ?: ThemeMode.SYSTEM) {
        if (currentPreferences == null) {
            Surface(modifier = Modifier.fillMaxSize()) {}
        } else {
            SimplyPaperScaffold(
                startDestination = if (currentPreferences.hasCompletedOnboarding) {
                    SimplyPaperDestination.Home.route
                } else {
                    ONBOARDING_ROUTE
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimplyPaperScaffold(startDestination: String) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentTopLevelDestination = SimplyPaperDestination.entries.firstOrNull { destination ->
        currentDestination?.hierarchy?.any { it.route == destination.route } == true
    }

    Scaffold(
        topBar = {
            // The fullscreen viewer draws its own floating, edge-to-edge back control over the
            // image instead of a solid app bar, and onboarding is a full-bleed flow with its own
            // skip/next controls.
            if (currentDestination?.route != FULLSCREEN_ROUTE && currentDestination?.route != ONBOARDING_ROUTE) {
                val title = currentTopLevelDestination?.let { stringResource(it.labelRes) } ?: when (currentDestination?.route) {
                    ABOUT_ROUTE -> stringResource(R.string.settings_about)
                    LEGAL_ROUTE -> stringResource(R.string.settings_terms)
                    HELP_ROUTE -> stringResource(R.string.settings_help)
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
        val contentPadding = if (currentDestination?.route == FULLSCREEN_ROUTE || currentDestination?.route == ONBOARDING_ROUTE) {
            PaddingValues(0.dp)
        } else {
            innerPadding
        }
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(contentPadding),
        ) {
            composable(ONBOARDING_ROUTE) {
                OnboardingScreen(
                    onFinished = {
                        navController.navigate(SimplyPaperDestination.Home.route) {
                            popUpTo(ONBOARDING_ROUTE) { inclusive = true }
                        }
                    },
                )
            }
            composable(SimplyPaperDestination.Home.route) {
                HomeScreen(onWallpaperClick = { wallpaper -> navController.navigate(fullscreenRoute(wallpaper)) })
            }
            composable(SimplyPaperDestination.Collections.route) {
                CollectionsScreen(
                    onAlbumClick = { albumId, albumTitle -> navController.navigate(albumRoute(albumId, albumTitle)) },
                )
            }
            composable(SimplyPaperDestination.Downloads.route) {
                DownloadsScreen(
                    onWallpaperClick = { wallpaper -> navController.navigate(fullscreenRoute(wallpaper)) },
                )
            }
            composable(SimplyPaperDestination.Settings.route) {
                SettingsScreen(
                    onHelpClick = { navController.navigate(HELP_ROUTE) },
                    onAboutClick = { navController.navigate(ABOUT_ROUTE) },
                    onTermsClick = { navController.navigate(LEGAL_ROUTE) },
                )
            }
            composable(HELP_ROUTE) { HelpScreen() }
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
