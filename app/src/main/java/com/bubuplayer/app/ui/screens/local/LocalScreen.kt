package com.bubuplayer.app.ui.screens.local

import android.content.Intent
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
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bubuplayer.app.data.model.LayoutMode
import com.bubuplayer.app.data.model.LocalViewMode
import com.bubuplayer.app.data.model.MediaPlaylist
import com.bubuplayer.app.data.model.VideoFolder
import com.bubuplayer.app.data.model.VideoItem
import com.bubuplayer.app.data.model.VideoSortField
import com.bubuplayer.app.data.model.formatDuration
import com.bubuplayer.app.ui.components.QuickToolsCarousel
import com.bubuplayer.app.ui.theme.LocalBubuColors
import com.bubuplayer.app.ui.theme.MxRedBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalScreen(
    folders: List<VideoFolder>,
    videos: List<VideoItem>,
    favouriteUris: Set<String>,
    playlists: List<MediaPlaylist>,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onOpenFolder: (VideoFolder) -> Unit,
    onPlayVideos: (List<VideoItem>, Int) -> Unit,
    onToggleFavourite: (String) -> Unit,
    onLockPrivate: (String) -> Unit,
    onAddToPlaylist: (String, String) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onToolClick: (String) -> Unit
) {
    val colors = LocalBubuColors.current
    val context = LocalContext.current

    var viewMode by remember { mutableStateOf(LocalViewMode.FOLDERS) }
    var layoutMode by remember { mutableStateOf(LayoutMode.LIST) }
    var sortField by remember { mutableStateOf(VideoSortField.DATE) }
    var sortAscending by remember { mutableStateOf(false) }

    var searchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var showViewSortSheet by remember { mutableStateOf(false) }
    var actionVideo by remember { mutableStateOf<VideoItem?>(null) }
    var playlistPickerVideo by remember { mutableStateOf<VideoItem?>(null) }
    var newPlaylistName by remember { mutableStateOf("") }

    val filteredFolders = remember(folders, searchQuery, sortAscending, sortField) {
        val base = folders.filter {
            searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true)
        }
        val sorted = when (sortField) {
            VideoSortField.SIZE -> base.sortedBy { it.totalSizeBytes }
            VideoSortField.DATE -> base.sortedBy { it.latestDateSec }
            else -> base.sortedBy { it.name.lowercase() }
        }
        if (sortAscending) sorted else sorted.reversed()
    }

    val filteredVideos = remember(videos, searchQuery, sortAscending, sortField) {
        val base = videos.filter {
            searchQuery.isBlank() ||
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.folderName.contains(searchQuery, ignoreCase = true)
        }
        val sorted = when (sortField) {
            VideoSortField.TITLE -> base.sortedBy { it.title.lowercase() }
            VideoSortField.LENGTH -> base.sortedBy { it.durationMs }
            VideoSortField.SIZE -> base.sortedBy { it.sizeBytes }
            VideoSortField.RESOLUTION -> base.sortedBy { it.width * it.height }
            VideoSortField.PATH -> base.sortedBy { it.path.lowercase() }
            VideoSortField.TYPE -> base.sortedBy { it.mimeType }
            else -> base.sortedBy { it.dateAddedSec }
        }
        if (sortAscending) sorted else sorted.reversed()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar matching MX Player
            if (searchActive) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        searchActive = false
                        searchQuery = ""
                    }) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = colors.textPrimary)
                    }
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search media files", color = colors.textSecondary, fontSize = 14.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary,
                            cursorColor = colors.accent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (viewMode == LocalViewMode.FOLDERS) "Folders" else "Videos",
                        color = colors.textPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        viewMode = if (viewMode == LocalViewMode.FOLDERS) LocalViewMode.VIDEOS else LocalViewMode.FOLDERS
                    }) {
                        Icon(
                            imageVector = if (viewMode == LocalViewMode.FOLDERS) Icons.Outlined.VideoLibrary else Icons.Outlined.Folder,
                            contentDescription = "Switch View",
                            tint = colors.textPrimary
                        )
                    }
                    IconButton(onClick = { searchActive = true }) {
                        Icon(Icons.Outlined.Search, contentDescription = "Search", tint = colors.textPrimary)
                    }
                    IconButton(onClick = { showViewSortSheet = true }) {
                        Icon(
                            imageVector = if (layoutMode == LayoutMode.LIST) Icons.Outlined.ViewList else Icons.Outlined.GridView,
                            contentDescription = "View & Sort",
                            tint = colors.textPrimary
                        )
                    }
                }
            }

            // MX Quick-Tools Carousel
            QuickToolsCarousel(onToolClick = onToolClick)

            if (!hasPermission) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.Folder,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Allow media access to show your local videos and folders",
                            color = colors.textSecondary,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onRequestPermission,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                        ) {
                            Text("Grant Permission", color = Color.White)
                        }
                    }
                }
            } else if (viewMode == LocalViewMode.FOLDERS) {
                if (layoutMode == LayoutMode.LIST) {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 84.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredFolders, key = { it.bucketId }) { folder ->
                            FolderListRow(folder = folder, onClick = { onOpenFolder(folder) })
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredFolders, key = { it.bucketId }) { folder ->
                            FolderGridTile(folder = folder, onClick = { onOpenFolder(folder) })
                        }
                    }
                }
            } else {
                if (layoutMode == LayoutMode.LIST) {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 84.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredVideos, key = { it.id }) { video ->
                            VideoListRow(
                                video = video,
                                onClick = {
                                    val idx = filteredVideos.indexOf(video)
                                    onPlayVideos(filteredVideos, idx.coerceAtLeast(0))
                                },
                                onMoreClick = { actionVideo = video }
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredVideos, key = { it.id }) { video ->
                            VideoGridTile(
                                video = video,
                                onClick = {
                                    val idx = filteredVideos.indexOf(video)
                                    onPlayVideos(filteredVideos, idx.coerceAtLeast(0))
                                },
                                onMoreClick = { actionVideo = video }
                            )
                        }
                    }
                }
            }
        }

        // Floating circular play button (MX signature)
        if (hasPermission && videos.isNotEmpty()) {
            FloatingActionButton(
                onClick = { onPlayVideos(videos, 0) },
                containerColor = colors.accent,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 18.dp)
                    .size(54.dp)
            ) {
                Icon(Icons.Outlined.PlayArrow, contentDescription = "Resume", modifier = Modifier.size(30.dp))
            }
        }
    }

    // View & Sort Bottom Sheet (matching Screenshot #04)
    if (showViewSortSheet) {
        ModalBottomSheet(
            onDismissRequest = { showViewSortSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.surfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("View Mode", color = colors.textPrimary, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Text("Layout", color = colors.textPrimary, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SortChip("Files", viewMode == LocalViewMode.VIDEOS, Modifier.weight(1f)) {
                        viewMode = LocalViewMode.VIDEOS
                    }
                    SortChip("Folders", viewMode == LocalViewMode.FOLDERS, Modifier.weight(1f)) {
                        viewMode = LocalViewMode.FOLDERS
                    }
                    SortChip("List", layoutMode == LayoutMode.LIST, Modifier.weight(1f)) {
                        layoutMode = LayoutMode.LIST
                    }
                    SortChip("Grid", layoutMode == LayoutMode.GRID, Modifier.weight(1f)) {
                        layoutMode = LayoutMode.GRID
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Text("Sort", color = colors.textPrimary, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(10.dp))

                val row1 = listOf(
                    VideoSortField.TITLE to "Title",
                    VideoSortField.DATE to "Date",
                    VideoSortField.LENGTH to "Length",
                    VideoSortField.SIZE to "Size"
                )
                val row2 = listOf(
                    VideoSortField.RESOLUTION to "Resolution",
                    VideoSortField.PATH to "Path",
                    VideoSortField.TYPE to "Type"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row1.forEach { (field, label) ->
                        SortChip(label, sortField == field, Modifier.weight(1f)) { sortField = field }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row2.forEach { (field, label) ->
                        SortChip(label, sortField == field, Modifier.weight(1f)) { sortField = field }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SortChip("Oldest / A-Z", sortAscending, Modifier.weight(1f)) { sortAscending = true }
                    SortChip("Newest / Z-A", !sortAscending, Modifier.weight(1f)) { sortAscending = false }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { showViewSortSheet = false }) {
                        Text("Cancel", color = colors.textSecondary)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    TextButton(onClick = { showViewSortSheet = false }) {
                        Text("Done", color = colors.accent, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Video 3-Dot Action Sheet (matching Screenshot #05)
    actionVideo?.let { video ->
        val isFav = favouriteUris.contains(video.uriString)
        ModalBottomSheet(
            onDismissRequest = { actionVideo = null },
            containerColor = colors.surfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = video.displayName,
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
                HorizontalDivider(color = colors.divider)
                ActionSheetItem(
                    icon = if (isFav) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                    label = if (isFav) "Remove from Favourite" else "Favourite"
                ) {
                    onToggleFavourite(video.uriString)
                    actionVideo = null
                }
                ActionSheetItem(Icons.Outlined.PlaylistAdd, "Add To Playlist") {
                    playlistPickerVideo = video
                    actionVideo = null
                }
                ActionSheetItem(Icons.Outlined.SwapHoriz, "File Transfer") {
                    onToolClick("transfer")
                    actionVideo = null
                }
                ActionSheetItem(Icons.Outlined.Lock, "Lock in Private Folder") {
                    onLockPrivate(video.uriString)
                    actionVideo = null
                }
                ActionSheetItem(Icons.Outlined.MusicNote, "Play as Audio") {
                    onPlayVideos(listOf(video), 0)
                    actionVideo = null
                }
                ActionSheetItem(Icons.Outlined.Share, "Share") {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = video.mimeType
                        putExtra(Intent.EXTRA_STREAM, video.uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share video"))
                    actionVideo = null
                }
            }
        }
    }

    // Playlist picker sheet
    playlistPickerVideo?.let { video ->
        ModalBottomSheet(
            onDismissRequest = { playlistPickerVideo = null },
            containerColor = colors.surfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text("Add to Playlist", color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newPlaylistName,
                        onValueChange = { newPlaylistName = it },
                        placeholder = { Text("New playlist name", fontSize = 13.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (newPlaylistName.isNotBlank()) {
                                onCreatePlaylist(newPlaylistName)
                                newPlaylistName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                    ) {
                        Text("Create", color = Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                playlists.forEach { pl ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onAddToPlaylist(pl.id, video.uriString)
                                playlistPickerVideo = null
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.PlaylistAdd, contentDescription = null, tint = colors.accent)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("${pl.name} (${pl.itemUris.size})", color = colors.textPrimary, fontSize = 14.sp)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderDetailScreen(
    folderName: String,
    videos: List<VideoItem>,
    onBack: () -> Unit,
    onPlayVideos: (List<VideoItem>, Int) -> Unit,
    onToggleFavourite: (String) -> Unit
) {
    val colors = LocalBubuColors.current
    val context = LocalContext.current
    var layoutMode by remember { mutableStateOf(LayoutMode.LIST) }
    var actionVideo by remember { mutableStateOf<VideoItem?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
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
                    text = folderName,
                    color = colors.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                IconButton(onClick = {
                    layoutMode = if (layoutMode == LayoutMode.LIST) LayoutMode.GRID else LayoutMode.LIST
                }) {
                    Icon(
                        imageVector = if (layoutMode == LayoutMode.LIST) Icons.Outlined.GridView else Icons.Outlined.ViewList,
                        contentDescription = "Layout",
                        tint = colors.textPrimary
                    )
                }
            }

            if (layoutMode == LayoutMode.LIST) {
                LazyColumn(contentPadding = PaddingValues(bottom = 84.dp)) {
                    items(videos, key = { it.id }) { v ->
                        VideoListRow(
                            video = v,
                            onClick = { onPlayVideos(videos, videos.indexOf(v).coerceAtLeast(0)) },
                            onMoreClick = { actionVideo = v }
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(videos, key = { it.id }) { v ->
                        VideoGridTile(
                            video = v,
                            onClick = { onPlayVideos(videos, videos.indexOf(v).coerceAtLeast(0)) },
                            onMoreClick = { actionVideo = v }
                        )
                    }
                }
            }
        }

        if (videos.isNotEmpty()) {
            FloatingActionButton(
                onClick = { onPlayVideos(videos, 0) },
                containerColor = colors.accent,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp)
                    .size(54.dp)
            ) {
                Icon(Icons.Outlined.PlayArrow, contentDescription = "Play All", modifier = Modifier.size(30.dp))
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
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = video.displayName,
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
                HorizontalDivider(color = colors.divider)
                ActionSheetItem(Icons.Outlined.PlayArrow, "Play") {
                    onPlayVideos(videos, videos.indexOf(video).coerceAtLeast(0))
                    actionVideo = null
                }
                ActionSheetItem(Icons.Outlined.FavoriteBorder, "Favourite") {
                    onToggleFavourite(video.uriString)
                    actionVideo = null
                }
                ActionSheetItem(Icons.Outlined.Share, "Share") {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = video.mimeType
                        putExtra(Intent.EXTRA_STREAM, video.uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share video"))
                    actionVideo = null
                }
            }
        }
    }
}


@Composable
private fun FolderListRow(folder: VideoFolder, onClick: () -> Unit) {
    val colors = LocalBubuColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(58.dp, 46.dp)) {
            Icon(
                imageVector = Icons.Outlined.Folder,
                contentDescription = null,
                tint = if (colors.isDark) Color(0xFF4F5661) else Color(0xFFB0B8C4),
                modifier = Modifier
                    .size(52.dp)
                    .align(Alignment.CenterStart)
            )
            if (folder.newCount > 0) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.TopStart)
                        .clip(CircleShape)
                        .background(MxRedBadge),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = folder.newCount.coerceAtMost(99).toString(),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = folder.name,
                color = colors.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${folder.videoCount} ${if (folder.videoCount == 1) "video" else "videos"}",
                color = colors.textSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun FolderGridTile(folder: VideoFolder, onClick: () -> Unit) {
    val colors = LocalBubuColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(64.dp, 54.dp)) {
            Icon(
                imageVector = Icons.Outlined.Folder,
                contentDescription = null,
                tint = if (colors.isDark) Color(0xFF4F5661) else Color(0xFFB0B8C4),
                modifier = Modifier
                    .size(58.dp)
                    .align(Alignment.Center)
            )
            if (folder.newCount > 0) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(MxRedBadge),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = folder.newCount.coerceAtMost(99).toString(),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Text(
            text = folder.name,
            color = colors.textPrimary,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${folder.videoCount} videos",
            color = colors.textSecondary,
            fontSize = 10.sp
        )
    }
}

@Composable
fun VideoListRow(
    video: VideoItem,
    onClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val colors = LocalBubuColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(104.dp)
                .height(60.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(colors.surfaceElevated)
        ) {
            AsyncImage(
                model = video.uri,
                contentDescription = video.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (video.isNew) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .background(MxRedBadge, RoundedCornerShape(bottomEnd = 4.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text("NEW", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
                    .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(3.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(formatDuration(video.durationMs), color = Color.White, fontSize = 10.sp)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = video.displayName,
                color = colors.textPrimary,
                fontSize = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )
        }
        IconButton(onClick = onMoreClick) {
            Icon(Icons.Outlined.MoreVert, contentDescription = "More", tint = colors.textSecondary)
        }
    }
}

@Composable
private fun VideoGridTile(
    video: VideoItem,
    onClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val colors = LocalBubuColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.surfaceElevated)
        ) {
            AsyncImage(
                model = video.uri,
                contentDescription = video.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (video.isNew) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .background(MxRedBadge, RoundedCornerShape(bottomEnd = 4.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text("NEW", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(5.dp)
                    .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(3.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(formatDuration(video.durationMs), color = Color.White, fontSize = 10.sp)
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = video.displayName,
                color = colors.textPrimary,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onMoreClick, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.MoreVert, contentDescription = "More", tint = colors.textSecondary, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun SortChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalBubuColors.current
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) colors.accent.copy(alpha = 0.18f) else colors.surface)
            .border(
                width = 1.dp,
                color = if (selected) colors.accent else colors.divider,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) colors.accent else colors.textSecondary,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ActionSheetItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val colors = LocalBubuColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(21.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(label, color = colors.textPrimary, fontSize = 14.sp)
    }
}
