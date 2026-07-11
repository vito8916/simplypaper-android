package com.dev.victor.spaper.ui.help

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dev.victor.spaper.R
import com.dev.victor.spaper.ui.common.FEEDBACK_EMAIL

@Composable
fun HelpScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val noEmailAppMessage = stringResource(R.string.help_feedback_no_email_app)

    var name by rememberSaveable { mutableStateOf("") }
    var subject by rememberSaveable { mutableStateOf("") }
    var comment by rememberSaveable { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }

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

        item { HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp)) }
        item { HelpSectionTitle(stringResource(R.string.help_feedback_section)) }
        item {
            Text(
                text = stringResource(R.string.help_feedback_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                val fieldError = stringResource(R.string.help_feedback_error_required)

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.help_feedback_name_label)) },
                    isError = showErrors && name.isBlank(),
                    supportingText = { if (showErrors && name.isBlank()) Text(fieldError) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text(stringResource(R.string.help_feedback_subject_label)) },
                    isError = showErrors && subject.isBlank(),
                    supportingText = { if (showErrors && subject.isBlank()) Text(fieldError) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                )
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text(stringResource(R.string.help_feedback_comment_label)) },
                    isError = showErrors && comment.isBlank(),
                    supportingText = { if (showErrors && comment.isBlank()) Text(fieldError) },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                )
                Button(
                    onClick = {
                        if (name.isBlank() || subject.isBlank() || comment.isBlank()) {
                            showErrors = true
                            return@Button
                        }
                        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
                            putExtra(Intent.EXTRA_EMAIL, arrayOf(FEEDBACK_EMAIL))
                            putExtra(Intent.EXTRA_SUBJECT, subject)
                            putExtra(Intent.EXTRA_TEXT, "$name\n\n$comment")
                        }
                        runCatching { context.startActivity(intent) }
                            .onFailure {
                                Toast.makeText(context, noEmailAppMessage, Toast.LENGTH_SHORT).show()
                            }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                    Text(stringResource(R.string.help_feedback_send))
                }
            }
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
