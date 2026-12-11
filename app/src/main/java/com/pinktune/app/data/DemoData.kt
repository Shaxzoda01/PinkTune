package com.pinktune.app.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.Color
import com.pinktune.app.R

/**
 * All demo content. Audio/video files are ORIGINAL (synthesized for this project), so they are
 * royalty-free, and they are bundled inside the app, so no internet is needed.
 */
object DemoData {
    private val pink = Color(0xFFF2A7C0); private val rose = Color(0xFFE989AD)
    private val blush = Color(0xFFF9DCE6); private val lavender = Color(0xFFD9C8F0)
    private val peach = Color(0xFFFAD4C0); private val sky = Color(0xFFCFE6F5)
    private val plum = Color(0xFFB79AD6); private val mint = Color(0xFFCDEBDD)

    val songs: List<Song> = listOf(
        Song("s1", "Strawberry Milk", "Mochi Beats", "Sweet Mornings", "Lo-fi", 36, R.raw.track_01, pink, peach, Icons.Rounded.Coffee, 9200),
        Song("s2", "Cherry Blossom Walk", "Sakura Lane", "Petal Letters", "Dreamy", 40, R.raw.track_02, blush, rose, Icons.Rounded.LocalFlorist, 6900),
        Song("s3", "Pink Sunrise", "Mochi Beats", "Sweet Mornings", "Chill", 38, R.raw.track_03, peach, pink, Icons.Rounded.WbSunny, 9800),
        Song("s4", "Paper Hearts", "Luna Bloom", "Moon Garden", "Love", 34, R.raw.track_04, rose, lavender, Icons.Rounded.Favorite, 8100),
        Song("s5", "Moonlit Window", "Luna Bloom", "Moon Garden", "Night", 42, R.raw.track_05, plum, pink, Icons.Rounded.NightsStay, 5800),
        Song("s6", "Cotton Cloud Waltz", "Sakura Lane", "Petal Letters", "Dreamy", 36, R.raw.track_06, sky, lavender, Icons.Rounded.Cloud, 4300),
        Song("s7", "Study Buddy", "Pixel Petal", "Focus Flowers", "Study", 40, R.raw.track_07, mint, sky, Icons.Rounded.MenuBook, 6400),
        Song("s8", "Tiny Confetti", "Pixel Petal", "Focus Flowers", "Happy", 32, R.raw.track_08, peach, rose, Icons.Rounded.Celebration, 5200),
        Song("s9", "Love Letter No. 5", "Rosie Notes", "Dear Diary", "Love", 38, R.raw.track_09, pink, rose, Icons.Rounded.Mail, 8700),
        Song("s10", "Midnight Tea", "Rosie Notes", "Dear Diary", "Night", 44, R.raw.track_10, lavender, plum, Icons.Rounded.Star, 3900),
        Song("s11", "Sugar Sparkle", "Mochi Beats", "Sprinkles", "Happy", 34, R.raw.track_11, blush, peach, Icons.Rounded.AutoAwesome, 7600),
        Song("s12", "Soft Rain Diary", "Luna Bloom", "Rainy Pages", "Study", 40, R.raw.track_12, sky, blush, Icons.Rounded.WaterDrop, 4800)
    )

    val videos: List<VideoItem> = listOf(
        VideoItem("v1", "Pink Sunrise", "A soft gradient sunrise to relax your morning with gentle music.", "Relax", 14, R.raw.video_01, R.drawable.thumb_01),
        VideoItem("v2", "Cherry Blossom Drift", "Dreamy pastel petals floating by. Perfect for a quiet afternoon.", "Dreamy", 14, R.raw.video_02, R.drawable.thumb_02),
        VideoItem("v3", "Moonlit Window", "A late-night lo-fi scene in lavender and rose. Sweet dreams.", "Night", 14, R.raw.video_03, R.drawable.thumb_03),
        VideoItem("v4", "Study With Me", "A calm pomodoro-style focus loop to help you concentrate.", "Study", 14, R.raw.video_04, R.drawable.thumb_04),
        VideoItem("v5", "Sugar Sparkle", "A happy pastel party full of tiny sparkles. Dance a little!", "Happy", 14, R.raw.video_05, R.drawable.thumb_05)
    )

    val videoCategories: List<String> = videos.map { it.category }.distinct()
    val songCategories: List<String> = songs.map { it.category }.distinct()
    val artists: List<String> = songs.map { it.artist }.distinct()
    val albums: List<String> = songs.map { it.album }.distinct()

    // 8 different looks. The first 5 belong to the starter playlists, new playlists reuse them in turn.
    val playlistStyles: List<PlaylistStyle> = listOf(
        PlaylistStyle(peach, pink, Icons.Rounded.WbSunny),
        PlaylistStyle(lavender, rose, Icons.Rounded.Cloud),
        PlaylistStyle(plum, pink, Icons.Rounded.NightsStay),
        PlaylistStyle(sky, blush, Icons.Rounded.MenuBook),
        PlaylistStyle(rose, blush, Icons.Rounded.Mail),
        PlaylistStyle(mint, sky, Icons.Rounded.Spa),
        PlaylistStyle(peach, rose, Icons.Rounded.Cake),
        PlaylistStyle(blush, lavender, Icons.Rounded.LocalFlorist)
    )

    val defaultPlaylists: List<Playlist> = listOf(
        Playlist("p1", "Soft Morning ♡", listOf("s1", "s3", "s2", "s6"), 0),
        Playlist("p2", "Pink Dreams", listOf("s6", "s2", "s4", "s11"), 1),
        Playlist("p3", "Late Night Feelings", listOf("s5", "s10", "s4", "s9"), 2),
        Playlist("p4", "Study With Me", listOf("s7", "s12", "s1", "s6"), 3),
        Playlist("p5", "Love Letters", listOf("s9", "s4", "s2", "s10"), 4)
    )

    // Starter data so the app is not empty on first launch (replaced as soon as the user changes things)
    val defaultFavorites = listOf("s1", "s4", "s9")
    val defaultRecents = listOf("s3", "s2", "s11", "s7")

    val popular: List<Song> get() = songs.sortedByDescending { it.plays }

    fun songById(id: String): Song? = songs.firstOrNull { it.id == id }
    fun songsOf(ids: List<String>): List<Song> = ids.mapNotNull { songById(it) }
    fun videoById(id: String): VideoItem? = videos.firstOrNull { it.id == id }
    fun styleOf(p: Playlist): PlaylistStyle = playlistStyles[p.styleIndex.mod(playlistStyles.size)]
}
