@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.pinktune.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pinktune.app.PinkViewModel
import com.pinktune.app.data.DemoData
import com.pinktune.app.data.Song
import com.pinktune.app.data.UserData
import com.pinktune.app.ui.Actions
import com.pinktune.app.ui.Routes
import com.pinktune.app.ui.components.*
import com.pinktune.app.ui.theme.PinkColors

@Composable
fun ProfileScreen(vm: PinkViewModel, data: UserData, a: Actions) {
    val favs = remember(data.favorites) { data.favorites.toSet() }
    val favSongs = remember(data.favorites) { DemoData.songsOf(data.favorites) }
    val recents = remember(data.recents) { DemoData.songsOf(data.recents) }
    var menuSong by remember { mutableStateOf<Song?>(null) }
    var showEdit by remember { mutableStateOf(false) }
    var showCreate by remember { mutableStateOf(false) }
    var showReset by remember { mutableStateOf(false) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        // ---- avatar + name
        item {
            Column(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.clickable { showEdit = true }) {
                    Avatar(data.avatar, 100.dp)
                    Box(Modifier.align(Alignment.BottomEnd).size(30.dp).clip(CircleShape).background(PinkColors.Accent),
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Edit, "Edit profile", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(data.username, style = MaterialTheme.typography.headlineMedium, color = PinkColors.Text)
                Text("PinkTune listener ♡", color = PinkColors.TextSecondary, fontSize = 14.sp)
            }
        }
        // ---- stats
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(data.favorites.size.toString(), "Favorites", Modifier.weight(1f))
                StatCard(data.playlists.size.toString(), "Playlists", Modifier.weight(1f))
                StatCard(data.recents.size.toString(), "Played", Modifier.weight(1f))
            }
        }
        // ---- favorite songs
        item { SectionHeader("Favorite songs", actionText = "See all", onAction = { a.goTab(Routes.MUSIC) }) }
        if (favSongs.isEmpty()) {
            item { EmptyState(Icons.Rounded.FavoriteBorder, "No favorites yet", "Tap the heart on any song ♡") }
        } else {
            val shown = favSongs.take(4)
            items(shown.size) { i -> Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) { VmSongRow(favSongs, i, vm, favs, { menuSong = it }) } }
        }
        // ---- created playlists
        item { SectionHeader("My playlists", Modifier.padding(top = 8.dp), "New", { showCreate = true }) }
        item {
            if (data.playlists.isEmpty()) {
                EmptyState(Icons.Rounded.QueueMusic, "No playlists", "Create your first playlist ♡")
            } else {
                LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(data.playlists) { p -> PlaylistCard(p, { a.openPlaylist(p.id) }, Modifier.width(130.dp)) }
                }
            }
        }
        // ---- recently played
        item { SectionHeader("Recently played", Modifier.padding(top = 8.dp)) }
        if (recents.isEmpty()) {
            item { EmptyState(Icons.Rounded.History, "Nothing played yet", "Your listening history will appear here.") }
        } else {
            items(minOf(4, recents.size)) { i -> Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) { VmSongRow(recents, i, vm, favs, { menuSong = it }) } }
        }
        // ---- settings
        item { SectionHeader("Settings", Modifier.padding(top = 8.dp)) }
        item {
            Card(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(vertical = 6.dp)) {
                    SettingSwitch("Save search history", data.saveHistory) { vm.setSaveHistory(it) }
                    SettingSwitch("Sparkle decorations", data.sparkles) { vm.setSparkles(it) }
                    SettingAction(Icons.Rounded.DeleteSweep, "Clear search history") { vm.clearSearchHistory() }
                    SettingAction(Icons.Rounded.RestartAlt, "Reset all app data") { showReset = true }
                }
            }
        }
        // ---- about
        item { SectionHeader("About PinkTune", Modifier.padding(top = 8.dp)) }
        item {
            Card(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PinkColors.Secondary)) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    PinkLogo()
                    Text("Your little world of music ♡", color = PinkColors.TextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Version 1.0 — a music and video player made as a university project for “Media and Audio Applications”.\n\n" +
                            "Built with Kotlin, Jetpack Compose, Material 3, Media3 ExoPlayer and DataStore. " +
                            "All songs and videos are original demo media created for this app.",
                        color = PinkColors.Text, fontSize = 13.sp, textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    if (showEdit) EditProfileDialog(data.username, data.avatar,
        onSave = { n, av -> vm.setUsername(n); vm.setAvatar(av); showEdit = false }, onDismiss = { showEdit = false })
    if (showCreate) TextInputDialog("New playlist", "", "Create", "Playlist name",
        onConfirm = { showCreate = false; a.openPlaylist(vm.createPlaylist(it)) }, onDismiss = { showCreate = false })
    if (showReset) ConfirmDialog("Reset all data?", "Favorites, playlists, history and your profile go back to the starter demo content.", "Reset",
        onConfirm = { vm.resetAllData(); showReset = false }, onDismiss = { showReset = false })
    AddToPlaylistHost(menuSong, vm, data) { menuSong = null }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier) {
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 1.dp) {
        Column(Modifier.padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = PinkColors.Accent)
            Text(label, fontSize = 12.sp, color = PinkColors.TextSecondary)
        }
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = PinkColors.Text, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PinkColors.Accent))
    }
}

@Composable
private fun SettingAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = PinkColors.Accent)
        Spacer(Modifier.width(12.dp))
        Text(label, color = PinkColors.Text)
    }
}

@Composable
private fun EditProfileDialog(name: String, avatar: Int, onSave: (String, Int) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(name) }
    var selected by remember { mutableStateOf(avatar) }
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = Color.White,
        title = { Text("Edit profile", color = PinkColors.Text, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(value = text, onValueChange = { if (it.length <= 20) text = it }, singleLine = true, label = { Text("Username") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PinkColors.Accent, focusedLabelColor = PinkColors.Accent, cursorColor = PinkColors.Accent))
                Spacer(Modifier.height(14.dp))
                Text("Choose an avatar", color = PinkColors.TextSecondary, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (i in 0 until avatarCount) {
                        Box(Modifier.clip(CircleShape).clickable { selected = i }
                            .then(if (i == selected) Modifier.border(3.dp, PinkColors.Accent, CircleShape) else Modifier)) {
                            Avatar(i, 48.dp, Modifier.padding(3.dp))
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(text, selected) }, enabled = text.isNotBlank()) { Text("Save", color = PinkColors.Accent, fontWeight = FontWeight.Bold) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = PinkColors.TextSecondary) } }
    )
}
