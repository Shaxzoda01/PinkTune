@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.pinktune.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pinktune.app.PinkViewModel
import com.pinktune.app.data.DemoData
import com.pinktune.app.data.Song
import com.pinktune.app.data.UserData
import com.pinktune.app.ui.Actions
import com.pinktune.app.ui.components.*
import com.pinktune.app.ui.theme.PinkColors

@Composable
fun ExploreScreen(vm: PinkViewModel, data: UserData, a: Actions) {
    var query by rememberSaveable { mutableStateOf("") }
    var menuSong by remember { mutableStateOf<Song?>(null) }
    val focus = LocalFocusManager.current
    val favs = remember(data.favorites) { data.favorites.toSet() }
    val q = query.trim()

    Column(Modifier.fillMaxSize()) {
        Text("Explore", style = MaterialTheme.typography.headlineMedium, color = PinkColors.Text,
            modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 12.dp))
        SearchField(query, { query = it }, onSearch = { vm.addSearchHistory(q); focus.clearFocus() },
            modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(8.dp))

        if (q.isEmpty()) {
            // ---------------- nothing typed: history + browse sections
            val recommended = remember { DemoData.popular.drop(5).take(3) }
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
                if (data.saveHistory && data.searchHistory.isNotEmpty()) {
                    item { SectionHeader("Recent searches", actionText = "Clear all", onAction = { vm.clearSearchHistory() }) }
                    item {
                        FlowRow(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            data.searchHistory.forEach { h ->
                                Surface(shape = RoundedCornerShape(50), color = Color.White, shadowElevation = 1.dp,
                                    onClick = { query = h }) {
                                    Row(Modifier.padding(start = 14.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.History, null, tint = PinkColors.TextSecondary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(h, color = PinkColors.Text, fontSize = 14.sp)
                                        IconButton(onClick = { vm.removeSearchHistory(h) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Rounded.Close, "Remove", tint = PinkColors.TextSecondary, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item { SectionHeader("Browse by mood", Modifier.padding(top = 8.dp)) }
                item {
                    FlowRow(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DemoData.songCategories.forEach { c -> PinkChip(c, false, { query = c }) }
                    }
                }
                item { SectionHeader("Artists", Modifier.padding(top = 12.dp)) }
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        itemsIndexed(DemoData.artists) { _, name ->
                            val first = DemoData.songs.first { it.artist == name }
                            Column(Modifier.width(84.dp).clip(RoundedCornerShape(16.dp)).clickable { query = name },
                                horizontalAlignment = Alignment.CenterHorizontally) {
                                SongCover(first, Modifier.size(76.dp), CircleShape)
                                Spacer(Modifier.height(6.dp))
                                Text(name, fontSize = 12.sp, color = PinkColors.Text, fontWeight = FontWeight.SemiBold,
                                    maxLines = 2, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
                item { SectionHeader("Albums", Modifier.padding(top = 12.dp)) }
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        itemsIndexed(DemoData.albums) { _, album ->
                            val first = DemoData.songs.first { it.album == album }
                            Column(Modifier.width(120.dp).clip(RoundedCornerShape(18.dp)).clickable { query = album }) {
                                SongCover(first, Modifier.fillMaxWidth().aspectRatio(1f))
                                Spacer(Modifier.height(6.dp))
                                Text(album, fontSize = 13.sp, color = PinkColors.Text, fontWeight = FontWeight.SemiBold,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(first.artist, fontSize = 11.sp, color = PinkColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                item { SectionHeader("Recommended for you", Modifier.padding(top = 12.dp)) }
                songItems(recommended, vm, favs) { menuSong = it }
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        itemsIndexed(DemoData.videos) { _, v ->
                            VideoCard(v, { a.openVideo(v.id) }, Modifier.width(200.dp))
                        }
                    }
                }
            }
        } else {
            // ---------------- searching: results update on every keystroke
            val songs = remember(q) {
                DemoData.songs.filter {
                    it.title.contains(q, true) || it.artist.contains(q, true) ||
                        it.album.contains(q, true) || it.category.contains(q, true)
                }
            }
            val artists = remember(q) { DemoData.artists.filter { it.contains(q, true) } }
            val playlists = data.playlists.filter { it.name.contains(q, true) }
            val videos = remember(q) {
                DemoData.videos.filter { it.title.contains(q, true) || it.description.contains(q, true) || it.category.contains(q, true) }
            }

            if (songs.isEmpty() && artists.isEmpty() && playlists.isEmpty() && videos.isEmpty()) {
                EmptyState(Icons.Rounded.SearchOff, "No results for “$q”", "Try another word, like an artist, a mood or a playlist name.")
            } else {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
                    if (artists.isNotEmpty()) {
                        item { SectionHeader("Artists") }
                        artists.forEach { name ->
                            item {
                                val list = DemoData.songs.filter { it.artist == name }
                                SimpleRow(name, countText(list.size, "song") + " • tap to play", onClick = { vm.addSearchHistory(q); vm.playSongs(list) },
                                    leading = { SongCover(list.first(), Modifier.size(48.dp), CircleShape) },
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), trailingIcon = Icons.Rounded.PlayArrow)
                            }
                        }
                    }
                    if (songs.isNotEmpty()) {
                        item { SectionHeader("Songs") }
                        songItems(songs, vm, favs) { menuSong = it }
                    }
                    if (playlists.isNotEmpty()) {
                        item { SectionHeader("Playlists") }
                        playlists.forEach { p ->
                            item {
                                SimpleRow(p.name, countText(p.songIds.size, "song"), onClick = { vm.addSearchHistory(q); a.openPlaylist(p.id) },
                                    leading = { PlaylistCover(p, Modifier.size(48.dp), RoundedCornerShape(14.dp)) },
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                            }
                        }
                    }
                    if (videos.isNotEmpty()) {
                        item { SectionHeader("Videos") }
                        videos.forEach { v ->
                            item {
                                SimpleRow(v.title, v.description, onClick = { vm.addSearchHistory(q); a.openVideo(v.id) },
                                    leading = { VideoThumb(v, Modifier.width(88.dp).aspectRatio(16f / 9f)) },
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
    AddToPlaylistHost(menuSong, vm, data) { menuSong = null }
}

