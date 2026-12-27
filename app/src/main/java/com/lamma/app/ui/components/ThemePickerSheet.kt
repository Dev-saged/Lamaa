package com.lamma.app.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.data.preferences.ThemePreset
import com.lamma.app.ui.theme.lammaPalette

@StringRes
fun ThemePreset.titleRes(): Int = when (this) {
    ThemePreset.ROYAL_IVORY -> R.string.theme_royal_ivory
    ThemePreset.PEARL_CRIMSON -> R.string.theme_pearl_crimson
    ThemePreset.WARM_DIWAN -> R.string.theme_warm_diwan
    ThemePreset.NIGHT_FELT -> R.string.theme_night_felt
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemePickerSheet(current: ThemePreset, onSelect: (ThemePreset) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(contentWindowInsets = { sheetWindowInsets() }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.settings_deck_style), style = MaterialTheme.typography.titleLarge)
            ThemePreset.entries.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { preset ->
                        val (scheme, ext) = lammaPalette(preset)
                        ThemeSwatchCard(
                            title = stringResource(preset.titleRes()),
                            paperColor = scheme.background,
                            primarySwatch = scheme.primary,
                            accentSwatch = ext.suitRed,
                            selected = preset == current,
                            onClick = {
                                onSelect(preset)
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
