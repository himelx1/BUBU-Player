package com.bubuplayer.app.ui.screens.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lan
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.PlaylistPlay
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.content.Intent
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import com.bubuplayer.app.data.model.MediaPlaylist
import com.bubuplayer.app.data.model.PipControlMode
import com.bubuplayer.app.data.model.StorageStats
import com.bubuplayer.app.data.model.StreamHistoryItem
import com.bubuplayer.app.data.model.ThemeMode
import com.bubuplayer.app.data.model.VideoItem
import com.bubuplayer.app.data.model.formatFileSize
import com.bubuplayer.app.ui.screens.local.VideoListRow
import com.bubuplayer.app.ui.theme.ClassicThemeSwatches
import com.bubuplayer.app.ui.theme.LocalBubuColors
import com.bubuplayer.app.ui.theme.MxGreen

@Composable
private fun ToolTopBar(title: String, onBack: () -> Unit, trailing: @Composable () -> Unit = {}) {
    val colors = LocalBubuColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
        }
        Text(
            text = title,
            color = colors.textPrimary,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        trailing()
    }
}

@Composable
fun AppThemeScreen(
    currentMode: ThemeMode,
    currentAccentHex: Long,
    onSelectMode: (ThemeMode) -> Unit,
    onSelectAccent: (Long) -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalBubuColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ToolTopBar("App Theme", onBack)
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ThemeModeCard("Adaptive", currentMode == ThemeMode.ADAPTIVE, Color(0xFF4F5D75), Modifier.weight(1f)) {
                    onSelectMode(ThemeMode.ADAPTIVE)
                }
                ThemeModeCard("Light Theme", currentMode == ThemeMode.LIGHT, Color(0xFFE8F1FA), Modifier.weight(1f)) {
                    onSelectMode(ThemeMode.LIGHT)
                }
                ThemeModeCard("Dark Theme", currentMode == ThemeMode.DARK, Color(0xFF1A1D21), Modifier.weight(1f)) {
                    onSelectMode(ThemeMode.DARK)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Classic Themes", color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(14.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(ClassicThemeSwatches) { hex ->
                    val selected = hex == currentAccentHex
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(hex))
                            .border(
                                width = if (selected) 3.dp else 0.dp,
                                color = if (selected) colors.textPrimary else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectAccent(hex) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(Icons.Outlined.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeModeCard(
    label: String,
    selected: Boolean,
    swatchBg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalBubuColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(swatchBg)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) colors.accent else colors.divider,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 18.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = if (swatchBg == Color(0xFFE8F1FA)) Color(0xFF111315) else Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (selected) {
            Spacer(modifier = Modifier.height(4.dp))
            Text("Using", color = colors.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PrivateFolderScreen(
    savedPin: String?,
    allVideos: List<VideoItem>,
    privateUris: Set<String>,
    onSetPin: (String) -> Unit,
    onTogglePrivate: (String) -> Unit,
    onPlayVideos: (List<VideoItem>, Int) -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalBubuColors.current
    var unlocked by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val privateVideos = allVideos.filter { privateUris.contains(it.uriString) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ToolTopBar("Private Folder", onBack)
            if (!unlocked) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = colors.accent, modifier = Modifier.size(56.dp))
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (savedPin == null) "Set a 4-digit PIN for Private Folder" else "Enter your PIN to unlock",
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 6) pinInput = it },
                        placeholder = { Text("Enter PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    errorMsg?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, color = Color(0xFFE5493A), fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (savedPin == null) {
                                if (pinInput.length >= 4) {
                                    onSetPin(pinInput)
                                    unlocked = true
                                    errorMsg = null
                                } else {
                                    errorMsg = "PIN must be at least 4 digits"
                                }
                            } else {
                                if (pinInput == savedPin) {
                                    unlocked = true
                                    errorMsg = null
                                } else {
                                    errorMsg = "Incorrect PIN"
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                    ) {
                        Text(if (savedPin == null) "Set PIN & Enter" else "Unlock", color = Color.White)
                    }
                }
            } else {
                if (privateVideos.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("You haven't added any files yet.", color = colors.textSecondary, fontSize = 14.sp)
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(bottom = 84.dp)) {
                        items(privateVideos, key = { it.id }) { v ->
                            VideoListRow(
                                video = v,
                                onClick = { onPlayVideos(privateVideos, privateVideos.indexOf(v).coerceAtLeast(0)) },
                                onMoreClick = { onTogglePrivate(v.uriString) }
                            )
                        }
                    }
                }
            }
        }

        if (unlocked) {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = colors.accent,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Add")
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Select Files To Add", color = colors.textPrimary) },
            text = {
                LazyColumn(modifier = Modifier.height(320.dp)) {
                    items(allVideos.take(50), key = { it.id }) { v ->
                        val locked = privateUris.contains(v.uriString)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTogglePrivate(v.uriString) }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(v.displayName, color = colors.textPrimary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            if (locked) Icon(Icons.Outlined.Check, contentDescription = null, tint = colors.accent)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Done", color = colors.accent) }
            }
        )
    }
}

@Composable
fun VideoPlaylistsScreen(
    playlists: List<MediaPlaylist>,
    allVideos: List<VideoItem>,
    favouriteUris: Set<String>,
    onCreatePlaylist: (String) -> Unit,
    onPlayVideos: (List<VideoItem>, Int) -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalBubuColors.current
    var showCreate by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ToolTopBar("Video Playlists", onBack)
        OutlinedButton(
            onClick = { showCreate = true },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Icon(Icons.Outlined.PlaylistPlay, contentDescription = null, tint = colors.accent)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Create New Playlist", color = colors.accent)
        }

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                PlaylistRowCard("Favourites", "${favouriteUris.size} videos") {
                    val list = allVideos.filter { favouriteUris.contains(it.uriString) }
                    if (list.isNotEmpty()) onPlayVideos(list, 0)
                }
            }
            items(playlists, key = { it.id }) { pl ->
                PlaylistRowCard(pl.name, "${pl.itemUris.size} videos") {
                    val list = pl.itemUris.mapNotNull { u -> allVideos.firstOrNull { it.uriString == u } }
                    if (list.isNotEmpty()) onPlayVideos(list, 0)
                }
            }
        }
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Create New Playlist", color = colors.textPrimary) },
            text = {
                OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("Playlist name") }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        onCreatePlaylist(name)
                        name = ""
                    }
                    showCreate = false
                }) { Text("Create", color = colors.accent) }
            },
            dismissButton = {
                TextButton(onClick = { showCreate = false }) { Text("Cancel", color = colors.textSecondary) }
            }
        )
    }
}

@Composable
private fun PlaylistRowCard(title: String, subtitle: String, onClick: () -> Unit) {
    val colors = LocalBubuColors.current
    Surface(
        color = colors.surfaceElevated,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.PlaylistPlay, contentDescription = null, tint = colors.accent, modifier = Modifier.size(30.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(subtitle, color = colors.textSecondary, fontSize = 12.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaManagerScreen(
    stats: StorageStats?,
    videos: List<VideoItem>,
    onPlayVideos: (List<VideoItem>, Int) -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalBubuColors.current
    val context = LocalContext.current
    val largeFiles = remember(videos) { videos.sortedByDescending { it.sizeBytes }.take(20) }
    var actionVideo by remember { mutableStateOf<VideoItem?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ToolTopBar("Media Manager", onBack)
        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                if (stats != null) {
                    val progress = if (stats.totalBytes > 0) stats.usedBytes.toFloat() / stats.totalBytes else 0f
                    Surface(
                        color = colors.surfaceElevated,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Device storage", color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Used ${formatFileSize(stats.usedBytes)} / ${formatFileSize(stats.totalBytes)}",
                                    color = colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progress.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = colors.accent,
                                trackColor = colors.divider
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Video: ${formatFileSize(stats.videoBytes)}", color = colors.textSecondary, fontSize = 11.sp)
                                Text("Music: ${formatFileSize(stats.audioBytes)}", color = colors.textSecondary, fontSize = 11.sp)
                                Text("Image: ${formatFileSize(stats.imageBytes)}", color = colors.textSecondary, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
            item {
                Surface(
                    color = colors.surfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.CleaningServices, contentDescription = null, tint = MxGreen)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Clean up for more space", color = colors.textPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text(
                            "Clean",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .background(MxGreen, RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            item {
                Text(
                    "Large Files",
                    color = colors.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
            items(largeFiles, key = { it.id }) { v ->
                VideoListRow(
                    video = v,
                    onClick = { onPlayVideos(largeFiles, largeFiles.indexOf(v).coerceAtLeast(0)) },
                    onMoreClick = { actionVideo = v }
                )
            }
        }
    }
    actionVideo?.let { video ->
        ModalBottomSheet(
            onDismissRequest = { actionVideo = null },
            containerColor = colors.surfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Text(video.displayName, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${formatFileSize(video.sizeBytes)} • ${video.resolutionLabel}", color = colors.textSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = colors.divider)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onPlayVideos(largeFiles, largeFiles.indexOf(video).coerceAtLeast(0))
                            actionVideo = null
                        }
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, tint = colors.textPrimary)
                    Spacer(modifier = Modifier.width(14.dp))
                    Text("Play", color = colors.textPrimary, fontSize = 14.sp)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = video.mimeType
                                putExtra(Intent.EXTRA_STREAM, video.uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share video"))
                            actionVideo = null
                        }
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, tint = colors.textPrimary)
                    Spacer(modifier = Modifier.width(14.dp))
                    Text("Share", color = colors.textPrimary, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}


@Composable
fun NetworkStreamScreen(
    history: List<StreamHistoryItem>,
    onPlayUrl: (String) -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalBubuColors.current
    var urlText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ToolTopBar("Network Stream", onBack)
        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = urlText,
                onValueChange = { urlText = it },
                placeholder = { Text("Enter the URL (http/https/m3u8/mp4)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    if (urlText.isNotBlank()) onPlayUrl(urlText.trim())
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Play Now", color = Color.White, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("History", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                if (history.isNotEmpty()) {
                    TextButton(onClick = onClearHistory) { Text("Clear", color = colors.accent) }
                }
            }
            if (history.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(top = 48.dp), contentAlignment = Alignment.Center) {
                    Text("You haven't streamed any content.", color = colors.textSecondary, fontSize = 13.sp)
                }
            } else {
                LazyColumn {
                    items(history) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPlayUrl(item.url) }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Link, contentDescription = null, tint = colors.accent)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(item.url, color = colors.textPrimary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val colors = LocalBubuColors.current
    val items = listOf(
        Icons.Outlined.List to "List",
        Icons.Outlined.PlayCircleOutline to "Player",
        Icons.Outlined.Memory to "Decoder",
        Icons.Outlined.MusicNote to "Audio",
        Icons.Outlined.Subtitles to "Subtitle",
        Icons.Outlined.Settings to "General",
        Icons.Outlined.Info to "Development",
        Icons.Outlined.Translate to "App Language"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ToolTopBar("Settings", onBack)
        LazyColumn {
            items(items) { (icon, title) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(title, color = colors.textPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = colors.textTertiary)
                }
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(horizontal = 18.dp))
            }
        }
    }
}

@Composable
fun CustomPopupPlayScreen(
    mode: PipControlMode,
    onChangeMode: (PipControlMode) -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalBubuColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ToolTopBar("Custom Pop-up Play", onBack)
        Column(modifier = Modifier.padding(18.dp)) {
            Text("Custom Pop-up Play Controls", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onChangeMode(PipControlMode.PREV_NEXT) }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Previous/Next (Default)", color = colors.textPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                RadioButton(selected = mode == PipControlMode.PREV_NEXT, onClick = { onChangeMode(PipControlMode.PREV_NEXT) })
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onChangeMode(PipControlMode.SEEK) }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Fast Forward/Rewind", color = colors.textPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                RadioButton(selected = mode == PipControlMode.SEEK, onClick = { onChangeMode(PipControlMode.SEEK) })
            }
        }
    }
}

@Composable
fun StubToolScreen(
    title: String,
    description: String,
    icon: ImageVector = Icons.Outlined.CloudQueue,
    onBack: () -> Unit
) {
    val colors = LocalBubuColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ToolTopBar(title, onBack)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, contentDescription = null, tint = colors.accent, modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(14.dp))
                Text(title, color = colors.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(description, color = colors.textSecondary, fontSize = 13.sp)
            }
        }
    }
}
