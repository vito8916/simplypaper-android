package com.dev.victor.spaper.ui.help

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dev.victor.spaper.R

@Composable
fun HelpScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item { HelpSectionTitle(stringResource(R.string.help_topics_section)) }
        item {
            ListItem(
                headlineContent = { Text(stringResource(R.string.help_topic_set_wallpaper_title)) },
                supportingContent = { Text(stringResource(R.string.help_topic_set_wallpaper_body)) },
                leadingContent = { Icon(Icons.Filled.Wallpaper, contentDescription = null) },
            )
        }
        item {
            ListItem(
                headlineContent = { Text(stringResource(R.string.help_topic_download_title)) },
                supportingContent = { Text(stringResource(R.string.help_topic_download_body)) },
                leadingContent = { Icon(Icons.Filled.Download, contentDescription = null) },
            )
        }
        item {
            ListItem(
                headlineContent = { Text(stringResource(R.string.help_topic_share_title)) },
                supportingContent = { Text(stringResource(R.string.help_topic_share_body)) },
                leadingContent = { Icon(Icons.Filled.Share, contentDescription = null) },
            )
        }
        item {
            ListItem(
                headlineContent = { Text(stringResource(R.string.help_topic_downloads_section_title)) },
                supportingContent = { Text(stringResource(R.string.help_topic_downloads_section_body)) },
                leadingContent = { Icon(Icons.Outlined.Collections, contentDescription = null) },
            )
        }
    }
}

@Composable
private fun HelpSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp),
    )
}
