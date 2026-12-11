package com.pinktune.app.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/** A playable song. The audio file is bundled in res/raw (rawRes). The cover is drawn in code (two colors + an icon). */
data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val category: String,
    val durationSec: Int,
    val rawRes: Int,
    val color1: Color,
    val color2: Color,
    val icon: ImageVector,
    val plays: Int // used for the "Popular" list
)

/** A playable video. Video file in res/raw, thumbnail image in res/drawable-nodpi. */
data class VideoItem(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val durationSec: Int,
    val videoRes: Int,
    val thumbRes: Int
)

/** A playlist only stores song ids; styleIndex picks its colors/icon (see DemoData.playlistStyles). */
data class Playlist(
    val id: String,
    val name: String,
    val songIds: List<String>,
    val styleIndex: Int
)

class PlaylistStyle(val color1: Color, val color2: Color, val icon: ImageVector)

/** Everything the user changes and we keep on disk. */
data class UserData(
    val loaded: Boolean = false,
    val favorites: List<String> = emptyList(),
    val recents: List<String> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val searchHistory: List<String> = emptyList(),
    val username: String = "Pinky",
    val avatar: Int = 0,
    val saveHistory: Boolean = true,
    val sparkles: Boolean = true
)
