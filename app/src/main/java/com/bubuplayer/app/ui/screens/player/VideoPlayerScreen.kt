package com.bubuplayer.app.ui.screens.player

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import com.bubuplayer.app.ui.components.MxSlimSlider
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.BrightnessHigh
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.NightlightRound
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PictureInPictureAlt
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.bubuplayer.app.data.model.AspectMode
import com.bubuplayer.app.data.model.DecoderMode
import com.bubuplayer.app.data.model.formatDuration
import com.bubuplayer.app.player.PlayerController
import com.bubuplayer.app.ui.components.EqualizerPanel
import com.bubuplayer.app.ui.theme.LocalBubuColors
import kotlinx.coroutines.delay

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerScreen(
    controller: PlayerController,
    decoderMode: DecoderMode,
    onDecoderChange: (DecoderMode) -> Unit,
    onEnterPip: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val colors = LocalBubuColors.current

    val title by controller.currentTitle.collectAsState()
    val isPlaying by controller.isPlaying.collectAsState()
    val videoQueue by controller.videoQueue.collectAsState()
    val currentIndex by controller.currentIndex.collectAsState()
    val speed by controller.playbackSpeed.collectAsState()
    val eqState by controller.eqState.collectAsState()

    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var isLandscape by remember { mutableStateOf(false) }
    var aspectMode by remember { mutableStateOf(AspectMode.FIT) }
    var isMirrored by remember { mutableStateOf(false) }
    var nightMode by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }

    var showDecoderDialog by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }
    var showEqSheet by remember { mutableStateOf(false) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var showQueueDrawer by remember { mutableStateOf(false) }

    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }

    // Gesture HUD state
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    var gestureHudText by remember { mutableStateOf<String?>(null) }
    var gestureIsBrightness by remember { mutableStateOf(false) }
    var gestureIsSeek by remember { mutableStateOf(false) }
    var gesturePercent by remember { mutableFloatStateOf(0f) }
    var seekDeltaMs by remember { mutableLongStateOf(0L) }
    var dragBrightness by remember { mutableFloatStateOf(0.5f) }
    var dragVolume by remember { mutableFloatStateOf(0.5f) }
    var lastAppliedVol by remember { mutableStateOf(-1) }

    // Keep screen on while video player is open
    DisposableEffect(Unit) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Update progress ticker
    LaunchedEffect(Unit) {
        while (true) {
            positionMs = controller.exoPlayer.currentPosition.coerceAtLeast(0L)
            durationMs = controller.exoPlayer.duration.coerceAtLeast(0L)
            delay(250)
        }
    }

    // Auto-hide controls
    LaunchedEffect(controlsVisible, isPlaying) {
        if (controlsVisible && isPlaying) {
            delay(4000)
            controlsVisible = false
        }
    }

    BackHandler {
        if (isLocked) return@BackHandler
        onBack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Video surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = controller.exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
            },
            update = { view ->
                view.player = controller.exoPlayer
                view.resizeMode = when (aspectMode) {
                    AspectMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                    AspectMode.CROP -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    AspectMode.STRETCH -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(scaleX = if (isMirrored) -1f else 1f)
        )

        // Night mode overlay
        if (nightMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x55000000))
            )
        }

        // Gesture layer (Brightness left, Volume right, Horizontal Seek, Tap toggle)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isLocked) {
                    detectTapGestures(
                        onTap = { controlsVisible = !controlsVisible },
                        onDoubleTap = {
                            if (!isLocked) controller.togglePlayPause()
                        }
                    )
                }
                .pointerInput(isLocked) {
                    if (isLocked) return@pointerInput
                    detectVerticalDragGestures(
                        onDragStart = { startOffset ->
                            val lp = activity?.window?.attributes
                            dragBrightness = (lp?.screenBrightness ?: 0.5f).let { if (it < 0f) 0.5f else it }
                            val curInt = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                            dragVolume = curInt.toFloat() / maxVolume
                            lastAppliedVol = curInt
                            gestureIsBrightness = startOffset.x < size.width / 2f
                            gestureIsSeek = false
                        },
                        onDragEnd = { gestureHudText = null },
                        onDragCancel = { gestureHudText = null }
                    ) { change, dragAmount ->
                        change.consume()
                        val delta = -dragAmount / size.height.coerceAtLeast(1)
                        if (gestureIsBrightness) {
                            val next = (dragBrightness + delta * 1.25f).coerceIn(0.05f, 1.0f)
                            dragBrightness = next
                            val lp = activity?.window?.attributes
                            if (lp != null) {
                                lp.screenBrightness = next
                                activity.window.attributes = lp
                            }
                            gesturePercent = next
                            gestureHudText = "${(next * 100).toInt()}%"
                        } else {
                            val next = (dragVolume + delta * 1.25f).coerceIn(0f, 1f)
                            dragVolume = next
                            val nextInt = kotlin.math.round(next * maxVolume).toInt().coerceIn(0, maxVolume)
                            if (nextInt != lastAppliedVol) {
                                lastAppliedVol = nextInt
                                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, nextInt, 0)
                            }
                            gesturePercent = next
                            gestureHudText = "${(next * 100).toInt()}%"
                        }
                    }
                }
                .pointerInput(isLocked) {
                    if (isLocked) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { seekDeltaMs = 0L },
                        onDragEnd = {
                            if (seekDeltaMs != 0L) controller.seekBy(seekDeltaMs)
                            gestureHudText = null
                            gestureIsSeek = false
                        },
                        onDragCancel = {
                            gestureHudText = null
                            gestureIsSeek = false
                        }
                    ) { change, dragAmount ->
                        change.consume()
                        gestureIsSeek = true
                        seekDeltaMs += (dragAmount * 120f).toLong()
                        val sign = if (seekDeltaMs >= 0) "+" else "-"
                        val target = (positionMs + seekDeltaMs).coerceIn(0L, durationMs.coerceAtLeast(0L))
                        gestureHudText = "${formatDuration(target)}\n[$sign${formatDuration(kotlin.math.abs(seekDeltaMs))}]"
                    }
                }
        )

        // Center gesture HUD (Screenshot #40, #41, #42)
        if (gestureHudText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (!gestureIsSeek) {
                        Icon(
                            imageVector = if (gestureIsBrightness) Icons.Outlined.BrightnessHigh else Icons.Outlined.VolumeUp,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text(
                        text = gestureHudText ?: "",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Lock button when locked (Screenshot #52)
        if (isLocked && controlsVisible) {
            IconButton(
                onClick = { isLocked = false },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .displayCutoutPadding()
                    .padding(20.dp)
                    .background(Color.Black.copy(alpha = 0.55f), CircleShape)
            ) {
                Icon(Icons.Outlined.Lock, contentDescription = "Unlock", tint = Color.White)
            }
        }

        // Controls Overlay
        AnimatedVisibility(
            visible = controlsVisible && !isLocked,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top gradient + bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent)
                            )
                        )
                        .statusBarsPadding()
                        .displayCutoutPadding()
                        .padding(top = 6.dp, start = 6.dp, end = 6.dp, bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = decoderMode.label,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .clickable { showDecoderDialog = true }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        IconButton(onClick = { showMoreSheet = true }) {
                            Icon(Icons.Outlined.MoreVert, contentDescription = "More", tint = Color.White)
                        }
                    }

                    // MX Quick Action Strip (Equalizer, Speed, PiP, Mute, Night, Mirror, Queue)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlayerPillAction(Icons.Outlined.Equalizer, "EQ") { showEqSheet = true }
                        PlayerPillAction(Icons.Outlined.Speed, "${speed}x") { showSpeedDialog = true }
                        PlayerPillAction(Icons.Outlined.PictureInPictureAlt, "Pop-up") { onEnterPip() }
                        PlayerPillAction(
                            if (isMuted) Icons.Outlined.VolumeOff else Icons.Outlined.VolumeUp,
                            if (isMuted) "Muted" else "Mute"
                        ) {
                            isMuted = !isMuted
                            controller.setMuted(isMuted)
                        }
                        PlayerPillAction(Icons.Outlined.NightlightRound, "Night") { nightMode = !nightMode }
                        PlayerPillAction(Icons.Outlined.Flip, "Mirror") { isMirrored = !isMirrored }
                        PlayerPillAction(Icons.Outlined.QueueMusic, "Queue") { showQueueDrawer = true }
                    }
                }

                // Bottom gradient + seekbar + transport
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                            )
                        )
                        .navigationBarsPadding()
                        .displayCutoutPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(formatDuration(positionMs), color = Color.White, fontSize = 12.sp)
                        MxSlimSlider(
                            value = if (durationMs > 0) positionMs.toFloat() / durationMs else 0f,
                            onValueChange = { frac ->
                                if (durationMs > 0) controller.seekTo((frac * durationMs).toLong())
                            },
                            activeColor = colors.accent,
                            inactiveColor = Color.White.copy(alpha = 0.35f),
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 10.dp)
                        )
                        Text(formatDuration(durationMs), color = Color.White, fontSize = 12.sp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { isLocked = true }) {
                            Icon(Icons.Outlined.LockOpen, contentDescription = "Lock", tint = Color.White)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { controller.skipPrev() }) {
                                Icon(Icons.Outlined.SkipPrevious, contentDescription = "Prev", tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = { controller.togglePlayPause() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color.White.copy(alpha = 0.16f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = { controller.skipNext() }) {
                                Icon(Icons.Outlined.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                        }
                        Row {
                            IconButton(onClick = {
                                aspectMode = when (aspectMode) {
                                    AspectMode.FIT -> AspectMode.CROP
                                    AspectMode.CROP -> AspectMode.STRETCH
                                    AspectMode.STRETCH -> AspectMode.FIT
                                }
                            }) {
                                Icon(Icons.Outlined.AspectRatio, contentDescription = "Aspect", tint = Color.White)
                            }
                            IconButton(onClick = {
                                isLandscape = !isLandscape
                                activity?.requestedOrientation = if (isLandscape) {
                                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                } else {
                                    ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                }
                            }) {
                                Icon(Icons.Outlined.ScreenRotation, contentDescription = "Rotate", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Now Playing Queue Slide-out Drawer (Screenshot #24)
        if (showQueueDrawer) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(290.dp)
                    .align(Alignment.CenterEnd)
                    .background(Color(0xEE121417))
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .displayCutoutPadding()
                    .padding(14.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Now Playing (${videoQueue.size})",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(onClick = { showQueueDrawer = false }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                    LazyColumn {
                        itemsIndexed(videoQueue) { idx, v ->
                            val isCurrent = idx == currentIndex
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isCurrent) colors.accent.copy(alpha = 0.2f) else Color.Transparent, RoundedCornerShape(6.dp))
                                    .clickable {
                                        controller.playVideoQueue(videoQueue, idx)
                                        showQueueDrawer = false
                                    }
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(72.dp)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Color(0xFF23272D))
                                ) {
                                    AsyncImage(
                                        model = v.uri,
                                        contentDescription = v.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = v.displayName,
                                        color = if (isCurrent) colors.accent else Color.White,
                                        fontSize = 12.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        lineHeight = 15.sp
                                    )
                                    Text(
                                        text = "${formatDuration(v.durationMs)} • ${v.resolutionLabel}",
                                        color = Color(0xFF9EA6B0),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Decoder Selector Dialog (Screenshot #43)
    if (showDecoderDialog) {
        AlertDialog(
            onDismissRequest = { showDecoderDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Select decoder", color = colors.textPrimary) },
            text = {
                Column {
                    DecoderMode.entries.forEach { mode ->
                        val label = when (mode) {
                            DecoderMode.HW -> "HW decoder"
                            DecoderMode.HW_PLUS -> "HW+ decoder"
                            DecoderMode.SW -> "SW decoder"
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDecoderChange(mode)
                                    showDecoderDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = decoderMode == mode, onClick = {
                                onDecoderChange(mode)
                                showDecoderDialog = false
                            })
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, color = colors.textPrimary, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDecoderDialog = false }) {
                    Text("Close", color = colors.accent)
                }
            }
        )
    }

    // Speed Dialog
    if (showSpeedDialog) {
        val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f)
        AlertDialog(
            onDismissRequest = { showSpeedDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Playback Speed", color = colors.textPrimary) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    speeds.forEach { s ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    controller.setSpeed(s)
                                    showSpeedDialog = false
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = speed == s, onClick = {
                                controller.setSpeed(s)
                                showSpeedDialog = false
                            })
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${s}x", color = colors.textPrimary, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSpeedDialog = false }) {
                    Text("Done", color = colors.accent)
                }
            }
        )
    }

    // Equalizer Sheet
    if (showEqSheet) {
        ModalBottomSheet(
            onDismissRequest = { showEqSheet = false },
            containerColor = colors.surfaceElevated
        ) {
            EqualizerPanel(eqState = eqState, onUpdate = { controller.applyEqState(it) })
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // More Menu Sheet (Screenshot #50)
    if (showMoreSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMoreSheet = false },
            containerColor = colors.surfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MoreGridBtn(Icons.Outlined.Headphones, "Audio Track") { showMoreSheet = false }
                    MoreGridBtn(Icons.Outlined.Subtitles, "Subtitle") { showMoreSheet = false }
                    MoreGridBtn(Icons.Outlined.QueueMusic, "Queue") {
                        showMoreSheet = false
                        showQueueDrawer = true
                    }
                    MoreGridBtn(Icons.Outlined.AspectRatio, aspectMode.label) {
                        aspectMode = when (aspectMode) {
                            AspectMode.FIT -> AspectMode.CROP
                            AspectMode.CROP -> AspectMode.STRETCH
                            AspectMode.STRETCH -> AspectMode.FIT
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MoreGridBtn(Icons.Outlined.Equalizer, "Equalizer") {
                        showMoreSheet = false
                        showEqSheet = true
                    }
                    MoreGridBtn(Icons.Outlined.Repeat, "Loop") { controller.cycleRepeatMode() }
                    MoreGridBtn(Icons.Outlined.PictureInPictureAlt, "Pop-up") {
                        showMoreSheet = false
                        onEnterPip()
                    }
                    MoreGridBtn(Icons.Outlined.Speed, "${speed}x") {
                        showMoreSheet = false
                        showSpeedDialog = true
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun PlayerPillAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp)
    }
}

@Composable
private fun MoreGridBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val colors = LocalBubuColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(72.dp)
            .clickable { onClick() }
            .padding(vertical = 8.dp)
    ) {
        Icon(icon, contentDescription = label, tint = colors.textPrimary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, color = colors.textSecondary, fontSize = 11.sp, maxLines = 1)
    }
}
