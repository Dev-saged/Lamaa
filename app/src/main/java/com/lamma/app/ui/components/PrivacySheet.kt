package com.lamma.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lamma.app.BuildConfig
import com.lamma.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySheet(onDismiss: () -> Unit) {
    val links = LocalUriHandler.current
    ModalBottomSheet(contentWindowInsets = { sheetWindowInsets() }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.settings_privacy), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.privacy_body), style = MaterialTheme.typography.bodyLarge)
            if (!BuildConfig.FOR_PLAY) {
                Text(stringResource(R.string.privacy_network), style = MaterialTheme.typography.bodyLarge)
            }
            Text(
                stringResource(R.string.voice_credit),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = { runCatching { links.openUri(PRIVACY_URL) } }) {
                Text(stringResource(R.string.privacy_full))
            }
        }
    }
}

private const val PRIVACY_URL = "https://github.com/${BuildConfig.GITHUB_REPO}/blob/main/docs/privacy-policy.md"
