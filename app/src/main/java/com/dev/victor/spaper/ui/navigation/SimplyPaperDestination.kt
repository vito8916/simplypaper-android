package com.dev.victor.spaper.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.dev.victor.spaper.R

/** Top-level destinations shown in the bottom [androidx.compose.material3.NavigationBar]. */
enum class SimplyPaperDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    Home("home", R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    Collections("collections", R.string.nav_collections, Icons.Filled.Collections, Icons.Outlined.Collections),
    Downloads("downloads", R.string.nav_downloads, Icons.Filled.Download, Icons.Outlined.Download),
    Settings("settings", R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings),
}
