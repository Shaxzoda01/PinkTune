@file:OptIn(ExperimentalMaterial3Api::class)

package com.pinktune.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import com.pinktune.app.PinkViewModel
import com.pinktune.app.data.Song
import com.pinktune.app.data.UserData
import com.pinktune.app.ui.Actions
import com.pinktune.app.ui.components.*
import com.pinktune.app.ui.theme.PinkColors

/** Full-screen player: cover, title, seek bar, time, shuffle / previous / play / next / repeat, volume, favorite. */
@Composable
fun NowPlayingScreen(vm: PinkViewModel, data: UserData, a: Actions) {
    val song = vm.current
    var dragging by remember { mutableStateOf<Float?>(null) } // value while the finger is on the seek bar
    var menuSong by remember { mutableStateOf<Song?>(null) }

    if (song == null) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            EmptyState(Icons.Rounded.MusicNote, "Nothing is playing", "Pick a song and it will appear here ♡")
            TextButton(onClick = a.back, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Go back", color = PinkColors.Accent) }
        }
        return
    }

    val dur = vm.durationMs
    val fraction = dragging ?: if (dur > 0) (vm.positionMs / dur.toFloat()).coerceIn(0f, 1f) else 0f
    val shownPos = dragging?.let { (it * dur).toLong() } ?: vm.positionMs
    val isFav = song.id in data.favorites
    val coverScale by animateFloatAsState(if (vm.isPlaying) 1f else 0.88f, tween(400), label = "coverScale")

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = a.back) { Icon(Icons.Rounded.KeyboardArrowDown, "Close player", tint = PinkColors.Text, modifier = Modifier.size(32.dp)) }
            Text("Now Playing ♡", color = PinkColors.Text, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            IconButton(onClick = { menuSong = song }) { Icon(Icons.Rounded.PlaylistAdd, "Add to playlist", tint = PinkColors.Text) }
        }
        Spacer(Modifier.height(16.dp))
        Box(contentAlignment = Alignment.Center) {
            SongCover(song, Modifier.fillMaxWidth(0.8f).widthIn(max = 340.dp).aspectRatio(1f).scale(coverScale), RoundedCornerShape(32.dp))
        }
        Spacer(Modifier.height(24.dp))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(song.title, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = PinkColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.artist + " • " + song.album, color = PinkColors.TextSecondary, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = { vm.toggleFavorite(song.id) }) {
                Icon(if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    if (isFav) "Remove from favorites" else "Add to favorites",
                    tint = if (isFav) PinkColors.Accent else PinkColors.TextSecondary, modifier = Modifier.size(30.dp))
            }
        }

        // ---- seek bar + times
        Slider(
            value = fraction,
            onValueChange = { dragging = it },
            onValueChangeFinished = {
                dragging?.let { f -> if (dur > 0) vm.seekTo((f * dur).toLong()) }
                dragging = null
            },
            colors = SliderDefaults.colors(thumbColor = PinkColors.Accent, activeTrackColor = PinkColors.Accent, inactiveTrackColor = PinkColors.Secondary)
        )
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
            Text(formatMs(shownPos), fontSize = 12.sp, color = PinkColors.TextSecondary)
            Spacer(Modifier.weight(1f))
            Text(formatMs(if (dur > 0) dur else song.durationSec * 1000L), fontSize = 12.sp, color = PinkColors.TextSecondary)
        }

        // ---- transport controls
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { vm.toggleShuffle() }) {
                Icon(Icons.Rounded.Shuffle, "Shuffle", tint = if (vm.shuffleOn) PinkColors.Accent else PinkColors.TextSecondary)
            }
            IconButton(onClick = { vm.previous() }, modifier = Modifier.size(52.dp)) {
                Icon(Icons.Rounded.SkipPrevious, "Previous", tint = PinkColors.Text, modifier = Modifier.size(36.dp))
            }
            FilledIconButton(onClick = { vm.togglePlay() }, modifier = Modifier.size(72.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = PinkColors.Accent, contentColor = Color.White)) {
                if (vm.isBuffering) CircularProgressIndicator(Modifier.size(30.dp), color = Color.White, strokeWidth = 3.dp)
                else Icon(if (vm.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    if (vm.isPlaying) "Pause" else "Play", modifier = Modifier.size(40.dp))
            }
            IconButton(onClick = { vm.next() }, modifier = Modifier.size(52.dp)) {
                Icon(Icons.Rounded.SkipNext, "Next", tint = PinkColors.Text, modifier = Modifier.size(36.dp))
            }
            IconButton(onClick = { vm.cycleRepeat() }) {
                Icon(if (vm.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    "Repeat", tint = if (vm.repeatMode == Player.REPEAT_MODE_OFF) PinkColors.TextSecondary else PinkColors.Accent)
            }
        }

        // ---- volume
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.VolumeDown, null, tint = PinkColors.TextSecondary)
            Slider(value = vm.volume, onValueChange = { vm.setVolumeLevel(it) }, modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(thumbColor = PinkColors.Primary, activeTrackColor = PinkColors.Primary, inactiveTrackColor = PinkColors.Secondary))
            Icon(Icons.Rounded.VolumeUp, null, tint = PinkColors.TextSecondary)
        }
        Spacer(Modifier.height(24.dp))
    }
    AddToPlaylistHost(menuSong, vm, data) { menuSong = null }
}
