package com.pinktune.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.navArgument
import com.pinktune.app.PinkViewModel
import com.pinktune.app.ui.components.MiniPlayer
import com.pinktune.app.ui.screens.*
import com.pinktune.app.ui.theme.PinkColors

object Routes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val MUSIC = "music"
    const val VIDEOS = "videos"
    const val PROFILE = "profile"
    const val NOW = "now"
    const val PLAYLIST = "playlist/{id}"
    const val VIDEO = "video/{id}"
}

/** Navigation shortcuts handed to every screen. */
class Actions(
    val goTab: (String) -> Unit,
    val openPlaylist: (String) -> Unit,
    val openVideo: (String) -> Unit,
    val openNow: () -> Unit,
    val back: () -> Unit
)

private class TabItem(val route: String, val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

private val tabs = listOf(
    TabItem(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Rounded.Home),
    TabItem(Routes.EXPLORE, "Explore", Icons.Rounded.Search, Icons.Rounded.Search),
    TabItem(Routes.MUSIC, "Music", Icons.Rounded.MusicNote, Icons.Rounded.MusicNote),
    TabItem(Routes.VIDEOS, "Videos", Icons.Rounded.PlayCircle, Icons.Rounded.PlayCircle),
    TabItem(Routes.PROFILE, "Profile", Icons.Rounded.Person, Icons.Rounded.Person)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinkApp(vm: PinkViewModel) {
    val data by vm.data.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route

    // Android 13+: ask once for permission to show the music notification.
    if (Build.VERSION.SDK_INT >= 33) {
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
        LaunchedEffect(Unit) { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }
    }

    // Loading indicator until DataStore has delivered the saved data.
    if (!data.loaded) {
        Box(Modifier.fillMaxSize().background(PinkColors.Bg), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PinkColors.Accent)
        }
        return
    }

    val tabRoutes = tabs.map { it.route }
    val showBar = route in tabRoutes
    val showMini = route in tabRoutes || route == Routes.PLAYLIST

    // Tabs keep their own state (scroll position, selected chips) thanks to saveState/restoreState.
    val actions = Actions(
        goTab = { r ->
            nav.navigate(r) {
                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        },
        openPlaylist = { id -> nav.navigate("playlist/$id") { launchSingleTop = true } },
        openVideo = { id -> nav.navigate("video/$id") { launchSingleTop = true } },
        openNow = { nav.navigate(Routes.NOW) { launchSingleTop = true } },
        back = { nav.popBackStack() }
    )

    Scaffold(
        containerColor = PinkColors.Bg,
        bottomBar = {
            Column {
                val song = vm.current
                if (song != null && showMini) {
                    MiniPlayer(
                        song = song, isPlaying = vm.isPlaying, buffering = vm.isBuffering,
                        progress = if (vm.durationMs > 0) vm.positionMs / vm.durationMs.toFloat() else 0f,
                        onToggle = { vm.togglePlay() }, onNext = { vm.next() }, onOpen = actions.openNow
                    )
                }
                if (showBar) {
                    NavigationBar(containerColor = Color.White) {
                        tabs.forEach { t ->
                            val selected = route == t.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { if (!selected) actions.goTab(t.route) },
                                icon = { Icon(if (selected) t.selectedIcon else t.icon, t.label) },
                                label = { Text(t.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PinkColors.Accent, selectedTextColor = PinkColors.Accent,
                                    indicatorColor = PinkColors.Secondary,
                                    unselectedIconColor = PinkColors.TextSecondary, unselectedTextColor = PinkColors.TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = Routes.HOME, modifier = Modifier.padding(padding)) {
            composable(Routes.HOME) { HomeScreen(vm, data, actions) }
            composable(Routes.EXPLORE) { ExploreScreen(vm, data, actions) }
            composable(Routes.MUSIC) { MusicScreen(vm, data, actions) }
            composable(Routes.VIDEOS) { VideosScreen(actions) }
            composable(Routes.PROFILE) { ProfileScreen(vm, data, actions) }
            composable(
                Routes.NOW,
                enterTransition = { slideInVertically(initialOffsetY = { it }) },
                exitTransition = { slideOutVertically(targetOffsetY = { it }) },
                popEnterTransition = { slideInVertically(initialOffsetY = { it }) },
                popExitTransition = { slideOutVertically(targetOffsetY = { it }) }
            ) { NowPlayingScreen(vm, data, actions) }
            composable(Routes.PLAYLIST, arguments = listOf(navArgument("id") { type = NavType.StringType })) { be ->
                PlaylistScreen(be.arguments?.getString("id") ?: "", vm, data, actions)
            }
            composable(Routes.VIDEO, arguments = listOf(navArgument("id") { type = NavType.StringType })) { be ->
                VideoDetailScreen(be.arguments?.getString("id") ?: "", vm, actions)
            }
        }
    }
}
