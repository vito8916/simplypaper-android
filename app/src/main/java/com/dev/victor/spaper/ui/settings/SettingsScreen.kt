package com.dev.victor.spaper.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dev.victor.spaper.R
import com.dev.victor.spaper.domain.model.AccentColor
import com.dev.victor.spaper.domain.model.GRID_COLUMNS_RANGE
import com.dev.victor.spaper.domain.model.ThemeMode
import com.dev.victor.spaper.ui.theme.seedColor

@Composable
fun SettingsScreen(
    onAboutClick: () -> Unit,
    onTermsClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val preferences by viewModel.userPreferences.collectAsStateWithLifecycle()

    LazyColumn(modifier = modifier.fillMaxWidth()) {
        item { SettingsSectionTitle(stringResource(R.string.settings_theme)) }
        items(ThemeMode.entries) { themeMode ->
            ThemeModeRow(
                themeMode = themeMode,
                selected = preferences.themeMode == themeMode,
                onClick = { viewModel.onThemeModeSelected(themeMode) },
            )
        }

        item { HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp)) }
        item { SettingsSectionTitle(stringResource(R.string.settings_accent_color)) }
        item {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AccentColor.entries.forEach { accentColor ->
                    AccentColorSwatch(
                        accentColor = accentColor,
                        selected = preferences.accentColor == accentColor,
                        onClick = { viewModel.onAccentColorSelected(accentColor) },
                    )
                }
            }
        }

        item { HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp)) }
        item { SettingsSectionTitle(stringResource(R.string.settings_grid_columns)) }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { viewModel.onGridColumnsChanged(preferences.gridColumns - 1) },
                    enabled = preferences.gridColumns > GRID_COLUMNS_RANGE.first,
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.settings_grid_columns_decrease))
                }
                Text(
                    text = preferences.gridColumns.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                IconButton(
                    onClick = { viewModel.onGridColumnsChanged(preferences.gridColumns + 1) },
                    enabled = preferences.gridColumns < GRID_COLUMNS_RANGE.last,
                ) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.settings_grid_columns_increase))
                }
            }
        }

        item { HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp)) }
        item { SettingsSectionTitle(stringResource(R.string.settings_about_section)) }
        item {
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_about)) },
                leadingContent = { Icon(Icons.Outlined.Info, contentDescription = null) },
                trailingContent = {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                modifier = Modifier.clickable(onClick = onAboutClick),
            )
        }
        item {
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_terms)) },
                leadingContent = { Icon(Icons.Outlined.Gavel, contentDescription = null) },
                trailingContent = {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                modifier = Modifier.clickable(onClick = onTermsClick),
            )
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp),
    )
}

@Composable
private fun ThemeModeRow(themeMode: ThemeMode, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(text = stringResource(themeMode.labelRes()), modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun AccentColorSwatch(accentColor: AccentColor, selected: Boolean, onClick: () -> Unit) {
    val swatchColor = accentColor.seedColor ?: MaterialTheme.colorScheme.primary
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(swatchColor)
                .border(
                    width = if (selected) 2.dp else 0.dp,
                    color = MaterialTheme.colorScheme.onSurface,
                    shape = CircleShape,
                )
                .clickable(onClick = onClick),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = stringResource(accentColor.labelRes()),
                    tint = Color.White,
                )
            }
        }
    }
}

private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.settings_theme_system
    ThemeMode.LIGHT -> R.string.settings_theme_light
    ThemeMode.DARK -> R.string.settings_theme_dark
}

private fun AccentColor.labelRes(): Int = when (this) {
    AccentColor.DYNAMIC -> R.string.settings_accent_dynamic
    AccentColor.INDIGO -> R.string.settings_accent_indigo
    AccentColor.TEAL -> R.string.settings_accent_teal
    AccentColor.DEEP_PURPLE -> R.string.settings_accent_deep_purple
    AccentColor.RED -> R.string.settings_accent_red
    AccentColor.BLUE_GREY -> R.string.settings_accent_blue_grey
    AccentColor.DARK_GREY -> R.string.settings_accent_dark_grey
}
