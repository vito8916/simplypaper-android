package com.dev.victor.spaper.ui.common

import androidx.compose.foundation.layout.size
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val PageLoadingIndicatorSize = 96.dp

/** The app-wide Material 3 contained loading indicator used for page/section loading states. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PageLoadingIndicator(modifier: Modifier = Modifier) {
    ContainedLoadingIndicator(modifier = modifier.size(PageLoadingIndicatorSize))
}
