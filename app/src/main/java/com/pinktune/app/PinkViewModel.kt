package com.pinktune.app

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.pinktune.app.data.DemoData
import com.pinktune.app.data.Playlist
import com.pinktune.app.data.Song
import com.pinktune.app.data.Store
import com.pinktune.app.data.UserData
import com.pinktune.app.player.PlaybackService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * The "brain" of the app.
 *  1) Saved data (favorites, playlists, ...) -> `data`, stored with DataStore.
 *  2) Music player state (what is playing, position, ...) -> Compose states below.
 * The music itself plays inside PlaybackService; we talk to it through a MediaController.
 */
class PinkViewModel(app: Application) : AndroidViewModel(app) {

    private val store = Store(app)

    /** All saved user data. The UI collects this flow and redraws automatically. */
    val data: StateFlow<UserData> = store.userData
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserData())

    // ------------------------------------------------------------------ saved data actions

    fun toggleFavorite(songId: String) {
        val cur = data.value.favorites
        val new = if (songId in cur) cur - songId else listOf(songId) + cur
        viewModelScope.launch { store.saveFavorites(new) }
    }

    private fun addRecent(songId: String) {
        val cur = data.value.recents
        if (cur.firstOrNull() == songId) return
        val new = (listOf(songId) + cur.filter { it != songId }).take(20)
        viewModelScope.launch { store.saveRecents(new) }
    }

    fun createPlaylist(name: String, firstSongId: String? = null): String {
        val list = data.value.playlists
        val id = "pl_" + System.currentTimeMillis()
        val p = Playlist(id, name.trim().ifEmpty { "My Playlist" },
            listOfNotNull(firstSongId), list.size % DemoData.playlistStyles.size)
        viewModelScope.launch { store.savePlaylists(list + p) }
        return id
    }

    private fun updatePlaylist(id: String, change: (Playlist) -> Playlist) {
        val new = data.value.playlists.map { if (it.id == id) change(it) else it }
        viewModelScope.launch { store.savePlaylists(new) }
    }

    fun addSongToPlaylist(playlistId: String, songId: String) =
        updatePlaylist(playlistId) { if (songId in it.songIds) it else it.copy(songIds = it.songIds + songId) }

    fun removeSongFromPlaylist(playlistId: String, songId: String) =
        updatePlaylist(playlistId) { it.copy(songIds = it.songIds - songId) }

    fun renamePlaylist(playlistId: String, name: String) =
        updatePlaylist(playlistId) { it.copy(name = name.trim().ifEmpty { it.name }) }

    fun deletePlaylist(playlistId: String) {
        val new = data.value.playlists.filter { it.id != playlistId }
        viewModelScope.launch { store.savePlaylists(new) }
    }

    fun addSearchHistory(q: String) {
        val text = q.trim()
        if (text.isEmpty() || !data.value.saveHistory) return
        val new = (listOf(text) + data.value.searchHistory.filter { !it.equals(text, true) }).take(10)
        viewModelScope.launch { store.saveHistory(new) }
    }

    fun removeSearchHistory(q: String) {
        val new = data.value.searchHistory - q
        viewModelScope.launch { store.saveHistory(new) }
    }

    fun clearSearchHistory() { viewModelScope.launch { store.saveHistory(emptyList()) } }
    fun setUsername(v: String) { viewModelScope.launch { store.saveName(v.trim().ifEmpty { "Pinky" }) } }
    fun setAvatar(v: Int) { viewModelScope.launch { store.saveAvatar(v) } }
    fun setSaveHistory(v: Boolean) { viewModelScope.launch { store.saveSaveHistory(v); if (!v) store.saveHistory(emptyList()) } }
    fun setSparkles(v: Boolean) { viewModelScope.launch { store.saveSparkles(v) } }
    fun resetAllData() { viewModelScope.launch { store.clearAll() } }

    // ------------------------------------------------------------------ music player state

    var current by mutableStateOf<Song?>(null); private set
    var isPlaying by mutableStateOf(false); private set
    var isBuffering by mutableStateOf(false); private set
    var positionMs by mutableLongStateOf(0L); private set
    var durationMs by mutableLongStateOf(0L); private set
    var shuffleOn by mutableStateOf(false); private set
    var repeatMode by mutableIntStateOf(Player.REPEAT_MODE_OFF); private set
    var volume by mutableFloatStateOf(1f); private set

    private var controller: MediaController? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var pending: (() -> Unit)? = null // an action requested before the player was connected

    private val listener = object : Player.Listener {
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            current = mediaItem?.mediaId?.let { DemoData.songById(it) }
            current?.let { addRecent(it.id) }
            syncTimes()
        }
        override fun onIsPlayingChanged(isPlaying: Boolean) { this@PinkViewModel.isPlaying = isPlaying }
        override fun onPlaybackStateChanged(playbackState: Int) {
            isBuffering = playbackState == Player.STATE_BUFFERING
            syncTimes()
        }
        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) { shuffleOn = shuffleModeEnabled }
        override fun onRepeatModeChanged(repeatMode: Int) { this@PinkViewModel.repeatMode = repeatMode }
        override fun onPlayerError(error: PlaybackException) {
            Toast.makeText(getApplication<Application>(), "Sorry, this song could not be played.", Toast.LENGTH_SHORT).show()
        }
    }

    init {
        connectToService()
        // Update the progress bar a few times per second while playing.
        viewModelScope.launch {
            while (isActive) {
                if (controller?.isPlaying == true) syncTimes()
                delay(250)
            }
        }
    }

    private fun connectToService() {
        val app = getApplication<Application>()
        val token = SessionToken(app, ComponentName(app, PlaybackService::class.java))
        val future = MediaController.Builder(app, token).buildAsync()
        controllerFuture = future
        future.addListener({
            try {
                val c = future.get()
                controller = c
                c.addListener(listener)
                // If the service was already playing (e.g. activity was recreated), pick up its state.
                current = c.currentMediaItem?.mediaId?.let { DemoData.songById(it) }
                isPlaying = c.isPlaying
                shuffleOn = c.shuffleModeEnabled
                repeatMode = c.repeatMode
                volume = c.volume
                syncTimes()
                pending?.invoke(); pending = null
            } catch (e: Exception) {
                Toast.makeText(app, "Could not start the music player.", Toast.LENGTH_LONG).show()
            }
        }, ContextCompat.getMainExecutor(app))
    }

    private fun syncTimes() {
        val c = controller ?: return
        positionMs = c.currentPosition.coerceAtLeast(0L)
        durationMs = if (c.duration == C.TIME_UNSET) 0L else c.duration.coerceAtLeast(0L)
    }

    private fun whenReady(block: (MediaController) -> Unit) {
        val c = controller
        if (c != null) block(c) else pending = { controller?.let(block) }
    }

    private fun Song.toMediaItem(): MediaItem {
        val pkg = getApplication<Application>().packageName
        return MediaItem.Builder()
            .setMediaId(id)
            .setUri(Uri.parse("android.resource://$pkg/$rawRes")) // file bundled in res/raw
            .setMediaMetadata(MediaMetadata.Builder().setTitle(title).setArtist(artist).setAlbumTitle(album).build())
            .build()
    }

    /** Start playing a list of songs from [startIndex]. The whole list becomes the queue (next/previous work). */
    fun playSongs(songs: List<Song>, startIndex: Int = 0, shuffle: Boolean? = null) {
        if (songs.isEmpty()) return
        whenReady { c ->
            c.setMediaItems(songs.map { it.toMediaItem() }, startIndex.coerceIn(0, songs.lastIndex), 0L)
            if (shuffle != null) c.shuffleModeEnabled = shuffle
            c.prepare()
            c.play()
        }
    }

    fun togglePlay() = whenReady { c ->
        if (c.mediaItemCount == 0) return@whenReady
        if (c.isPlaying) c.pause() else {
            if (c.playbackState == Player.STATE_ENDED) c.seekTo(0, 0L)
            c.play()
        }
    }

    fun pauseMusic() { controller?.pause() }

    fun next() = whenReady { c ->
        if (c.hasNextMediaItem()) c.seekToNextMediaItem() else if (c.mediaItemCount > 0) c.seekTo(0, 0L)
    }

    fun previous() = whenReady { c -> c.seekToPrevious() } // restarts the song if > 3 s in, else goes back

    fun seekTo(ms: Long) { controller?.seekTo(ms); syncTimes() }

    fun toggleShuffle() { controller?.let { it.shuffleModeEnabled = !it.shuffleModeEnabled } }

    fun cycleRepeat() {
        controller?.let {
            it.repeatMode = when (it.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    fun setVolumeLevel(v: Float) { volume = v; controller?.volume = v }

    override fun onCleared() {
        controller?.removeListener(listener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }
}
