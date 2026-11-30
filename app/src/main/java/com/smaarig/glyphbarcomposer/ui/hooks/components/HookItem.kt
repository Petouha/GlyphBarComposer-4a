package com.smaarig.glyphbarcomposer.ui.hooks.components
import com.smaarig.glyphbarcomposer.ui.theme.GbcColors
import com.smaarig.glyphbarcomposer.ui.theme.GbcShapes

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.smaarig.glyphbarcomposer.data.NotificationHookWithPlaylist
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HookItem(
    hookWithPlaylist: NotificationHookWithPlaylist,
    onDelete: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hook = hookWithPlaylist.hook
    val playlist = hookWithPlaylist.playlist
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Test button pulse animation
    var isTesting by remember { mutableStateOf(false) }
    val testScale by animateFloatAsState(
        targetValue = if (isTesting) 0.9f else 1f,
        animationSpec = tween(100),
        label = "test_scale"
    )

    // Debounce toggle to prevent rapid flipping
    var isToggling by remember { mutableStateOf(false) }

    // Stable lambda refs so callers don't cause recomposition
    val currentOnDelete by rememberUpdatedState(onDelete)
    val currentOnToggle by rememberUpdatedState(onToggle)
    val currentOnTest by rememberUpdatedState(onTest)

    // App icon: keyed strictly to packageName so it only re-runs when the
    // package changes, not on every recomposition caused by list state changes.
    // Falls back to PackageManager if iconBitmap wasn't pre-decoded.
    val appIcon = remember(hook.packageName) {
        runCatching {
            context.packageManager.getApplicationIcon(hook.packageName).toBitmap().asImageBitmap()
        }.getOrNull()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(GbcShapes.Card)
    ) {
        Surface(
            color = GbcColors.Surface,
            shape = GbcShapes.Card,
            border = BorderStroke(
                1.dp,
                if (hook.isEnabled) GbcColors.Accent else GbcColors.Border
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular App Icon
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(if (hook.isEnabled) GbcColors.SurfaceRaised else GbcColors.SurfaceDeep),
                    contentAlignment = Alignment.Center
                ) {
                    if (appIcon != null) {
                        Image(
                            bitmap = appIcon,
                            contentDescription = hook.appName,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(GbcColors.Background)
                        )
                    } else {
                        Text(
                            text = hook.appName.firstOrNull()?.uppercase() ?: "?",
                            color = GbcColors.TextMuted,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp
                        )
                    }
                }

                Spacer(Modifier.width(16.dp))

                // Info
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = hook.appName,
                        color = if (hook.isEnabled) GbcColors.TextPrimary else GbcColors.TextSecondary,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val base = when {
                        hook.notificationChannelName != null -> hook.notificationChannelName
                        hook.presetName != null -> "Preset: ${hook.presetName}"
                        playlist != null -> playlist.name
                        hook.isProgressSync -> "Progress Sync"
                        else -> "Notification Hook"
                    }
                    val subtitle = if (hook.notificationChannelName == null && hook.notificationType != "ALL") {
                        "${hook.notificationType} · $base"
                    } else {
                        base
                    }

                    Text(
                        text = subtitle,
                        color = if (hook.isEnabled) GbcColors.TextSecondary else GbcColors.TextPlaceholder,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val rules = buildList {
                        if (!hook.titleKeywords.isNullOrBlank()) add("title: \"${hook.titleKeywords}\"")
                        if (!hook.textKeywords.isNullOrBlank()) add("text: \"${hook.textKeywords}\"")
                    }.joinToString(" · ")
                    if (rules.isNotEmpty()) {
                        Text(
                            text = rules,
                            color = GbcColors.Accent.copy(alpha = 0.8f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Actions
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Test button
                    IconButton(
                        onClick = {
                            if (!isTesting) {
                                isTesting = true
                                currentOnTest()
                                scope.launch {
                                    delay(1500)
                                    isTesting = false
                                }
                            }
                        },
                        enabled = !isTesting && hook.isEnabled,
                        modifier = Modifier
                            .size(36.dp)
                            .scale(testScale)
                    ) {
                        if (isTesting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = GbcColors.WarningAlt,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Science,
                                contentDescription = "Test",
                                tint = if (hook.isEnabled) GbcColors.Warning else GbcColors.BorderStrong,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Delete button
                    IconButton(
                        onClick = { currentOnDelete() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = GbcColors.Danger.copy(alpha = 0.8f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Toggle
                    Switch(
                        checked = hook.isEnabled,
                        onCheckedChange = { newVal ->
                            if (!isToggling) {
                                isToggling = true
                                currentOnToggle(newVal)
                                scope.launch {
                                    delay(300)
                                    isToggling = false
                                }
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = GbcColors.TextPrimary,
                            checkedTrackColor = GbcColors.Accent,
                            uncheckedThumbColor = GbcColors.TextDisabled,
                            uncheckedTrackColor = GbcColors.SurfaceRaised,
                            uncheckedBorderColor = GbcColors.BorderStrong
                        ),
                        modifier = Modifier.scale(0.85f)
                    )
                }
            }
        }
    }
}