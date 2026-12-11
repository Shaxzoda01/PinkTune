@file:OptIn(ExperimentalMaterial3Api::class)

package com.pinktune.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pinktune.app.PinkViewModel
import com.pinktune.app.data.DemoData
import com.pinktune.app.data.Playlist
import com.pinktune.app.data.Song
import com.pinktune.app.data.UserData
import com.pinktune.app.data.VideoItem
import com.pinktune.app.ui.theme.PinkColors

/** Vertical playlist card (used in rows and grids). Give it a width or let the grid size it. */
@Composable
fun PlaylistCard(playlist: Playlist, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick)) {
        PlaylistCover(playlist, Modifier.fillMaxWidth().aspectRatio(1f))
        Spacer(Modifier.height(8.dp))
        Text(playlist.name, fontWeight = FontWeight.SemiBold, color = PinkColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(countText(playlist.songIds.size, "song"), fontSize = 12.sp, color = PinkColors.TextSecondary)
    }
}

/** Square song card for horizontal rows. */
@Composable
fun SongSquare(song: Song, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick)) {
        SongCover(song, Modifier.fillMaxWidth().aspectRatio(1f), RoundedCornerShape(20.dp))
        Spacer(Modifier.height(8.dp))
        Text(song.title, fontWeight = FontWeight.SemiBold, color = PinkColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(song.artist, fontSize = 12.sp, color = PinkColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Video card: thumbnail + title (+ optional description). */
@Composable
fun VideoCard(video: VideoItem, onClick: () -> Unit, modifier: Modifier = Modifier, showDescription: Boolean = false) {
    Column(modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick)) {
        VideoThumb(video, Modifier.fillMaxWidth().aspectRatio(16f / 9f))
        Spacer(Modifier.height(8.dp))
        Text(video.title, fontWeight = FontWeight.SemiBold, color = PinkColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (showDescription) {
            Text(video.description, fontSize = 13.sp, color = PinkColors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        } else {
            Text(video.category, fontSize = 12.sp, color = PinkColors.TextSecondary)
        }
    }
}

/** Compact horizontal row used in search results and "up next" lists. */
@Composable
fun SimpleRow(
    title: String, subtitle: String, onClick: () -> Unit,
    leading: @Composable () -> Unit, modifier: Modifier = Modifier,
    trailingIcon: ImageVector = Icons.Rounded.ChevronRight
) {
    Surface(onClick = onClick, shape = RoundedCornerShape(18.dp), color = Color.White, shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            leading()
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, color = PinkColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, fontSize = 12.sp, color = PinkColors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Icon(trailingIcon, null, tint = PinkColors.Accent)
        }
    }
}

/** Song row wired to the ViewModel: play/pause, favorite, optional extra button. */
@Composable
fun VmSongRow(
    songs: List<Song>, index: Int, vm: PinkViewModel, favs: Set<String>,
    onMore: ((Song) -> Unit)? = null,
    moreIcon: ImageVector = Icons.Rounded.PlaylistAdd, moreLabel: String = "Add to playlist"
) {
    val s = songs[index]
    val isCurrent = vm.current?.id == s.id
    SongRow(
        song = s, isCurrent = isCurrent, isPlaying = vm.isPlaying, isFavorite = s.id in favs,
        onPlay = { if (isCurrent) vm.togglePlay() else vm.playSongs(songs, index) },
        onFavorite = { vm.toggleFavorite(s.id) },
        onMore = onMore?.let { f -> { f(s) } },
        moreIcon = moreIcon, moreLabel = moreLabel
    )
}

fun LazyListScope.songItems(
    songs: List<Song>, vm: PinkViewModel, favs: Set<String>,
    moreIcon: ImageVector = Icons.Rounded.PlaylistAdd, moreLabel: String = "Add to playlist",
    onMore: ((Song) -> Unit)? = null
) {
    itemsIndexed(songs) { i, _ ->
        Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            VmSongRow(songs, i, vm, favs, onMore, moreIcon, moreLabel)
        }
    }
}

/** "Play all" + "Shuffle" buttons shown above song lists. */
@Composable
fun PlayAllBar(onPlayAll: () -> Unit, onShuffle: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = onPlayAll, shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = PinkColors.Accent, contentColor = Color.White)) {
            Icon(Icons.Rounded.PlayArrow, null); Spacer(Modifier.width(4.dp)); Text("Play all")
        }
        OutlinedButton(onClick = onShuffle, shape = RoundedCornerShape(50),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PinkColors.Accent)) {
            Icon(Icons.Rounded.Shuffle, null); Spacer(Modifier.width(4.dp)); Text("Shuffle")
        }
    }
}

/** Shows the "add to playlist" dialog when [song] is not null. */
@Composable
fun AddToPlaylistHost(song: Song?, vm: PinkViewModel, data: UserData, onDismiss: () -> Unit) {
    if (song == null) return
    AddToPlaylistDialog(
        song = song, playlists = data.playlists,
        onToggle = { p, add -> if (add) vm.addSongToPlaylist(p.id, song.id) else vm.removeSongFromPlaylist(p.id, song.id) },
        onCreateNew = { name -> vm.createPlaylist(name, song.id) },
        onDismiss = onDismiss
    )
}
