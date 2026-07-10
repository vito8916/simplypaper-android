package com.dev.victor.spaper.ui.about

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.dev.victor.spaper.R
import com.dev.victor.spaper.ui.common.PlaceholderScreen

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(body = stringResource(R.string.about_body), modifier = modifier)
}
