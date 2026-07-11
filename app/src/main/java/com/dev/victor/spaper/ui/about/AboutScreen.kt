package com.dev.victor.spaper.ui.about

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dev.victor.spaper.BuildConfig
import com.dev.victor.spaper.R
import com.dev.victor.spaper.ui.common.FEEDBACK_EMAIL

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val feedbackNoEmailApp = stringResource(R.string.help_feedback_no_email_app)

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // R.mipmap.ic_launcher is an <adaptive-icon> XML; painterResource can't load
                // that format, so the background/foreground layers are composed by hand here.
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(colorResource(R.color.ic_launcher_background)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(top = 16.dp),
                )
                Text(
                    text = stringResource(R.string.about_tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.about_version_label, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        item { HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp)) }

        item {
            ListItem(
                headlineContent = { Text(stringResource(R.string.about_developer_label)) },
                supportingContent = { Text(stringResource(R.string.about_developer_name)) },
                leadingContent = { Icon(Icons.Outlined.Person, contentDescription = null) },
            )
        }
        item {
            ListItem(
                headlineContent = { Text(stringResource(R.string.about_content_source_label)) },
                supportingContent = { Text(stringResource(R.string.about_content_source_body)) },
                leadingContent = { Icon(Icons.Outlined.Link, contentDescription = null) },
            )
        }
        item {
            ListItem(
                headlineContent = { Text(stringResource(R.string.about_body)) },
                leadingContent = { Icon(Icons.Outlined.Info, contentDescription = null) },
            )
        }

        item {
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
                        putExtra(Intent.EXTRA_EMAIL, arrayOf(FEEDBACK_EMAIL))
                        putExtra(Intent.EXTRA_SUBJECT, "SimplyPaper feedback")
                    }
                    runCatching { context.startActivity(intent) }
                        .onFailure {
                            Toast.makeText(context, feedbackNoEmailApp, Toast.LENGTH_SHORT).show()
                        }
                },
                modifier = Modifier.padding(top = 24.dp),
            ) {
                Icon(Icons.Filled.Feedback, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(text = stringResource(R.string.about_send_feedback), modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}
