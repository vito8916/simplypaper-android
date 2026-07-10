package com.dev.victor.spaper.ui.legal

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.dev.victor.spaper.R
import com.dev.victor.spaper.ui.common.PlaceholderScreen

@Composable
fun LegalScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(body = stringResource(R.string.legal_body), modifier = modifier)
}
