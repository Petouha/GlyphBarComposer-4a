package com.smaarig.glyphbarcomposer.ui.screens
import com.smaarig.glyphbarcomposer.ui.theme.GbcColors
import com.smaarig.glyphbarcomposer.ui.theme.GbcShapes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smaarig.glyphbarcomposer.data.PlaylistWithSteps
import com.smaarig.glyphbarcomposer.ui.hooks.components.NotificationTypeSelector
import com.smaarig.glyphbarcomposer.ui.viewmodel.AppInfo
import com.smaarig.glyphbarcomposer.utils.AppNotificationChannel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HookAddSheet(
    selectedApp: AppInfo,
    channels: List<AppNotificationChannel>,
    isLoadingChannels: Boolean,
    playlists: List<PlaylistWithSteps>,
    onConfirm: (
        channelId: String?,
        channelName: String?,
        notificationType: String,
        playlistId: Long?,
        presetName: String?,
        isProgressSync: Boolean,
        titleKeywords: String?,
        textKeywords: String?
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val isProgressOnly = selectedApp.isProgressOnly

    var selectedPlaylistId by remember { mutableStateOf<Long?>(null) }
    var selectedPresetName by remember { mutableStateOf<String?>(null) }
    var isProgressSync by remember { mutableStateOf(isProgressOnly) }
    var titleKeywords by remember { mutableStateOf("") }
    var textKeywords by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf("ALL") }
    var selectedChannel by remember { mutableStateOf<AppNotificationChannel?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .background(GbcColors.Background)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "ADD HOOK — ${selectedApp.appName.uppercase()}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = GbcColors.TextPrimary,
                fontFamily = com.smaarig.glyphbarcomposer.ui.theme.nothingFont,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(14.dp))
        }

        if (isProgressOnly) {
            item {
                Surface(
                    shape = GbcShapes.Row,
                    color = GbcColors.Surface,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, GbcColors.Accent.copy(alpha = 0.5f))
                ) {
                    Row(
                        Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(GbcColors.Accent.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Sync,
                                contentDescription = null,
                                tint = GbcColors.Accent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                "Sync Progress Bar",
                                color = GbcColors.TextPrimary,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            )
                            Text(
                                "is selected for ${selectedApp.appName}",
                                color = GbcColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(2.dp))
                Text(
                    "Media apps automatically sync their progress to your Glyph lights. No sequence selection needed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GbcColors.TextDisabled,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        } else {
            item {
                SectionLabel("TRIGGER — NOTIFICATION TYPE")
                Spacer(Modifier.height(8.dp))
                NotificationTypeSelector(selectedCategoryId) { selectedCategoryId = it }
            }

            if (isLoadingChannels) {
                item {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Loading channels…",
                        style = MaterialTheme.typography.bodySmall,
                        color = GbcColors.TextFaint
                    )
                }
            } else if (channels.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(8.dp))
                    SectionLabel("CHANNEL (OPTIONAL — PRECISE CHANNEL WINS OVER CATEGORY)")
                    Spacer(Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ChannelRow(
                            name = "All channels",
                            selected = selectedChannel == null,
                            onClick = { selectedChannel = null }
                        )
                        channels.forEach { ch ->
                            ChannelRow(
                                name = ch.name,
                                selected = selectedChannel?.id == ch.id,
                                onClick = { selectedChannel = ch }
                            )
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(16.dp))
                SectionLabel("PRESET SEQUENCES")
                Spacer(Modifier.height(8.dp))
            }

            items(com.smaarig.glyphbarcomposer.ui.library.components.presetSequences) { preset ->
                PlaylistRow(
                    name = preset.name,
                    subtitle = preset.description,
                    selected = selectedPresetName == preset.name,
                    onClick = {
                        selectedPresetName = if (selectedPresetName == preset.name) null else preset.name
                        selectedPlaylistId = null
                        isProgressSync = false
                    }
                )
            }

            item {
                Spacer(Modifier.height(16.dp))
                SectionLabel("MY SEQUENCES")
                Spacer(Modifier.height(8.dp))
            }

            if (playlists.isEmpty()) {
                item {
                    Text(
                        "No sequences yet. Create one in the Composer tab first.",
                        style = MaterialTheme.typography.bodySmall,
                        color = GbcColors.Danger,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                items(playlists, key = { it.playlist.id }) { pwSteps ->
                    val pl = pwSteps.playlist
                    PlaylistRow(
                        name = pl.name,
                        subtitle = "${pwSteps.steps.size} steps",
                        selected = selectedPlaylistId == pl.id,
                        onClick = {
                            selectedPlaylistId = if (selectedPlaylistId == pl.id) null else pl.id
                            selectedPresetName = null
                            isProgressSync = false
                        }
                    )
                }
            }

            item {
                Spacer(Modifier.height(16.dp))
                SectionLabel("RULES (OPTIONAL)")
                Spacer(Modifier.height(4.dp))
                Text(
                    "Only trigger when the notification matches. Comma-separated keywords, any match wins (case-insensitive). Empty = all notifications.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GbcColors.TextDisabled,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = titleKeywords,
                    onValueChange = { titleKeywords = it },
                    label = { Text("Title contains…") },
                    placeholder = { Text("e.g. sender name: Marie, Boss", color = GbcColors.TextDisabled) },
                    singleLine = true,
                    shape = GbcShapes.Field,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GbcColors.Accent,
                        unfocusedBorderColor = GbcColors.BorderInput,
                        focusedTextColor = GbcColors.TextPrimary,
                        unfocusedTextColor = GbcColors.TextPrimary,
                        cursorColor = GbcColors.TextPrimary,
                        focusedLabelColor = GbcColors.Accent,
                        unfocusedLabelColor = GbcColors.TextMuted,
                        focusedContainerColor = GbcColors.FieldFocused,
                        unfocusedContainerColor = GbcColors.SurfaceRaised
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = textKeywords,
                    onValueChange = { textKeywords = it },
                    label = { Text("Text contains…") },
                    placeholder = { Text("e.g. urgent, call me", color = GbcColors.TextDisabled) },
                    singleLine = true,
                    shape = GbcShapes.Field,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GbcColors.Accent,
                        unfocusedBorderColor = GbcColors.BorderInput,
                        focusedTextColor = GbcColors.TextPrimary,
                        unfocusedTextColor = GbcColors.TextPrimary,
                        cursorColor = GbcColors.TextPrimary,
                        focusedLabelColor = GbcColors.Accent,
                        unfocusedLabelColor = GbcColors.TextMuted,
                        focusedContainerColor = GbcColors.FieldFocused,
                        unfocusedContainerColor = GbcColors.SurfaceRaised
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Spacer(Modifier.height(22.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = GbcShapes.Button,
                    border = BorderStroke(1.dp, GbcColors.BorderStrong),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GbcColors.TextSecondary)
                ) {
                    Text(
                        "CANCEL",
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp
                    )
                }

                Button(
                    onClick = {
                        onConfirm(
                            selectedChannel?.id, selectedChannel?.name, selectedCategoryId,
                            selectedPlaylistId, selectedPresetName, isProgressSync,
                            titleKeywords, textKeywords
                        )
                    },
                    enabled = isProgressSync || selectedPlaylistId != null || selectedPresetName != null,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = GbcShapes.Button,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GbcColors.TextPrimary,
                        contentColor = GbcColors.Background,
                        disabledContainerColor = GbcColors.SurfaceRaised,
                        disabledContentColor = GbcColors.TextPlaceholder
                    )
                ) {
                    Text(
                        "ADD HOOK",
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ChannelRow(
    name: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = if (selected) GbcColors.SurfaceRaised else GbcColors.SurfaceAlt,
        shape = GbcShapes.RowSmall,
        border = BorderStroke(1.dp, if (selected) GbcColors.Accent else GbcColors.Border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                name,
                color = if (selected) GbcColors.TextPrimary else GbcColors.TextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = GbcColors.Accent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = GbcColors.TextFaint,
        fontSize = 11.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 1.sp
    )
}

@Composable
private fun PlaylistRow(
    name: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = if (selected) GbcColors.SurfaceRaised else GbcColors.SurfaceAlt,
        shape = GbcShapes.Row,
        border = BorderStroke(1.dp, if (selected) GbcColors.Accent else GbcColors.Surface)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    name,
                    color = if (selected) GbcColors.TextPrimary else GbcColors.TextSecondary,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
                Text(
                    subtitle,
                    color = if (selected) GbcColors.Accent.copy(alpha = 0.7f) else GbcColors.TextPlaceholder,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = GbcColors.Accent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
