package com.bubuplayer.app.ui.screens.music

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import com.bubuplayer.app.ui.components.MxSlimSlider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Lyrics
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.RepeatOne
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.bubuplayer.app.data.model.AudioFolder
import com.bubuplayer.app.data.model.AudioItem
import com.bubuplayer.app.data.model.MediaPlaylist
import com.bubuplayer.app.data.model.MusicSortField
import com.bubuplayer.app.data.model.formatDuration
import com.bubuplayer.app.player.PlayerController
import com.bubuplayer.app.ui.components.EqualizerPanel
import com.bubuplayer.app.ui.theme.LocalBubuColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicScreen(
    tracks: List<AudioItem>,
    folders: List<AudioFolder>,
    playlists: List<MediaPlaylist>,
    favouriteUris: Set<String>,
    recentUris: List<String>,
    onPlayTracks: (List<AudioItem>, Int) -> Unit,
    onCreatePlaylist: (String) -> Unit
) {
    val colors = LocalBubuColors.current
    val tabs = listOf("Tracks", "Playlists", "Albums", "Artists", "Folders")
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var sortField by remember { mutableStateOf(MusicSortField.TITLE) }
    var sortAsc by remember { mutableStateOf(true) }
    var showSortSheet by remember { mutableStateOf(false) }
    var showNewPlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }

    val filteredTracks = remember(tracks, searchQuery, sortField, sortAsc) {
        val base = tracks.filter {
            searchQuery.isBlank() ||
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.artist.contains(searchQuery, ignoreCase = true)
        }
        val sorted = when (sortField) {
            MusicSortField.TITLE -> base.sortedBy { it.title.lowercase() }
            MusicSortField.DATE -> base.sortedBy { it.dateAddedSec }
        }
        if (sortAsc) sorted else sorted.reversed()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Music",
                color = colors.textPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { showSortSheet = true }) {
                Icon(Icons.Outlined.MoreVert, contentDescription = "Options", tint = colors.textPrimary)
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = colors.background,
            contentColor = colors.accent,
            edgePadding = 12.dp,
            indicator = { tabPositions ->
                Box(
                    Modifier
                        .tabIndicatorOffset(tabPositions[selectedTab])
                        .height(2.dp)
                        .background(colors.accent)
                )
            },
            divider = { HorizontalDivider(color = colors.divider) }
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = label,
                            color = if (selectedTab == idx) colors.textPrimary else colors.textSecondary,
                            fontSize = 14.sp,
                            fontWeight = if (selectedTab == idx) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        // Search + Shuffle All / Sort row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.divider, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.Search,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search ${tabs[selectedTab]}...",
                            color = colors.textSecondary,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = colors.textPrimary, fontSize = 13.sp),
                        cursorBrush = SolidColor(colors.accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { searchQuery = "" },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = "Clear",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            if (selectedTab == 0) {
                OutlinedButton(
                    onClick = {
                        if (filteredTracks.isNotEmpty()) {
                            onPlayTracks(filteredTracks.shuffled(), 0)
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(Icons.Outlined.Shuffle, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Shuffle All", color = colors.textPrimary, fontSize = 12.sp)
                }
                IconButton(onClick = { showSortSheet = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Outlined.SwapVert, contentDescription = "Sort", tint = colors.textPrimary)
                }
            } else if (selectedTab == 1) {
                Button(
                    onClick = { showNewPlaylistDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Text("+ New Playlist", color = Color.White, fontSize = 12.sp)
                }
            }
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(contentPadding = PaddingValues(bottom = 86.dp)) {
                    items(filteredTracks, key = { it.id }) { track ->
                        TrackRow(track = track) {
                            onPlayTracks(filteredTracks, filteredTracks.indexOf(track).coerceAtLeast(0))
                        }
                    }
                }
            }
            1 -> {
                LazyColumn(contentPadding = PaddingValues(bottom = 86.dp)) {
                    item {
                        PlaylistSummaryRow(
                            title = "My Favourites",
                            subtitle = "${favouriteUris.size} Songs",
                            tint = Color(0xFFE91E63)
                        ) {
                            val favs = tracks.filter { favouriteUris.contains(it.uriString) }
                            if (favs.isNotEmpty()) onPlayTracks(favs, 0)
                        }
                    }
                    item {
                        PlaylistSummaryRow(
                            title = "Recently Played",
                            subtitle = "${recentUris.size} Songs",
                            tint = Color(0xFFFFB300)
                        ) {
                            val rec = recentUris.mapNotNull { u -> tracks.firstOrNull { it.uriString == u } }
                            if (rec.isNotEmpty()) onPlayTracks(rec, 0)
                        }
                    }
                    items(playlists, key = { it.id }) { pl ->
                        PlaylistSummaryRow(
                            title = pl.name,
                            subtitle = "${pl.itemUris.size} Songs",
                            tint = colors.accent
                        ) {
                            val items = pl.itemUris.mapNotNull { u -> tracks.firstOrNull { it.uriString == u } }
                            if (items.isNotEmpty()) onPlayTracks(items, 0)
                        }
                    }
                }
            }
            2 -> {
                val albums = tracks.groupBy { it.album }.entries.toList()
                LazyColumn(contentPadding = PaddingValues(bottom = 86.dp)) {
                    items(albums) { (album, list) ->
                        GroupRow(Icons.Outlined.Album, album, "${list.size} Songs") {
                            onPlayTracks(list, 0)
                        }
                    }
                }
            }
            3 -> {
                val artists = tracks.groupBy { it.artist }.entries.toList()
                LazyColumn(contentPadding = PaddingValues(bottom = 86.dp)) {
                    items(artists) { (artist, list) ->
                        GroupRow(Icons.Outlined.Person, artist, "${list.size} Songs") {
                            onPlayTracks(list, 0)
                        }
                    }
                }
            }
            4 -> {
                LazyColumn(contentPadding = PaddingValues(bottom = 86.dp)) {
                    items(folders, key = { it.name }) { folder ->
                        GroupRow(Icons.Outlined.Folder, folder.name, "${folder.songCount} Songs") {
                            onPlayTracks(folder.tracks, 0)
                        }
                    }
                }
            }
        }
    }

    if (showSortSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSortSheet = false },
            containerColor = colors.surfaceElevated
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text("Sort by", color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { sortField = MusicSortField.TITLE },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (sortField == MusicSortField.TITLE) colors.accent else colors.surface
                        ),
                        modifier = Modifier.weight(1f)
                    ) { Text("Title", color = if (sortField == MusicSortField.TITLE) Color.White else colors.textSecondary) }
                    Button(
                        onClick = { sortField = MusicSortField.DATE },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (sortField == MusicSortField.DATE) colors.accent else colors.surface
                        ),
                        modifier = Modifier.weight(1f)
                    ) { Text("Date", color = if (sortField == MusicSortField.DATE) Color.White else colors.textSecondary) }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { sortAsc = true }, modifier = Modifier.weight(1f)) {
                        Text("A to Z", color = if (sortAsc) colors.accent else colors.textSecondary)
                    }
                    OutlinedButton(onClick = { sortAsc = false }, modifier = Modifier.weight(1f)) {
                        Text("Z to A", color = if (!sortAsc) colors.accent else colors.textSecondary)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { showSortSheet = false }) { Text("Done", color = colors.accent) }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showNewPlaylistDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showNewPlaylistDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("New Playlist", color = colors.textPrimary) },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    placeholder = { Text("Playlist name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newPlaylistName.isNotBlank()) {
                        onCreatePlaylist(newPlaylistName)
                        newPlaylistName = ""
                    }
                    showNewPlaylistDialog = false
                }) { Text("Create", color = colors.accent) }
            },
            dismissButton = {
                TextButton(onClick = { showNewPlaylistDialog = false }) { Text("Cancel", color = colors.textSecondary) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicFullPlayerScreen(
    controller: PlayerController,
    favouriteUris: Set<String>,
    onToggleFavourite: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalBubuColors.current
    val title by controller.currentTitle.collectAsState()
    val artist by controller.currentArtist.collectAsState()
    val artUri by controller.currentArtUri.collectAsState()
    val currentUri by controller.currentUri.collectAsState()
    val isPlaying by controller.isPlaying.collectAsState()
    val shuffle by controller.shuffleEnabled.collectAsState()
    val repeatMode by controller.repeatMode.collectAsState()
    val audioQueue by controller.audioQueue.collectAsState()
    val currentIndex by controller.currentIndex.collectAsState()
    val eqState by controller.eqState.collectAsState()

    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var showEqSheet by remember { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }
    var showLyrics by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }
    val playbackSpeed by controller.playbackSpeed.collectAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "vinyl")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    LaunchedEffect(Unit) {
        while (true) {
            positionMs = controller.exoPlayer.currentPosition.coerceAtLeast(0L)
            durationMs = controller.exoPlayer.duration.coerceAtLeast(0L)
            delay(250)
        }
    }

    val isFav = currentUri != null && favouriteUris.contains(currentUri)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A1D21), Color(0xFF0A0B0E), Color.Black)
                )
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDismiss) {
                Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(30.dp))
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title.ifBlank { "Now Playing" },
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = artist,
                    color = Color(0xFF9EA6B0),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = { showEqSheet = true }) {
                Icon(Icons.Outlined.Equalizer, contentDescription = "EQ", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Rotating Vinyl Disc centerpiece (matching Screenshot #33)
        if (!showLyrics) {
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .graphicsLayer(rotationZ = if (isPlaying) rotation else 0f)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFF282B30), Color(0xFF0F1114), Color(0xFF24272C), Color(0xFF0B0C0E))
                        )
                    )
                    .border(4.dp, Color(0xFF31353C), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(134.dp)
                        .clip(CircleShape)
                        .background(colors.accent.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (artUri != null) {
                        AsyncImage(
                            model = artUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(Icons.Outlined.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(56.dp))
                    }
                }
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color.Black)
                        .border(2.dp, Color(0xFF454A52), CircleShape)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No embedded lyrics found for this track.\nPlace a matching .lrc file next to the song.",
                    color = Color(0xFF9EA6B0),
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Quick action row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(onClick = { showEqSheet = true }) {
                Icon(Icons.Outlined.Equalizer, contentDescription = "EQ", tint = Color.White)
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showSpeedDialog = true }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Outlined.Speed, contentDescription = "Speed", tint = if (playbackSpeed != 1.0f) colors.accent else Color.White)
                Text("${playbackSpeed}x", color = if (playbackSpeed != 1.0f) colors.accent else Color(0xFF9EA6B0), fontSize = 10.sp)
            }
            IconButton(onClick = { currentUri?.let(onToggleFavourite) }) {
                Icon(
                    imageVector = if (isFav) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favourite",
                    tint = if (isFav) Color(0xFFE91E63) else Color.White
                )
            }
            IconButton(onClick = { showQueueSheet = true }) {
                Icon(Icons.Outlined.QueueMusic, contentDescription = "Queue", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(formatDuration(positionMs), color = Color(0xFF9EA6B0), fontSize = 12.sp)
            Text(formatDuration(durationMs), color = Color(0xFF9EA6B0), fontSize = 12.sp)
        }
        MxSlimSlider(
            value = if (durationMs > 0) positionMs.toFloat() / durationMs else 0f,
            onValueChange = { if (durationMs > 0) controller.seekTo((it * durationMs).toLong()) },
            activeColor = colors.accent,
            inactiveColor = Color.White.copy(alpha = 0.25f),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { controller.toggleShuffle() }) {
                Icon(
                    Icons.Outlined.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (shuffle) colors.accent else Color.White
                )
            }
            IconButton(onClick = { controller.skipPrev() }) {
                Icon(Icons.Outlined.SkipPrevious, contentDescription = "Prev", tint = Color.White, modifier = Modifier.size(34.dp))
            }
            IconButton(
                onClick = { controller.togglePlayPause() },
                modifier = Modifier
                    .size(64.dp)
                    .border(2.dp, Color.White, CircleShape)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
            IconButton(onClick = { controller.skipNext() }) {
                Icon(Icons.Outlined.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(34.dp))
            }
            IconButton(onClick = { controller.cycleRepeatMode() }) {
                Icon(
                    imageVector = if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Outlined.RepeatOne else Icons.Outlined.Repeat,
                    contentDescription = "Repeat",
                    tint = if (repeatMode != Player.REPEAT_MODE_OFF) colors.accent else Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = { showLyrics = !showLyrics }) {
                Icon(Icons.Outlined.Lyrics, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Lyrics", color = Color.White, fontSize = 13.sp)
            }
            TextButton(onClick = { showQueueSheet = true }) {
                Icon(Icons.Outlined.QueueMusic, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Playing Queue", color = Color.White, fontSize = 13.sp)
            }
        }
    }

    if (showSpeedDialog) {
        val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)
        AlertDialog(
            onDismissRequest = { showSpeedDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Playback Speed", color = colors.textPrimary) },
            text = {
                Column {
                    speeds.forEach { s ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    controller.setSpeed(s)
                                    showSpeedDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = playbackSpeed == s, onClick = {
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
                    Text("Close", color = colors.accent)
                }
            }
        )
    }

    if (showEqSheet) {
        ModalBottomSheet(onDismissRequest = { showEqSheet = false }, containerColor = colors.surfaceElevated) {
            EqualizerPanel(eqState = eqState, onUpdate = { controller.applyEqState(it) })
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showQueueSheet) {
        ModalBottomSheet(onDismissRequest = { showQueueSheet = false }, containerColor = colors.surfaceElevated) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Playing Queue (${audioQueue.size})", color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    itemsIndexed(audioQueue) { idx, t ->
                        val active = idx == currentIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    controller.playAudioQueue(audioQueue, idx)
                                    showQueueSheet = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = t.title,
                                color = if (active) colors.accent else colors.textPrimary,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(formatDuration(t.durationMs), color = colors.textSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackRow(track: AudioItem, onClick: () -> Unit) {
    val colors = LocalBubuColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            if (track.albumArtUri != null) {
                AsyncImage(
                    model = track.albumArtUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(Icons.Outlined.MusicNote, contentDescription = null, tint = colors.accent)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = colors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.artist,
                color = colors.textSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(formatDuration(track.durationMs), color = colors.textTertiary, fontSize = 11.sp)
    }
}

@Composable
private fun PlaylistSummaryRow(
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit
) {
    val colors = LocalBubuColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Favorite, contentDescription = null, tint = tint)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = colors.textSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
private fun GroupRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = LocalBubuColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.surfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = colors.textSecondary)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, color = colors.textPrimary, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = colors.textSecondary, fontSize = 12.sp)
        }
    }
}
