@file:OptIn(ExperimentalMaterial3Api::class)

package com.pinktune.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
import java.util.Calendar

@Composable
fun HomeScreen(vm: PinkViewModel, data: UserData, a: Actions) {
    val favs = remember(data.favorites) { data.favorites.toSet() }
    val recents = remember(data.recents) { DemoData.songsOf(data.recents) }
    val popular = remember { DemoData.popular.take(5) }
    var menuSong by remember { mutableStateOf<Song?>(null) }

    val featured = data.playlists.firstOrNull { it.id == "p2" } ?: data.playlists.firstOrNull()
    val featuredSongs = featured?.let { DemoData.songsOf(it.songIds) }?.takeIf { it.isNotEmpty() } ?: popular

    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greeting = when { hour < 12 -> "Good morning"; hour < 18 -> "Good afternoon"; else -> "Good evening" }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        // ---- header: logo, greeting, search
        item {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PinkLogo(Modifier.weight(1f))
                    if (data.sparkles) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = PinkColors.Primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                    }
                    Box(Modifier.clip(androidx.compose.foundation.shape.CircleShape).clickable { a.goTab(Routes.PROFILE) }) {
                        Avatar(data.avatar, 40.dp)
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("$greeting, ${data.username} ♡", style = MaterialTheme.typography.headlineMedium, color = PinkColors.Text)
                Text("Your little world of music ♡", color = PinkColors.TextSecondary, fontSize = 14.sp)
                Spacer(Modifier.height(16.dp))
                FakeSearchBar(onClick = { a.goTab(Routes.EXPLORE) })
            }
        }

        // ---- featured playlist
        item {
            Box(
                Modifier.padding(horizontal = 20.dp, vertical = 8.dp).fillMaxWidth().height(176.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(PinkColors.Primary, PinkColors.Accent)))
                    .clickable { featured?.let { a.openPlaylist(it.id) } }
            ) {
                Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(14.dp).size(20.dp))
                if (featured != null) {
                    PlaylistCover(featured, Modifier.align(Alignment.CenterEnd).padding(end = 18.dp).size(112.dp))
                }
                Column(Modifier.align(Alignment.CenterStart).padding(start = 20.dp).fillMaxWidth(0.55f)) {
                    Text("FEATURED PLAYLIST", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(featured?.name ?: "Pink Top Hits", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2)
                    Text(countText(featuredSongs.size, "song"), color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { vm.playSongs(featuredSongs) }, shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = PinkColors.Accent)) {
                        Icon(Icons.Rounded.PlayArrow, null); Spacer(Modifier.width(4.dp)); Text("Play")
                    }
                }
            }
        }

        // ---- recently played
        item { SectionHeader("Recently played", Modifier.padding(top = 8.dp)) }
        item {
            if (recents.isEmpty()) {
                EmptyState(Icons.Rounded.MusicNote, "Nothing played yet", "Play a song and it will show up here ♡")
            } else {
                LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    itemsIndexed(recents.take(10)) { i, s ->
                        SongSquare(s, onClick = { vm.playSongs(recents, i) }, modifier = Modifier.width(130.dp))
                    }
                }
            }
        }

        // ---- popular
        item { SectionHeader("Popular music", Modifier.padding(top = 12.dp), "See all", { a.goTab(Routes.MUSIC) }) }
        item {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                popular.forEachIndexed { i, _ -> VmSongRow(popular, i, vm, favs, onMore = { menuSong = it }) }
            }
        }

        // ---- recommended playlists
        item { SectionHeader("Recommended playlists", Modifier.padding(top = 12.dp)) }
        item {
            if (data.playlists.isEmpty()) {
                EmptyState(Icons.Rounded.QueueMusic, "No playlists yet", "Create one in the Music tab ♡")
            } else {
                LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    itemsIndexed(data.playlists) { _, p ->
                        PlaylistCard(p, onClick = { a.openPlaylist(p.id) }, modifier = Modifier.width(150.dp))
                    }
                }
            }
        }

        // ---- recommended videos
        item { SectionHeader("Recommended videos", Modifier.padding(top = 12.dp), "See all", { a.goTab(Routes.VIDEOS) }) }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                itemsIndexed(DemoData.videos) { _, v ->
                    VideoCard(v, onClick = { a.openVideo(v.id) }, modifier = Modifier.width(230.dp))
                }
            }
        }
    }
    AddToPlaylistHost(menuSong, vm, data) { menuSong = null }
}
