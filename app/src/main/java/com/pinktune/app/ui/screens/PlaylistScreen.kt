@file:OptIn(ExperimentalMaterial3Api::class)

package com.pinktune.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pinktune.app.PinkViewModel
import com.pinktune.app.data.DemoData
import com.pinktune.app.data.UserData
import com.pinktune.app.ui.Actions
import com.pinktune.app.ui.components.*
import com.pinktune.app.ui.theme.PinkColors

@Composable
fun PlaylistScreen(id: String, vm: PinkViewModel, data: UserData, a: Actions) {
    val playlist = data.playlists.firstOrNull { it.id == id }
    var showRename by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    val favs = remember(data.favorites) { data.favorites.toSet() }

    if (playlist == null) { // e.g. just deleted
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            EmptyState(Icons.Rounded.QueueMusic, "Playlist not found", "It may have been deleted.")
            TextButton(onClick = a.back, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Go back", color = PinkColors.Accent) }
        }
        return
    }
    val songs = DemoData.songsOf(playlist.songIds)
    val totalSec = songs.sumOf { it.durationSec }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = a.back) { Icon(Icons.Rounded.ArrowBack, "Back", tint = PinkColors.Text) }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { showRename = true }) { Icon(Icons.Rounded.Edit, "Rename playlist", tint = PinkColors.Text) }
                IconButton(onClick = { showDelete = true }) { Icon(Icons.Rounded.Delete, "Delete playlist", tint = PinkColors.Accent) }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                PlaylistCover(playlist, Modifier.size(190.dp), RoundedCornerShape(28.dp))
                Spacer(Modifier.height(14.dp))
                Text(playlist.name, style = MaterialTheme.typography.headlineMedium, color = PinkColors.Text, textAlign = TextAlign.Center)
                Text(countText(songs.size, "song") + " • " + formatSec(totalSec), color = PinkColors.TextSecondary, fontSize = 14.sp)
                Spacer(Modifier.height(10.dp))
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.playSongs(songs, 0, false) }, enabled = songs.isNotEmpty(), shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = PinkColors.Accent, contentColor = Color.White)) {
                    Icon(Icons.Rounded.PlayArrow, null); Spacer(Modifier.width(4.dp)); Text("Play all")
                }
                OutlinedButton(onClick = { vm.playSongs(songs, 0, true) }, enabled = songs.isNotEmpty(), shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PinkColors.Accent)) {
                    Icon(Icons.Rounded.Shuffle, null)
                }
                OutlinedButton(onClick = { showAdd = true }, shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PinkColors.Accent)) {
                    Icon(Icons.Rounded.Add, null); Spacer(Modifier.width(4.dp)); Text("Add songs")
                }
            }
        }
        if (songs.isEmpty()) {
            item { EmptyState(Icons.Rounded.LibraryMusic, "This playlist is empty", "Tap “Add songs” to fill it with music ♡") }
        } else {
            songItems(songs, vm, favs, onMore = { vm.removeSongFromPlaylist(playlist.id, it.id) },
                moreIcon = Icons.Rounded.RemoveCircleOutline, moreLabel = "Remove from playlist")
        }
    }

    if (showRename) {
        TextInputDialog("Rename playlist", playlist.name, "Save", "Playlist name",
            onConfirm = { vm.renamePlaylist(playlist.id, it); showRename = false }, onDismiss = { showRename = false })
    }
    if (showDelete) {
        ConfirmDialog("Delete playlist?", "“${playlist.name}” will be deleted. Your songs stay in the library.", "Delete",
            onConfirm = { showDelete = false; vm.deletePlaylist(playlist.id); a.back() }, onDismiss = { showDelete = false })
    }
    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false }, containerColor = Color.White,
            title = { Text("Add songs", color = PinkColors.Text, fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(Modifier.heightIn(max = 380.dp)) {
                    items(DemoData.songs) { s ->
                        val has = s.id in playlist.songIds
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable {
                            if (has) vm.removeSongFromPlaylist(playlist.id, s.id) else vm.addSongToPlaylist(playlist.id, s.id)
                        }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            SongCover(s, Modifier.size(44.dp), RoundedCornerShape(12.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(s.title, color = PinkColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(s.artist, color = PinkColors.TextSecondary, fontSize = 12.sp, maxLines = 1)
                            }
                            Icon(if (has) Icons.Rounded.CheckCircle else Icons.Rounded.AddCircleOutline, null,
                                tint = if (has) PinkColors.Accent else PinkColors.TextSecondary)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAdd = false }) { Text("Done", color = PinkColors.Accent, fontWeight = FontWeight.Bold) } }
        )
    }
}
