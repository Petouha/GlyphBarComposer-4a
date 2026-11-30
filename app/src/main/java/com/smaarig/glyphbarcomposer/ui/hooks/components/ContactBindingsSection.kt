package com.smaarig.glyphbarcomposer.ui.hooks.components

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smaarig.glyphbarcomposer.data.ContactBinding
import com.smaarig.glyphbarcomposer.data.ContactBindingWithPlaylist
import com.smaarig.glyphbarcomposer.data.PlaylistWithSteps
import kotlinx.coroutines.launch

/**
 * "Essential notifications"-style overrides: bind a specific contact to its own
 * glyph sequence. When a notification from that contact matches a hook, the
 * contact's sequence plays instead of the hook's.
 */
@Composable
fun ContactBindingsSection(
    bindings: List<ContactBindingWithPlaylist>,
    playlists: List<PlaylistWithSteps>,
    hasContactsPermission: () -> Boolean,
    resolveContact: suspend (Uri) -> Pair<String, String>?,
    onSaveBinding: (contactId: String, contactName: String, playlistId: Long) -> Unit,
    onDeleteBinding: (ContactBinding) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var pendingContact by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showPlaylistDialog by remember { mutableStateOf(false) }

    val pickContactLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickContact()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val resolved = resolveContact(uri)
            if (resolved != null) {
                pendingContact = resolved
                showPlaylistDialog = true
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) pickContactLauncher.launch(null)
    }

    Surface(
        color = Color(0xFF111111),
        shape = RoundedCornerShape(24.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color(0xFF00C853),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Contact Overrides",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "A bound contact plays its own sequence when one of its notifications triggers a hook",
                color = Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            if (bindings.isEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "No contacts bound yet",
                    color = Color(0xFF555555),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    bindings.forEach { bindingWithPlaylist ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF1A1A1A), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    bindingWithPlaylist.binding.contactName,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "→ ${bindingWithPlaylist.playlist.name}",
                                    color = Color(0xFF00C853),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { onDeleteBinding(bindingWithPlaylist.binding) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RemoveCircleOutline,
                                    contentDescription = "Remove ${bindingWithPlaylist.binding.contactName}",
                                    tint = Color(0xFFFF5252),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    if (hasContactsPermission()) {
                        pickContactLauncher.launch(null)
                    } else {
                        permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("ADD CONTACT", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }

    // Playlist picker for the freshly picked contact
    val contact = pendingContact
    if (showPlaylistDialog && contact != null) {
        AlertDialog(
            onDismissRequest = {
                showPlaylistDialog = false
                pendingContact = null
            },
            title = {
                Text(
                    "Sequence for ${contact.second}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    if (playlists.isEmpty()) {
                        Text(
                            "No sequences yet — create one in the Library tab first.",
                            color = Color.Gray
                        )
                    }
                    playlists.forEach { playlistWithSteps ->
                        TextButton(
                            onClick = {
                                onSaveBinding(contact.first, contact.second, playlistWithSteps.playlist.id)
                                showPlaylistDialog = false
                                pendingContact = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                playlistWithSteps.playlist.name,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = {
                    showPlaylistDialog = false
                    pendingContact = null
                }) {
                    Text("CANCEL", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF111111),
            shape = RoundedCornerShape(28.dp)
        )
    }
}
