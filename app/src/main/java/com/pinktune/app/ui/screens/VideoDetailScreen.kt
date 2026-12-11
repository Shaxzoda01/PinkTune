@file:OptIn(ExperimentalMaterial3Api::class)

package com.pinktune.app.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.pinktune.app.PinkViewModel
import com.pinktune.app.data.DemoData
import com.pinktune.app.ui.Actions
import com.pinktune.app.ui.components.*
import com.pinktune.app.ui.theme.PinkColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun Context.findActivity(): Activity? {
    var c: Context = this
    while (c is ContextWrapper) { if (c is Activity) return c; c = c.baseContext }
    return null
}

/**
 * Plays a bundled video with its own ExoPlayer + the Media3 PlayerView
 * (play/pause, seek bar, current time and total duration are built into PlayerView's controls).
 * Full-screen = landscape + hidden system bars. Rotating the phone also gives full-screen.
 */
@Composable
fun VideoDetailScreen(id: String, vm: PinkViewModel, a: Actions) {
    val video = DemoData.videoById(id)
    if (video == null) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            EmptyState(Icons.Rounded.VideocamOff, "Video not found", "Please go back and pick another one.")
            TextButton(onClick = a.back, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Go back", color = PinkColors.Accent) }
        }
        return
    }

    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    var fullscreen by rememberSaveable { mutableStateOf(false) }
    val full = fullscreen || landscape
    var error by remember { mutableStateOf(false) }

    val exo = remember(video.id) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse("android.resource://${context.packageName}/${video.videoRes}")))
            prepare()
            playWhenReady = true
        }
    }

    // Stop the music while a video plays; release the video player when leaving.
    DisposableEffect(exo) {
        vm.pauseMusic()
        val l = object : Player.Listener {
            override fun onPlayerError(error2: PlaybackException) { error = true }
        }
        exo.addListener(l)
        onDispose { exo.removeListener(l); exo.release() }
    }

    // Pause the video when the app goes to the background.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, exo) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_STOP) exo.pause() }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    // Hide the status/navigation bars in full-screen.
    LaunchedEffect(full) {
        val w = activity?.window ?: return@LaunchedEffect
        val c = WindowCompat.getInsetsController(w, w.decorView)
        if (full) {
            c.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            c.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            c.show(WindowInsetsCompat.Type.systemBars())
        }
    }
    // Always restore the normal UI when this screen is left.
    DisposableEffect(Unit) {
        onDispose {
            activity?.let {
                WindowCompat.getInsetsController(it.window, it.window.decorView).show(WindowInsetsCompat.Type.systemBars())
                it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    fun enterFullscreen() {
        fullscreen = true
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    }
    fun exitFullscreen() {
        fullscreen = false
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        scope.launch { // after rotating back, allow auto-rotation again
            delay(800)
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }
    BackHandler(enabled = full) { exitFullscreen() }

    Column(Modifier.fillMaxSize().background(if (full) Color.Black else PinkColors.Bg)) {
        Box(
            if (full) Modifier.fillMaxSize()
            else Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black)
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        this.player = exo
                        useController = true
                        setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING) // loading spinner
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            if (!full) {
                IconButton(onClick = a.back, modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                    .clip(CircleShape).background(Color.Black.copy(alpha = 0.35f))) {
                    Icon(Icons.Rounded.ArrowBack, "Back", tint = Color.White)
                }
            }
            IconButton(
                onClick = { if (full) exitFullscreen() else enterFullscreen() },
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).clip(CircleShape).background(PinkColors.Accent.copy(alpha = 0.85f))
            ) {
                Icon(if (full) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                    if (full) "Exit full screen" else "Full screen", tint = Color.White)
            }
            if (error) {
                Text("Sorry, this video could not be played.", color = Color.White, textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center).padding(24.dp))
            }
        }

        if (!full) {
            val others = DemoData.videos.filter { it.id != video.id }
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 16.dp)) {
                item {
                    Column(Modifier.padding(20.dp)) {
                        Text(video.title, style = MaterialTheme.typography.headlineMedium, color = PinkColors.Text)
                        Spacer(Modifier.height(6.dp))
                        Text(video.category + " • " + formatSec(video.durationSec), color = PinkColors.Accent, fontSize = 13.sp)
                        Spacer(Modifier.height(10.dp))
                        Text(video.description, color = PinkColors.TextSecondary, fontSize = 15.sp)
                    }
                }
                item { SectionHeader("More videos") }
                items(others) { v ->
                    SimpleRow(v.title, v.description, onClick = { a.openVideo(v.id) },
                        leading = { VideoThumb(v, Modifier.width(96.dp).aspectRatio(16f / 9f)) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                }
            }
        }
    }
}
