package com.lamma.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.lamma.app.ui.theme.SuitOnyx
import com.lamma.app.ui.theme.GoldPrimary
import com.lamma.app.ui.theme.GoldLight
import com.lamma.app.ui.motion.rememberMotionEnabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.layout.heightIn
import com.lamma.app.ui.motion.pressScale
import com.lamma.app.ui.motion.rememberHaptics
import androidx.compose.ui.unit.sp
import com.lamma.app.R
import com.lamma.app.ui.theme.LocalLammaColors
import com.lamma.app.update.AppUpdateInfo

/**
 * Interactive bouncy press animation + subtle haptic feedback for luxury tactile feel.
 */
fun Modifier.bouncyClickable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val haptics = rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    this
        .pressScale(interactionSource)
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            role = Role.Button
        ) {
            haptics.tick()
            onClick()
        }
}

data class DockNavItem(
    val route: String,
    val label: String,
    @DrawableRes val iconRes: Int
)

/** الشريط السفلي: جوخ الطاولة، ومؤشر ذهبي ينزلق إلى القسم المختار. */
@Composable
fun FloatingLuxuryNavBar(
    items: List<DockNavItem>,
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val ext = LocalLammaColors.current
    val motion = rememberMotionEnabled()
    val selectedIndex = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 10.dp)
            .felt(ext, RoundedCornerShape(28.dp), elevation = 12.dp)
            .padding(horizontal = 6.dp, vertical = 8.dp)
    ) {
        val slot = maxWidth / items.size
        val pillWidth = 60.dp
        val target = slot * selectedIndex + (slot - pillWidth) / 2
        val pillX by animateDpAsState(
            targetValue = target,
            animationSpec = if (motion) spring(dampingRatio = 0.78f, stiffness = 380f) else snap(),
            label = "dock_pill"
        )
        Box(
            modifier = Modifier
                .offset(x = pillX)
                .size(width = pillWidth, height = 36.dp)
                .background(Brush.verticalGradient(listOf(GoldLight, GoldPrimary)), CircleShape)
        )
        Row(modifier = Modifier.fillMaxWidth()) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val iconTint by animateColorAsState(if (selected) SuitOnyx else ext.onFelt, label = "dock_icon")
                val labelTint by animateColorAsState(if (selected) GoldLight else ext.onFelt, label = "dock_label")
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .semantics { this.selected = selected }
                        .bouncyClickable { onNavigate(item.route) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.height(36.dp), contentAlignment = Alignment.Center) {
                        LammaIcon(item.iconRes, null, tint = iconTint, modifier = Modifier.size(25.dp))
                    }
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = labelTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
            }
        }
    }
}

/**
 * Uniform, aligned, symmetrical segmented control so Settings & Filters look razor-sharp.
 */
@Composable
fun <T> UniformSegmentedControl(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalLammaColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { (value, label) ->
                val isSel = value == selected
                val bg by animateColorAsState(
                    targetValue = if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent,
                    label = "seg_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    label = "seg_fg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bg)
                        .bouncyClickable { onSelect(value) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
        }
    }
}

/**
 * Animated rolling score counter for smooth visual feedback on round updates.
 */
@Composable
fun AnimatedScoreText(
    score: Int,
    color: Color,
    style: TextStyle = MaterialTheme.typography.displaySmall
) {
    AnimatedContent(
        targetState = score,
        transitionSpec = {
            if (targetState >= initialState) {
                (slideInVertically { -it / 2 } + fadeIn()) togetherWith (slideOutVertically { it / 2 } + fadeOut())
            } else {
                (slideInVertically { it / 2 } + fadeIn()) togetherWith (slideOutVertically { -it / 2 } + fadeOut())
            }
        },
        label = "score_anim"
    ) { value ->
        Text(
            text = number(value),
            style = style,
            maxLines = 1,
            color = color
        )
    }
}

/**
 * Interactive Theme Preview Card displaying real color swatches (Paper + Accent + Red Suit).
 */
@Composable
fun ThemeSwatchCard(
    title: String,
    paperColor: Color,
    primarySwatch: Color,
    accentSwatch: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalLammaColors.current
    Surface(
        modifier = modifier
            .heightIn(min = 76.dp)
            .bouncyClickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else ext.cardFace,
        shadowElevation = if (selected) 5.dp else 2.dp,
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) ext.goldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(paperColor).padding(1.dp))
                Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(primarySwatch))
                Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(accentSwatch))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun UpdateAvailableDialog(
    updateInfo: AppUpdateInfo,
    isDownloading: Boolean,
    progress: Float,
    failed: Boolean,
    onDownloadAndInstall: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        icon = { LammaIcon(R.drawable.ic_update, null, modifier = Modifier.size(30.dp), tint = LocalLammaColors.current.goldAccent) },
        title = { Text(stringResource(R.string.update_available_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.update_available_msg, updateInfo.tagName))
                if (updateInfo.notes.isNotBlank()) {
                    Text(
                        text = updateInfo.notes.lines().map { it.trimStart('#', ' ') }.filter { it.isNotBlank() }.take(6).joinToString("\n"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (failed && !isDownloading) {
                    Text(
                        text = stringResource(R.string.update_download_failed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (isDownloading) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                    )
                    Text(
                        text = stringResource(R.string.update_downloading, (progress * 100).toInt()),
                        style = MaterialTheme.typography.labelLarge,
                        color = LocalLammaColors.current.goldAccent
                    )
                }
            }
        },
        confirmButton = {
            Button(enabled = !isDownloading, onClick = onDownloadAndInstall) {
                Text(stringResource(R.string.update_download_install))
            }
        },
        dismissButton = {
            if (!isDownloading) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.update_later))
                }
            }
        }
    )
}
