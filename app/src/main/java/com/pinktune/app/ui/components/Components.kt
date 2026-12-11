@file:OptIn(ExperimentalMaterial3Api::class)

package com.pinktune.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pinktune.app.data.DemoData
import com.pinktune.app.data.Playlist
import com.pinktune.app.data.Song
import com.pinktune.app.data.VideoItem
import com.pinktune.app.ui.theme.PinkColors

// ---------------------------------------------------------------- helpers

fun formatMs(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    return "%d:%02d".format(s / 60, s % 60)
}

fun formatSec(sec: Int): String = formatMs(sec * 1000L)

fun countText(n: Int, word: String) = "$n $word" + if (n == 1) "" else "s"

// ---------------------------------------------------------------- covers (drawn in code, no image files)

/** A cute cover: pastel gradient + big icon + tiny sparkle and heart. */
@Composable
fun CoverArt(c1: Color, c2: Color, icon: ImageVector, modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(16.dp)) {
    Box(
        modifier.clip(shape).background(Brush.linearGradient(listOf(c1, c2))),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = Color.White.copy(alpha = 0.92f), modifier = Modifier.fillMaxSize(0.46f))
        Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).fillMaxSize(0.16f))
        Icon(Icons.Rounded.Favorite, null, tint = Color.White.copy(alpha = 0.5f),
            modifier = Modifier.align(Alignment.BottomStart).padding(6.dp).fillMaxSize(0.12f))
    }
}

@Composable
fun SongCover(song: Song, modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(16.dp)) =
    CoverArt(song.color1, song.color2, song.icon, modifier, shape)

@Composable
fun PlaylistCover(playlist: Playlist, modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(20.dp)) {
    val s = DemoData.styleOf(playlist)
    CoverArt(s.color1, s.color2, s.icon, modifier, shape)
}

private val avatarIcons = listOf(Icons.Rounded.Pets, Icons.Rounded.Favorite, Icons.Rounded.LocalFlorist,
    Icons.Rounded.Cake, Icons.Rounded.Star, Icons.Rounded.MusicNote)
private val avatarColors = listOf(
    Color(0xFFF2A7C0) to Color(0xFFFAD4C0), Color(0xFFE989AD) to Color(0xFFD9C8F0),
    Color(0xFFD9C8F0) to Color(0xFFF2A7C0), Color(0xFFFAD4C0) to Color(0xFFE989AD),
    Color(0xFFCFE6F5) to Color(0xFFF9DCE6), Color(0xFFCDEBDD) to Color(0xFFF2A7C0)
)
val avatarCount = avatarIcons.size

@Composable
fun Avatar(index: Int, size: Dp, modifier: Modifier = Modifier) {
    val i = index.mod(avatarCount)
    CoverArt(avatarColors[i].first, avatarColors[i].second, avatarIcons[i], modifier.size(size), CircleShape)
}

// ---------------------------------------------------------------- small building blocks

@Composable
fun PinkLogo(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(PinkColors.Accent), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Favorite, null, tint = Color.White, modifier = Modifier.size(22.dp))
            Icon(Icons.Rounded.MusicNote, null, tint = PinkColors.Accent, modifier = Modifier.size(11.dp))
        }
        Spacer(Modifier.width(8.dp))
        Text("PinkTune", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = PinkColors.Text)
    }
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, actionText: String? = null, onAction: (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = PinkColors.Text, modifier = Modifier.weight(1f))
        if (actionText != null && onAction != null) {
            Text(actionText, color = PinkColors.Accent, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onAction).padding(6.dp))
        }
    }
}

@Composable
fun PinkChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) PinkColors.Accent else Color.White,
        shadowElevation = if (selected) 0.dp else 1.dp,
        modifier = modifier
    ) {
        Text(text, color = if (selected) Color.White else PinkColors.Text, fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
    }
}

/** Friendly "nothing here" message with a little pastel badge and sparkles. */
@Composable
fun EmptyState(icon: ImageVector, title: String, message: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            Box(Modifier.size(96.dp).clip(CircleShape).background(PinkColors.Secondary), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = PinkColors.Accent, modifier = Modifier.size(44.dp))
            }
            Icon(Icons.Rounded.AutoAwesome, null, tint = PinkColors.Primary,
                modifier = Modifier.align(Alignment.TopEnd).size(22.dp))
            Icon(Icons.Rounded.Favorite, null, tint = PinkColors.Primary.copy(alpha = 0.7f),
                modifier = Modifier.align(Alignment.BottomStart).size(16.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = PinkColors.Text, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(message, color = PinkColors.TextSecondary, fontSize = 14.sp, textAlign = TextAlign.Center)
    }
}

/** Home-screen search bar: looks like a field but just opens the Explore tab. */
@Composable
fun FakeSearchBar(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, shape = RoundedCornerShape(26.dp), color = Color.White, shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth().height(52.dp)) {
        Row(Modifier.padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Search, null, tint = PinkColors.Accent)
            Spacer(Modifier.width(10.dp))
            Text("Search songs, artists, videos…", color = PinkColors.TextSecondary)
        }
    }
}

/** Real search field (Explore tab). */
@Composable
fun SearchField(value: String, onValueChange: (String) -> Unit, onSearch: () -> Unit, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(26.dp), color = Color.White, shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth().height(52.dp)) {
        Row(Modifier.padding(start = 18.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Search, null, tint = PinkColors.Accent)
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = value, onValueChange = onValueChange, singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(color = PinkColors.Text, fontSize = 16.sp),
                cursorBrush = SolidColor(PinkColors.Accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) Text("Search songs, artists, videos…", color = PinkColors.TextSecondary)
                        inner()
                    }
                }
            )
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) { // clear search
                    Icon(Icons.Rounded.Close, "Clear search", tint = PinkColors.TextSecondary)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- song row

@Composable
fun SongRow(
    song: Song,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    onMore: (() -> Unit)? = null,
    moreIcon: ImageVector = Icons.Rounded.PlaylistAdd,
    moreLabel: String = "Add to playlist"
) {
    Surface(
        onClick = onPlay,
        shape = RoundedCornerShape(18.dp),
        color = if (isCurrent) PinkColors.Secondary else Color.White,
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            SongCover(song, Modifier.size(52.dp), RoundedCornerShape(14.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(song.title, fontWeight = FontWeight.SemiBold, color = PinkColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${song.artist} • ${formatSec(song.durationSec)}", fontSize = 12.sp, color = PinkColors.TextSecondary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onFavorite, modifier = Modifier.size(40.dp)) {
                Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    if (isFavorite) "Remove from favorites" else "Add to favorites",
                    tint = if (isFavorite) PinkColors.Accent else PinkColors.TextSecondary)
            }
            if (onMore != null) {
                IconButton(onClick = onMore, modifier = Modifier.size(40.dp)) {
                    Icon(moreIcon, moreLabel, tint = PinkColors.TextSecondary)
                }
            }
            FilledIconButton(onClick = onPlay, modifier = Modifier.size(40.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = PinkColors.Primary, contentColor = Color.White)) {
                Icon(if (isCurrent && isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    if (isCurrent && isPlaying) "Pause" else "Play")
            }
        }
    }
}

// ---------------------------------------------------------------- video card

@Composable
fun VideoThumb(video: VideoItem, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(18.dp))) {
        Image(painterResource(video.thumbRes), video.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(Modifier.align(Alignment.Center).size(46.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.85f)),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.PlayArrow, null, tint = PinkColors.Accent, modifier = Modifier.size(30.dp))
        }
        Text(formatSec(video.durationSec), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp).clip(RoundedCornerShape(8.dp))
                .background(PinkColors.Text.copy(alpha = 0.6f)).padding(horizontal = 6.dp, vertical = 2.dp))
    }
}

// ---------------------------------------------------------------- mini player

@Composable
fun MiniPlayer(
    song: Song, isPlaying: Boolean, buffering: Boolean, progress: Float,
    onToggle: () -> Unit, onNext: () -> Unit, onOpen: () -> Unit
) {
    Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
        Column {
            Row(Modifier.clickable(onClick = onOpen).padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                SongCover(song, Modifier.size(46.dp), RoundedCornerShape(14.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(song.title, fontWeight = FontWeight.SemiBold, color = PinkColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(song.artist, fontSize = 12.sp, color = PinkColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (buffering) {
                    CircularProgressIndicator(Modifier.size(24.dp).padding(2.dp), color = PinkColors.Accent, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                IconButton(onClick = onToggle) {
                    Icon(if (isPlaying) Icons.Rounded.PauseCircleFilled else Icons.Rounded.PlayCircleFilled,
                        if (isPlaying) "Pause" else "Play", tint = PinkColors.Accent, modifier = Modifier.size(38.dp))
                }
                IconButton(onClick = onNext) { Icon(Icons.Rounded.SkipNext, "Next", tint = PinkColors.Text) }
            }
            LinearProgressIndicator(progress = progress.coerceIn(0f, 1f), color = PinkColors.Accent,
                trackColor = PinkColors.Secondary, modifier = Modifier.fillMaxWidth().height(3.dp))
        }
    }
}

// ---------------------------------------------------------------- dialogs

@Composable
fun TextInputDialog(
    title: String, initial: String, confirmText: String, label: String,
    onConfirm: (String) -> Unit, onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text(title, color = PinkColors.Text, fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = text, onValueChange = { if (it.length <= 30) text = it }, singleLine = true,
                label = { Text(label) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PinkColors.Accent, focusedLabelColor = PinkColors.Accent, cursorColor = PinkColors.Accent)
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text) }, enabled = text.isNotBlank()) {
                Text(confirmText, color = PinkColors.Accent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = PinkColors.TextSecondary) } }
    )
}

@Composable
fun ConfirmDialog(title: String, message: String, confirmText: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text(title, color = PinkColors.Text, fontWeight = FontWeight.Bold) },
        text = { Text(message, color = PinkColors.TextSecondary) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirmText, color = PinkColors.Accent, fontWeight = FontWeight.Bold) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = PinkColors.TextSecondary) } }
    )
}

/** Lets the user tick which playlists contain [song]; can also create a new playlist. */
@Composable
fun AddToPlaylistDialog(
    song: Song, playlists: List<Playlist>,
    onToggle: (Playlist, Boolean) -> Unit, onCreateNew: (String) -> Unit, onDismiss: () -> Unit
) {
    var creating by remember { mutableStateOf(false) }
    if (creating) {
        TextInputDialog("New playlist", "", "Create", "Playlist name",
            onConfirm = { onCreateNew(it); creating = false; onDismiss() }, onDismiss = { creating = false })
        return
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text("Add “${song.title}” to…", color = PinkColors.Text, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = {
            Column {
                TextButton(onClick = { creating = true }) {
                    Icon(Icons.Rounded.Add, null, tint = PinkColors.Accent)
                    Spacer(Modifier.width(6.dp))
                    Text("New playlist", color = PinkColors.Accent, fontWeight = FontWeight.Bold)
                }
                playlists.forEach { p ->
                    val has = song.id in p.songIds
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { onToggle(p, !has) }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        PlaylistCover(p, Modifier.size(40.dp), RoundedCornerShape(12.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(p.name, color = PinkColors.Text, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Icon(if (has) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, null,
                            tint = if (has) PinkColors.Accent else PinkColors.TextSecondary)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done", color = PinkColors.Accent, fontWeight = FontWeight.Bold) } }
    )
}
