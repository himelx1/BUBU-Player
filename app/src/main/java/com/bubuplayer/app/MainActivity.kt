package com.bubuplayer.app

import android.Manifest
import android.app.PictureInPictureParams
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lan
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.bubuplayer.app.data.model.DecoderMode
import com.bubuplayer.app.data.model.PipControlMode
import com.bubuplayer.app.data.model.StorageStats
import com.bubuplayer.app.data.model.ThemeMode
import com.bubuplayer.app.data.model.VideoFolder
import com.bubuplayer.app.data.model.VideoItem
import com.bubuplayer.app.data.model.AudioItem
import com.bubuplayer.app.data.prefs.AppPreferences
import com.bubuplayer.app.data.repository.MediaRepository
import com.bubuplayer.app.player.PlayerController
import com.bubuplayer.app.ui.components.MiniMusicBar
import com.bubuplayer.app.ui.screens.local.FolderDetailScreen
import com.bubuplayer.app.ui.screens.local.LocalScreen
import com.bubuplayer.app.ui.screens.me.MeScreen
import com.bubuplayer.app.ui.screens.music.MusicFullPlayerScreen
import com.bubuplayer.app.ui.screens.music.MusicScreen
import com.bubuplayer.app.ui.screens.player.VideoPlayerScreen
import com.bubuplayer.app.ui.screens.splash.SplashScreen
import com.bubuplayer.app.ui.screens.tools.AppThemeScreen
import com.bubuplayer.app.ui.screens.tools.CustomPopupPlayScreen
import com.bubuplayer.app.ui.screens.tools.MediaManagerScreen
import com.bubuplayer.app.ui.screens.tools.NetworkStreamScreen
import com.bubuplayer.app.ui.screens.tools.PrivateFolderScreen
import com.bubuplayer.app.ui.screens.tools.SettingsScreen
import com.bubuplayer.app.ui.screens.tools.StubToolScreen
import com.bubuplayer.app.ui.screens.tools.VideoPlaylistsScreen
import com.bubuplayer.app.ui.screens.transfer.TransferScreen
import com.bubuplayer.app.ui.theme.LocalBubuColors
import com.bubuplayer.app.ui.theme.BUBUPlayerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var playerController: PlayerController
    private lateinit var prefs: AppPreferences
    private lateinit var repo: MediaRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        playerController = PlayerController(this)
        prefs = AppPreferences(this)
        repo = MediaRepository(this)

        handleExternalIntent(intent)

        setContent {
            val themeMode by prefs.themeMode.collectAsState(initial = ThemeMode.DARK)
            val accentHex by prefs.accentColorHex.collectAsState(initial = 0xFF2D8CFFL)

            BUBUPlayerTheme(themeMode = themeMode, accentHex = accentHex) {
                BubuPlayerRoot(
                    controller = playerController,
                    prefs = prefs,
                    repo = repo,
                    onEnterPip = { enterMiniPip() }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleExternalIntent(intent)
    }

    private fun handleExternalIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (intent.action == Intent.ACTION_VIEW) {
            playerController.playStreamUrl(data.toString(), data.lastPathSegment ?: "Media")
        }
    }

    private fun enterMiniPip() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            runCatching { enterPictureInPictureMode(params) }
        }
    }

    override fun onDestroy() {
        playerController.release()
        super.onDestroy()
    }
}

private enum class RootTab(val label: String) {
    LOCAL("Local"),
    MUSIC("Music"),
    TRANSFER("Transfer"),
    ME("Me")
}

@Composable
private fun BubuPlayerRoot(
    controller: PlayerController,
    prefs: AppPreferences,
    repo: MediaRepository,
    onEnterPip: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = LocalBubuColors.current

    var showSplash by remember { mutableStateOf(true) }
    var activeTab by remember { mutableStateOf(RootTab.LOCAL) }
    var overlayRoute by remember { mutableStateOf<String?>(null) }
    var openedFolder by remember { mutableStateOf<VideoFolder?>(null) }

    val themeMode by prefs.themeMode.collectAsState(initial = ThemeMode.DARK)
    val accentHex by prefs.accentColorHex.collectAsState(initial = 0xFF2D8CFFL)
    val pipMode by prefs.pipControlMode.collectAsState(initial = PipControlMode.PREV_NEXT)
    val privatePin by prefs.privatePin.collectAsState(initial = null)
    val privateUris by prefs.privateVideoUris.collectAsState(initial = emptySet())
    val favVideoUris by prefs.favouriteVideoUris.collectAsState(initial = emptySet())
    val favAudioUris by prefs.favouriteAudioUris.collectAsState(initial = emptySet())
    val recentAudioUris by prefs.recentAudioUris.collectAsState(initial = emptyList())
    val videoPlaylists by prefs.videoPlaylists.collectAsState(initial = emptyList())
    val audioPlaylists by prefs.audioPlaylists.collectAsState(initial = emptyList())
    val streamHistory by prefs.streamHistory.collectAsState(initial = emptyList())
    val decoderStr by prefs.decoderMode.collectAsState(initial = "HW")

    val decoderMode = remember(decoderStr) {
        DecoderMode.entries.firstOrNull { it.label == decoderStr } ?: DecoderMode.HW
    }

    val isPlaying by controller.isPlaying.collectAsState()
    val isVideoActive by controller.isVideoActive.collectAsState()
    val currentTitle by controller.currentTitle.collectAsState()
    val currentArtist by controller.currentArtist.collectAsState()
    val currentArtUri by controller.currentArtUri.collectAsState()
    val currentUri by controller.currentUri.collectAsState()

    val requiredPermissions = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.READ_MEDIA_IMAGES
            )
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    fun checkGranted(): Boolean = requiredPermissions.any {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

    var hasPermission by remember { mutableStateOf(checkGranted()) }
    var allVideos by remember { mutableStateOf<List<VideoItem>>(emptyList()) }
    var allAudio by remember { mutableStateOf<List<AudioItem>>(emptyList()) }
    var storageStats by remember { mutableStateOf<StorageStats?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasPermission = results.values.any { it }
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            allVideos = repo.loadVideos()
            allAudio = repo.loadAudio()
            storageStats = repo.getStorageStats(allVideos, allAudio)
        }
    }

    val visibleVideos = remember(allVideos, privateUris) {
        allVideos.filterNot { privateUris.contains(it.uriString) }
    }
    val visibleFolders = remember(visibleVideos) { repo.groupVideoFolders(visibleVideos) }
    val audioFolders = remember(allAudio) { repo.groupAudioFolders(allAudio) }

    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
        return
    }

    // Fullscreen routes without bottom nav
    when (overlayRoute) {
        "video_player" -> {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                VideoPlayerScreen(
                    controller = controller,
                    decoderMode = decoderMode,
                    onDecoderChange = { scope.launch { prefs.setDecoderMode(it.label) } },
                    onEnterPip = onEnterPip,
                    onBack = { overlayRoute = null }
                )
            }
            return
        }
        "music_player" -> {
            Box(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                MusicFullPlayerScreen(
                    controller = controller,
                    favouriteUris = favAudioUris,
                    onToggleFavourite = { u -> scope.launch { prefs.toggleFavouriteAudio(u) } },
                    onDismiss = { overlayRoute = null }
                )
            }
            return
        }
        "folder_detail" -> {
            openedFolder?.let { folder ->
                val folderVideos = visibleVideos.filter { it.bucketId == folder.bucketId }
                Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                    FolderDetailScreen(
                        folderName = folder.name,
                        videos = folderVideos,
                        onBack = { overlayRoute = null },
                        onPlayVideos = { list, idx ->
                            controller.playVideoQueue(list, idx)
                            scope.launch { prefs.addRecentVideo(list[idx].uriString) }
                            overlayRoute = "video_player"
                        },
                        onToggleFavourite = { u -> scope.launch { prefs.toggleFavouriteVideo(u) } }
                    )
                }
                return
            }
        }
        "theme" -> {
            Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                AppThemeScreen(
                    currentMode = themeMode,
                    currentAccentHex = accentHex,
                    onSelectMode = { scope.launch { prefs.setThemeMode(it) } },
                    onSelectAccent = { scope.launch { prefs.setAccentColor(it) } },
                    onBack = { overlayRoute = null }
                )
            }
            return
        }
        "private" -> {
            Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                PrivateFolderScreen(
                    savedPin = privatePin,
                    allVideos = allVideos,
                    privateUris = privateUris,
                    onSetPin = { scope.launch { prefs.setPrivatePin(it) } },
                    onTogglePrivate = { scope.launch { prefs.togglePrivateVideo(it) } },
                    onPlayVideos = { list, idx ->
                        controller.playVideoQueue(list, idx)
                        overlayRoute = "video_player"
                    },
                    onBack = { overlayRoute = null }
                )
            }
            return
        }
        "playlists" -> {
            Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                VideoPlaylistsScreen(
                    playlists = videoPlaylists,
                    allVideos = visibleVideos,
                    favouriteUris = favVideoUris,
                    onCreatePlaylist = { scope.launch { prefs.createPlaylist(it, isVideo = true) } },
                    onPlayVideos = { list, idx ->
                        controller.playVideoQueue(list, idx)
                        overlayRoute = "video_player"
                    },
                    onBack = { overlayRoute = null }
                )
            }
            return
        }
        "manager" -> {
            Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                MediaManagerScreen(
                    stats = storageStats,
                    videos = visibleVideos,
                    onPlayVideos = { list, idx ->
                        controller.playVideoQueue(list, idx)
                        overlayRoute = "video_player"
                    },
                    onBack = { overlayRoute = null }
                )
            }
            return
        }
        "stream" -> {
            Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                NetworkStreamScreen(
                    history = streamHistory,
                    onPlayUrl = { url ->
                        controller.playStreamUrl(url)
                        scope.launch { prefs.addStreamHistory(url) }
                        overlayRoute = "video_player"
                    },
                    onClearHistory = { scope.launch { prefs.clearStreamHistory() } },
                    onBack = { overlayRoute = null }
                )
            }
            return
        }
        "settings" -> {
            Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                SettingsScreen(onBack = { overlayRoute = null })
            }
            return
        }
        "popup_settings" -> {
            Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                CustomPopupPlayScreen(
                    mode = pipMode,
                    onChangeMode = { scope.launch { prefs.setPipControlMode(it) } },
                    onBack = { overlayRoute = null }
                )
            }
            return
        }
        "status" -> {
            Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                StubToolScreen(
                    title = "Status Saver",
                    description = "Save viewed status images and videos directly to BUBU Player.",
                    icon = Icons.Outlined.Download,
                    onBack = { overlayRoute = null }
                )
            }
            return
        }
        "cloud" -> {
            Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                StubToolScreen(
                    title = "Cloud Drive",
                    description = "Connect Google Drive or OneDrive to stream videos directly.",
                    icon = Icons.Outlined.CloudQueue,
                    onBack = { overlayRoute = null }
                )
            }
            return
        }
        "local_net" -> {
            Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                StubToolScreen(
                    title = "Local Network",
                    description = "SMB / FTP / DLNA network browsing UI ready for backend integration.",
                    icon = Icons.Outlined.Lan,
                    onBack = { overlayRoute = null }
                )
            }
            return
        }
        "cleaner" -> {
            Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                StubToolScreen(
                    title = "Cleaner",
                    description = "Scan duplicate clips and temporary thumbnails to free space.",
                    icon = Icons.Outlined.CleaningServices,
                    onBack = { overlayRoute = null }
                )
            }
            return
        }
        "recycle" -> {
            Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                StubToolScreen(
                    title = "Recycle Bin",
                    description = "Deleted videos will appear here for 30 days before removal.",
                    icon = Icons.Outlined.DeleteOutline,
                    onBack = { overlayRoute = null }
                )
            }
            return
        }
        "legal", "help" -> {
            Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                StubToolScreen(
                    title = if (overlayRoute == "legal") "Legal" else "Help",
                    description = "BUBU Player v1.0.0 — Built with Kotlin, Jetpack Compose & Media3.",
                    icon = Icons.Outlined.HelpOutline,
                    onBack = { overlayRoute = null }
                )
            }
            return
        }
    }

    fun routeShortcut(toolId: String) {
        when (toolId) {
            "music" -> activeTab = RootTab.MUSIC
            "transfer" -> activeTab = RootTab.TRANSFER
            "privacy" -> overlayRoute = "private"
            else -> overlayRoute = toolId
        }
    }

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            Column(modifier = Modifier.background(colors.bottomBar).navigationBarsPadding()) {
                if (!isVideoActive && currentUri != null) {
                    MiniMusicBar(
                        title = currentTitle,
                        artist = currentArtist,
                        artUri = currentArtUri,
                        isPlaying = isPlaying,
                        onBarClick = { overlayRoute = "music_player" },
                        onPlayPause = { controller.togglePlayPause() },
                        onQueueClick = { overlayRoute = "music_player" }
                    )
                }
                HorizontalDivider(color = colors.divider, thickness = 0.5.dp)
                NavigationBar(
                    containerColor = colors.bottomBar,
                    tonalElevation = 0.dp
                ) {
                    RootTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        val icon = when (tab) {
                            RootTab.LOCAL -> Icons.Outlined.Folder
                            RootTab.MUSIC -> Icons.Outlined.LibraryMusic
                            RootTab.TRANSFER -> Icons.Outlined.SwapHoriz
                            RootTab.ME -> Icons.Outlined.PersonOutline
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { activeTab = tab },
                            icon = { Icon(icon, contentDescription = tab.label) },
                            label = { Text(tab.label, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colors.accent,
                                selectedTextColor = colors.accent,
                                unselectedIconColor = colors.textSecondary,
                                unselectedTextColor = colors.textSecondary,
                                indicatorColor = Color.Transparent
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                RootTab.LOCAL -> LocalScreen(
                    folders = visibleFolders,
                    videos = visibleVideos,
                    favouriteUris = favVideoUris,
                    playlists = videoPlaylists,
                    hasPermission = hasPermission,
                    onRequestPermission = { permissionLauncher.launch(requiredPermissions) },
                    onOpenFolder = { folder ->
                        openedFolder = folder
                        overlayRoute = "folder_detail"
                    },
                    onPlayVideos = { list, idx ->
                        controller.playVideoQueue(list, idx)
                        scope.launch { prefs.addRecentVideo(list[idx].uriString) }
                        overlayRoute = "video_player"
                    },
                    onToggleFavourite = { u -> scope.launch { prefs.toggleFavouriteVideo(u) } },
                    onLockPrivate = { u -> scope.launch { prefs.togglePrivateVideo(u) } },
                    onAddToPlaylist = { pid, u -> scope.launch { prefs.addToPlaylist(pid, u, isVideo = true) } },
                    onCreatePlaylist = { name -> scope.launch { prefs.createPlaylist(name, isVideo = true) } },
                    onToolClick = { routeShortcut(it) }
                )
                RootTab.MUSIC -> MusicScreen(
                    tracks = allAudio,
                    folders = audioFolders,
                    playlists = audioPlaylists,
                    favouriteUris = favAudioUris,
                    recentUris = recentAudioUris,
                    onPlayTracks = { list, idx ->
                        controller.playAudioQueue(list, idx)
                        scope.launch { prefs.addRecentAudio(list[idx].uriString) }
                        overlayRoute = "music_player"
                    },
                    onCreatePlaylist = { name -> scope.launch { prefs.createPlaylist(name, isVideo = false) } }
                )
                RootTab.TRANSFER -> TransferScreen()
                RootTab.ME -> MeScreen(onNavigate = { routeShortcut(it) })
            }
        }
    }
}
