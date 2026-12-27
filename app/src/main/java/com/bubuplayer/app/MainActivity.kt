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
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.bubuplayer.app.data.files.FileManagerRepository
import com.bubuplayer.app.data.model.AudioItem
import com.bubuplayer.app.data.model.DecoderMode
import com.bubuplayer.app.data.model.PipControlMode
import com.bubuplayer.app.data.model.StorageStats
import com.bubuplayer.app.data.model.ThemeMode
import com.bubuplayer.app.data.model.VideoFolder
import com.bubuplayer.app.data.model.VideoItem
import com.bubuplayer.app.data.prefs.AppPreferences
import com.bubuplayer.app.data.repository.MediaRepository
import com.bubuplayer.app.player.PlayerController
import com.bubuplayer.app.ui.components.MiniMusicBar
import com.bubuplayer.app.ui.screens.files.FileManagerScreen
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
import com.bubuplayer.app.ui.theme.BUBUPlayerTheme
import com.bubuplayer.app.ui.theme.LocalBubuColors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private lateinit var playerController: PlayerController
    private lateinit var prefs: AppPreferences
    private lateinit var repo: MediaRepository
    private lateinit var fileRepo: FileManagerRepository

    // Triggers immediate jump to video_player when opened from browser/file manager
    private val openVideoPlayerSignal = MutableStateFlow(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        playerController = PlayerController(this)
        prefs = AppPreferences(this)
        repo = MediaRepository(this)
        fileRepo = FileManagerRepository(this)

        val launchedFromIntent = handleExternalIntent(intent)

        setContent {
            val themeMode by prefs.themeMode.collectAsState(initial = ThemeMode.DARK)
            val accentHex by prefs.accentColorHex.collectAsState(initial = 0xFF2D8CFFL)

            BUBUPlayerTheme(themeMode = themeMode, accentHex = accentHex) {
                BubuPlayerRoot(
                    controller = playerController,
                    prefs = prefs,
                    repo = repo,
                    fileRepo = fileRepo,
                    skipSplashInitially = launchedFromIntent,
                    openVideoSignal = openVideoPlayerSignal,
                    onEnterPip = { enterMiniPip() }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleExternalIntent(intent)
    }

    private fun handleExternalIntent(intent: Intent?): Boolean {
        val data = intent?.data ?: return false
        if (intent.action == Intent.ACTION_VIEW) {
            playerController.playStreamUrl(data.toString(), data.lastPathSegment ?: "Stream")
            openVideoPlayerSignal.value = true
            return true
        }
        return false
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // Auto-enter system PiP when pressing Home while a video is playing
        if (playerController.isVideoActive.value && playerController.isPlaying.value) {
            enterMiniPip()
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
    FILES("Files"),
    ME("Me")
}

@OptIn(UnstableApi::class)
@Composable
private fun BubuPlayerRoot(
    controller: PlayerController,
    prefs: AppPreferences,
    repo: MediaRepository,
    fileRepo: FileManagerRepository,
    skipSplashInitially: Boolean,
    openVideoSignal: MutableStateFlow<Boolean>,
    onEnterPip: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = LocalBubuColors.current

    var showSplash by remember { mutableStateOf(!skipSplashInitially) }
    var activeTab by remember { mutableStateOf(RootTab.LOCAL) }
    var overlayRoute by remember { mutableStateOf<String?>(if (skipSplashInitially) "video_player" else null) }
    var showFloatingVideoPopup by remember { mutableStateOf(false) }
    var openedFolder by remember { mutableStateOf<VideoFolder?>(null) }

    val signal by openVideoSignal.collectAsState()
    LaunchedEffect(signal) {
        if (signal) {
            showSplash = false
            showFloatingVideoPopup = false
            overlayRoute = "video_player"
            openVideoSignal.value = false
        }
    }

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
    val pinnedFolders by prefs.pinnedFolders.collectAsState(initial = emptySet())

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

    fun routeShortcut(toolId: String) {
        when (toolId) {
            "files" -> activeTab = RootTab.FILES
            "privacy" -> overlayRoute = "private"
            else -> overlayRoute = toolId
        }
    }

    // Main app box so the draggable in-app floating video popup can float over ANY tab!
    Box(modifier = Modifier.fillMaxSize()) {
        // Fullscreen overlays
        when (overlayRoute) {
            "video_player" -> {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                    VideoPlayerScreen(
                        controller = controller,
                        decoderMode = decoderMode,
                        onDecoderChange = { scope.launch { prefs.setDecoderMode(it.label) } },
                        onEnterPip = onEnterPip,
                        onBack = {
                            // Open draggable in-app floating mini-video overlay when pressing Back!
                            if (controller.isVideoActive.value && controller.currentUri.value != null) {
                                showFloatingVideoPopup = true
                            }
                            overlayRoute = null
                        }
                    )
                }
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
                                showFloatingVideoPopup = false
                                controller.playVideoQueue(list, idx)
                                scope.launch { prefs.addRecentVideo(list[idx].uriString) }
                                overlayRoute = "video_player"
                            },
                            onToggleFavourite = { u -> scope.launch { prefs.toggleFavouriteVideo(u) } }
                        )
                    }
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
                            showFloatingVideoPopup = false
                            controller.playVideoQueue(list, idx)
                            overlayRoute = "video_player"
                        },
                        onBack = { overlayRoute = null }
                    )
                }
            }
            "playlists" -> {
                Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                    VideoPlaylistsScreen(
                        playlists = videoPlaylists,
                        allVideos = visibleVideos,
                        favouriteUris = favVideoUris,
                        onCreatePlaylist = { scope.launch { prefs.createPlaylist(it, isVideo = true) } },
                        onPlayVideos = { list, idx ->
                            showFloatingVideoPopup = false
                            controller.playVideoQueue(list, idx)
                            overlayRoute = "video_player"
                        },
                        onBack = { overlayRoute = null }
                    )
                }
            }
            "manager" -> {
                Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                    MediaManagerScreen(
                        stats = storageStats,
                        videos = visibleVideos,
                        onPlayVideos = { list, idx ->
                            showFloatingVideoPopup = false
                            controller.playVideoQueue(list, idx)
                            overlayRoute = "video_player"
                        },
                        onBack = { overlayRoute = null }
                    )
                }
            }
            "stream" -> {
                Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                    NetworkStreamScreen(
                        history = streamHistory,
                        onPlayUrl = { url ->
                            showFloatingVideoPopup = false
                            controller.playStreamUrl(url)
                            scope.launch { prefs.addStreamHistory(url) }
                            overlayRoute = "video_player"
                        },
                        onClearHistory = { scope.launch { prefs.clearStreamHistory() } },
                        onBack = { overlayRoute = null }
                    )
                }
            }
            "settings" -> {
                Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                    SettingsScreen(onBack = { overlayRoute = null })
                }
            }
            "popup_settings" -> {
                Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                    CustomPopupPlayScreen(
                        mode = pipMode,
                        onChangeMode = { scope.launch { prefs.setPipControlMode(it) } },
                        onBack = { overlayRoute = null }
                    )
                }
            }
            "legal", "help" -> {
                Box(modifier = Modifier.fillMaxSize().background(colors.background).statusBarsPadding().navigationBarsPadding()) {
                    StubToolScreen(
                        title = if (overlayRoute == "legal") "Legal" else "Help",
                        description = "BUBU Player v1.2.0 — Built with Kotlin, Jetpack Compose & Media3.",
                        icon = Icons.Outlined.HelpOutline,
                        onBack = { overlayRoute = null }
                    )
                }
            }
            else -> {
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
                                        RootTab.FILES -> Icons.Outlined.FolderOpen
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
                                    showFloatingVideoPopup = false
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
                                    showFloatingVideoPopup = false
                                    controller.playAudioQueue(list, idx)
                                    scope.launch { prefs.addRecentAudio(list[idx].uriString) }
                                    overlayRoute = "music_player"
                                },
                                onCreatePlaylist = { name -> scope.launch { prefs.createPlaylist(name, isVideo = false) } }
                            )
                            RootTab.FILES -> FileManagerScreen(
                                repo = fileRepo,
                                pinnedPaths = pinnedFolders,
                                onTogglePin = { p -> scope.launch { prefs.togglePinnedFolder(p) } },
                                onPlayVideos = { list, idx ->
                                    showFloatingVideoPopup = false
                                    controller.playVideoQueue(list, idx)
                                    overlayRoute = "video_player"
                                },
                                onPlayAudio = { list, idx ->
                                    showFloatingVideoPopup = false
                                    controller.playAudioQueue(list, idx)
                                    overlayRoute = "music_player"
                                }
                            )
                            RootTab.ME -> MeScreen(onNavigate = { routeShortcut(it) })
                        }
                    }
                }
            }
        }

        // Draggable In-App Floating Mini-Video Popup (shown when pressing Back from Video Player)
        if (showFloatingVideoPopup && overlayRoute != "video_player" && isVideoActive && currentUri != null) {
            var offsetX by remember { mutableFloatStateOf(24f) }
            var offsetY by remember { mutableFloatStateOf(240f) }

            Surface(
                shape = RoundedCornerShape(12.dp),
                shadowElevation = 10.dp,
                color = Color.Black,
                modifier = Modifier
                    .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                    .width(210.dp)
                    .height(120.dp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            offsetX += dragAmount.x
                            offsetY += dragAmount.y
                        }
                    }
                    .clickable {
                        showFloatingVideoPopup = false
                        overlayRoute = "video_player"
                    }
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                player = controller.exoPlayer
                                useController = false
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            }
                        },
                        update = { it.player = controller.exoPlayer },
                        modifier = Modifier.fillMaxSize()
                    )
                    // Top-right close & expand buttons
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                    ) {
                        IconButton(
                            onClick = {
                                showFloatingVideoPopup = false
                                overlayRoute = "video_player"
                            },
                            modifier = Modifier
                                .size(26.dp)
                                .background(Color.Black.copy(0.6f), CircleShape)
                        ) {
                            Icon(Icons.Outlined.OpenInFull, contentDescription = "Expand", tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                        IconButton(
                            onClick = {
                                controller.exoPlayer.pause()
                                showFloatingVideoPopup = false
                            },
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .size(26.dp)
                                .background(Color.Black.copy(0.6f), CircleShape)
                        ) {
                            Icon(Icons.Outlined.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                    // Center play/pause toggle
                    IconButton(
                        onClick = { controller.togglePlayPause() },
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(38.dp)
                            .background(Color.Black.copy(0.55f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}
