@file:OptIn(ExperimentalMaterial3Api::class)

package com.pinktune.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pinktune.app.PinkViewModel
import com.pinktune.app.data.DemoData
import com.pinktune.app.data.Song
import com.pinktune.app.data.UserData
import com.pinktune.app.ui.Actions
import com.pinktune.app.ui.components.*
import com.pinktune.app.ui.theme.PinkColors

private enum class MusicTab(val label: String) {
    ALL("All songs"), PLAYLISTS("Playlists"), ARTISTS("Artists"), ALBUMS("Albums"),
    CATEGORIES("Categories"), RECENT("Recent"), POPULAR("Popular"), FAVORITES("Favorites")
}

@Composable
fun MusicScreen(vm: PinkViewModel, data: UserData, a: Actions) {
    // rememberSaveable + saveState in the NavHost = the tab is remembered when you come back
    var tabName by rememberSaveable { mutableStateOf(MusicTab.ALL.name) }
    var drill by rememberSaveable { mutableStateOf<String?>(null) }
    var menuSong by remember { mutableStateOf<Song?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    val tab = MusicTab.valueOf(tabName)
    val favs = remember(data.favorites) { data.favorites.toSet() }

    Column(Modifier.fillMaxSize()) {
        Text("Your Music", style = MaterialTheme.typography.headlineMedium, color = PinkColors.Text,
            modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 10.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(MusicTab.values().toList()) { t ->
                PinkChip(t.label, t == tab, { tabName = t.name; drill = null })
            }
        }
        Spacer(Modifier.height(6.dp))

        val grouped = tab == MusicTab.ARTISTS || tab == MusicTab.ALBUMS || tab == MusicTab.CATEGORIES

        when {
            tab == MusicTab.PLAYLISTS -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(150.dp), contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Button(onClick = { showCreate = true }, shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = PinkColors.Accent, contentColor = Color.White)) {
                            Icon(Icons.Rounded.Add, null); Spacer(Modifier.width(6.dp)); Text("New playlist")
                        }
                    }
                    if (data.playlists.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            EmptyState(Icons.Rounded.QueueMusic, "No playlists yet", "Tap “New playlist” to make your first one ♡")
                        }
                    }
                    items(data.playlists) { p -> PlaylistCard(p, { a.openPlaylist(p.id) }) }
                }
            }
            grouped && drill == null -> {
                val groups: List<String> = when (tab) {
                    MusicTab.ARTISTS -> DemoData.artists
                    MusicTab.ALBUMS -> DemoData.albums
                    else -> DemoData.songCategories
                }
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
                    items(groups) { g ->
                        val list = songsForGroup(tab, g)
                        val sub = if (tab == MusicTab.ALBUMS) "${list.first().artist} • " + countText(list.size, "song") else countText(list.size, "song")
                        SimpleRow(g, sub, onClick = { drill = g }, leading = { SongCover(list.first(), Modifier.size(52.dp), RoundedCornerShape(14.dp)) },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                    }
                }
            }
            else -> {
                val songs: List<Song> = when (tab) {
                    MusicTab.ALL -> DemoData.songs
                    MusicTab.RECENT -> DemoData.songsOf(data.recents)
                    MusicTab.POPULAR -> DemoData.popular
                    MusicTab.FAVORITES -> DemoData.songsOf(data.favorites)
                    else -> songsForGroup(tab, drill ?: "")
                }
                if (drill != null) {
                    Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        IconButton(onClick = { drill = null }) { Icon(Icons.Rounded.ArrowBack, "Back", tint = PinkColors.Text) }
                        Text(drill ?: "", style = MaterialTheme.typography.titleLarge, color = PinkColors.Text)
                    }
                }
                if (songs.isEmpty()) {
                    when (tab) {
                        MusicTab.FAVORITES -> EmptyState(Icons.Rounded.FavoriteBorder, "No favorites yet", "Tap the heart on a song and it will appear here ♡")
                        MusicTab.RECENT -> EmptyState(Icons.Rounded.History, "Nothing played yet", "Songs you play will show up here.")
                        else -> EmptyState(Icons.Rounded.MusicNote, "No songs here", "Nothing to show yet.")
                    }
                } else {
                    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
                        item { PlayAllBar({ vm.playSongs(songs, 0, false) }, { vm.playSongs(songs, 0, true) }) }
                        songItems(songs, vm, favs) { menuSong = it }
                    }
                }
            }
        }
    }

    if (showCreate) {
        TextInputDialog("New playlist", "", "Create", "Playlist name",
            onConfirm = { name -> showCreate = false; a.openPlaylist(vm.createPlaylist(name)) },
            onDismiss = { showCreate = false })
    }
    AddToPlaylistHost(menuSong, vm, data) { menuSong = null }
}

private fun songsForGroup(tab: MusicTab, name: String): List<Song> = DemoData.songs.filter {
    when (tab) {
        MusicTab.ARTISTS -> it.artist == name
        MusicTab.ALBUMS -> it.album == name
        else -> it.category == name
    }
}
