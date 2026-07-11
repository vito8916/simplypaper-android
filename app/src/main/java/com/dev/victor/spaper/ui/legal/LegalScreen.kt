package com.dev.victor.spaper.ui.legal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dev.victor.spaper.R
import java.util.Calendar

@Composable
fun LegalScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 16.dp),
    ) {
        item { LegalSection(R.string.legal_copyright_title, R.string.legal_copyright_body) }
        item { LegalSection(R.string.legal_personal_use_title, R.string.legal_personal_use_body) }
        item { LegalSection(R.string.legal_ownership_title, R.string.legal_ownership_body) }
        item { LegalSection(R.string.legal_content_source_title, R.string.legal_content_source_body) }

        item { HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp)) }
        item {
            Text(
                text = stringResource(R.string.legal_footer, Calendar.getInstance().get(Calendar.YEAR)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun LegalSection(titleRes: Int, bodyRes: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(text = stringResource(titleRes), style = MaterialTheme.typography.titleMedium)
        Text(text = stringResource(bodyRes), style = MaterialTheme.typography.bodyMedium)
    }
}
