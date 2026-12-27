package com.bubuplayer.app.ui.screens.files

import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.DriveFileMove
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.SdStorage
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.VideoFile
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bubuplayer.app.data.files.DetailedStorageBreakdown
import com.bubuplayer.app.data.files.FileCategory
import com.bubuplayer.app.data.files.FileEntry
import com.bubuplayer.app.data.files.FileIconSize
import com.bubuplayer.app.data.files.FileManagerRepository
import com.bubuplayer.app.data.files.FileSortMode
import com.bubuplayer.app.data.files.StorageRoot
import com.bubuplayer.app.data.files.formatDateShort
import com.bubuplayer.app.data.files.hasAllFilesAccess
import com.bubuplayer.app.data.files.openAllFilesAccessSettings
import com.bubuplayer.app.data.model.AudioItem
import com.bubuplayer.app.data.model.LayoutMode
import com.bubuplayer.app.data.model.VideoItem
import com.bubuplayer.app.data.model.formatFileSize
import com.bubuplayer.app.ui.theme.LocalBubuColors
import kotlinx.coroutines.launch
import java.io.File

private enum class FileViewScreen { HOME, BROWSER, CATEGORY, ANALYSIS }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FileManagerScreen(
    repo: FileManagerRepository,
    pinnedPaths: Set<String>,
    onTogglePin: (String) -> Unit,
    onPlayVideos: (List<VideoItem>, Int) -> Unit,
    onPlayAudio: (List<AudioItem>, Int) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = LocalBubuColors.current

    var currentView by rememberSaveable { mutableStateOf(FileViewScreen.HOME) }
    var currentPath by rememberSaveable { mutableStateOf(Environment.getExternalStorageDirectory().absolutePath) }
    var activeCategory by rememberSaveable { mutableStateOf<FileCategory?>(null) }

    var layoutMode by rememberSaveable { mutableStateOf(LayoutMode.LIST) }
    var iconSize by rememberSaveable { mutableStateOf(FileIconSize.MEDIUM) }
    var sortMode by rememberSaveable { mutableStateOf(FileSortMode.NAME) }
    var sortAsc by rememberSaveable { mutableStateOf(true) }
    var showHidden by rememberSaveable { mutableStateOf(false) }

    var roots by remember { mutableStateOf<List<StorageRoot>>(emptyList()) }
    var breakdown by remember { mutableStateOf<DetailedStorageBreakdown?>(null) }
    var recentFiles by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var entries by remember { mutableStateOf<List<FileEntry>>(emptyList()) }

    var searchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var refreshTick by remember { mutableIntStateOf(0) }

    // Scroll position preservation per directory/category so returning from player keeps exact spot!
    val savedListScrolls = remember { mutableStateMapOf<String, Pair<Int, Int>>() }
    val scrollKey = when (currentView) {
        FileViewScreen.BROWSER -> "dir:$currentPath"
        FileViewScreen.CATEGORY -> "cat:${activeCategory?.name}"
        else -> "home"
    }
    val listState = remember(scrollKey) {
        val (idx, off) = savedListScrolls[scrollKey] ?: (0 to 0)
        LazyListState(idx, off)
    }
    val gridState = remember(scrollKey) {
        val (idx, off) = savedListScrolls[scrollKey] ?: (0 to 0)
        LazyGridState(idx, off)
    }
    fun saveScroll() {
        savedListScrolls[scrollKey] = if (layoutMode == LayoutMode.LIST) {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        } else {
            gridState.firstVisibleItemIndex to gridState.firstVisibleItemScrollOffset
        }
    }

    // Multi-select & clipboard (Copy / Move)
    var selectedPaths by remember { mutableStateOf<Set<String>>(emptySet()) }
    val inSelectionMode = selectedPaths.isNotEmpty()
    var clipboardPaths by remember { mutableStateOf<List<String>>(emptyList()) }
    var clipboardIsMove by remember { mutableStateOf(false) }

    // Dialogs & sheets
    var showMenu by remember { mutableStateOf(false) }
    var showViewDialog by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf<Boolean?>(null) } // true=folder, false=file
    var createInput by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<FileEntry?>(null) }
    var renameInput by remember { mutableStateOf("") }
    var deleteTargets by remember { mutableStateOf<List<String>>(emptyList()) }
    var infoEntry by remember { mutableStateOf<FileEntry?>(null) }
    var actionEntry by remember { mutableStateOf<FileEntry?>(null) }

    // In-app fullscreen Image Gallery viewer
    var galleryImages by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var galleryIndex by remember { mutableIntStateOf(0) }

    val allFilesGranted = hasAllFilesAccess()

    LaunchedEffect(refreshTick, allFilesGranted) {
        roots = repo.getStorageRoots()
        recentFiles = repo.getRecentFiles(12)
        if (currentView == FileViewScreen.ANALYSIS || breakdown == null) {
            breakdown = repo.getDetailedStorageBreakdown()
        }
    }

    LaunchedEffect(currentView, currentPath, activeCategory, showHidden, sortMode, sortAsc, pinnedPaths, searchQuery, refreshTick) {
        entries = when (currentView) {
            FileViewScreen.BROWSER -> {
                if (searchActive && searchQuery.isNotBlank()) {
                    repo.searchDirectory(currentPath, searchQuery, showHidden)
                } else {
                    repo.listDirectory(currentPath, showHidden, sortMode, sortAsc, pinnedPaths)
                }
            }
            FileViewScreen.CATEGORY -> {
                val list = activeCategory?.let { repo.loadCategoryFiles(it) } ?: emptyList()
                val filtered = if (searchQuery.isBlank()) list else list.filter { it.name.contains(searchQuery, true) }
                when (sortMode) {
                    FileSortMode.NAME -> if (sortAsc) filtered.sortedBy { it.name.lowercase() } else filtered.sortedByDescending { it.name.lowercase() }
                    FileSortMode.DATE -> if (sortAsc) filtered.sortedBy { it.lastModifiedMs } else filtered.sortedByDescending { it.lastModifiedMs }
                    FileSortMode.SIZE -> if (sortAsc) filtered.sortedBy { it.sizeBytes } else filtered.sortedByDescending { it.sizeBytes }
                    FileSortMode.TYPE -> if (sortAsc) filtered.sortedBy { it.extension } else filtered.sortedByDescending { it.extension }
                }
            }
            FileViewScreen.ANALYSIS -> {
                breakdown = repo.getDetailedStorageBreakdown()
                emptyList()
            }
            FileViewScreen.HOME -> emptyList()
        }
    }

    fun openEntry(entry: FileEntry) {
        saveScroll()
        when {
            entry.isDirectory -> {
                currentPath = entry.path
                currentView = FileViewScreen.BROWSER
                selectedPaths = emptySet()
            }
            entry.isVideo -> {
                val siblings = entries.filter { it.isVideo }
                val list = siblings.mapIndexed { i, f ->
                    VideoItem(
                        id = i.toLong() + f.path.hashCode().toLong(),
                        title = f.name.substringBeforeLast('.'),
                        displayName = f.name,
                        path = f.path,
                        uriString = Uri.fromFile(f.file).toString(),
                        folderName = f.file.parentFile?.name ?: "Files",
                        bucketId = f.file.parent ?: "",
                        durationMs = 0L,
                        sizeBytes = f.sizeBytes,
                        dateAddedSec = f.lastModifiedMs / 1000L
                    )
                }
                val idx = siblings.indexOfFirst { it.path == entry.path }.coerceAtLeast(0)
                if (list.isNotEmpty()) onPlayVideos(list, idx)
            }
            entry.isAudio -> {
                val siblings = entries.filter { it.isAudio }
                val list = siblings.mapIndexed { i, f ->
                    AudioItem(
                        id = i.toLong() + f.path.hashCode().toLong(),
                        title = f.name.substringBeforeLast('.'),
                        artist = f.file.parentFile?.name ?: "Audio",
                        album = "Files",
                        folderName = f.file.parentFile?.name ?: "Files",
                        path = f.path,
                        uriString = Uri.fromFile(f.file).toString(),
                        albumArtUri = null,
                        durationMs = 0L,
                        sizeBytes = f.sizeBytes,
                        dateAddedSec = f.lastModifiedMs / 1000L
                    )
                }
                val idx = siblings.indexOfFirst { it.path == entry.path }.coerceAtLeast(0)
                if (list.isNotEmpty()) onPlayAudio(list, idx)
            }
            entry.isImage -> {
                val siblings = entries.filter { it.isImage }.ifEmpty { listOf(entry) }
                galleryIndex = siblings.indexOfFirst { it.path == entry.path }.coerceAtLeast(0)
                galleryImages = siblings
            }
            else -> repo.openExternalFile(entry.file)
        }
    }

    // Back handling: close gallery -> clear selection -> go up directory -> return HOME
    BackHandler(enabled = galleryImages.isNotEmpty() || inSelectionMode || currentView != FileViewScreen.HOME) {
        when {
            galleryImages.isNotEmpty() -> galleryImages = emptyList()
            inSelectionMode -> selectedPaths = emptySet()
            searchActive -> {
                searchActive = false
                searchQuery = ""
            }
            currentView == FileViewScreen.BROWSER -> {
                val internalRoot = Environment.getExternalStorageDirectory().absolutePath
                val isRoot = roots.any { it.path == currentPath } || currentPath == internalRoot
                if (isRoot) {
                    currentView = FileViewScreen.HOME
                } else {
                    saveScroll()
                    currentPath = File(currentPath).parent ?: internalRoot
                }
            }
            else -> currentView = FileViewScreen.HOME
        }
    }

    // Fullscreen Image Gallery Viewer
    if (galleryImages.isNotEmpty()) {
        ImageGalleryViewer(
            images = galleryImages,
            initialIndex = galleryIndex,
            onShare = { repo.shareFiles(listOf(it.path)) },
            onDelete = { deleteTargets = listOf(it.path); galleryImages = emptyList() },
            onClose = { galleryImages = emptyList() }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            if (inSelectionMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surfaceElevated)
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedPaths = emptySet() }) {
                        Icon(Icons.Outlined.Close, contentDescription = "Cancel", tint = colors.textPrimary)
                    }
                    Text(
                        "${selectedPaths.size} selected",
                        color = colors.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        selectedPaths = if (selectedPaths.size == entries.size) emptySet()
                        else entries.map { it.path }.toSet()
                    }) {
                        Icon(Icons.Outlined.SelectAll, contentDescription = "Select All", tint = colors.accent)
                    }
                }
            } else if (searchActive) {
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
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.surfaceElevated)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (searchQuery.isEmpty()) {
                                Text("Search files...", color = colors.textSecondary, fontSize = 13.sp)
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
                            IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(22.dp)) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear", tint = colors.textSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = if (currentView == FileViewScreen.HOME) 16.dp else 4.dp, end = 4.dp, top = 12.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentView != FileViewScreen.HOME) {
                        IconButton(onClick = {
                            if (currentView == FileViewScreen.BROWSER) {
                                val isRoot = roots.any { it.path == currentPath }
                                if (isRoot) currentView = FileViewScreen.HOME
                                else {
                                    saveScroll()
                                    currentPath = File(currentPath).parent ?: currentPath
                                }
                            } else {
                                currentView = FileViewScreen.HOME
                            }
                        }) {
                            Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                        }
                    }
                    Text(
                        text = when (currentView) {
                            FileViewScreen.HOME -> "Files"
                            FileViewScreen.BROWSER -> roots.firstOrNull { it.path == currentPath }?.name ?: File(currentPath).name
                            FileViewScreen.CATEGORY -> activeCategory?.label ?: "Category"
                            FileViewScreen.ANALYSIS -> "Storage Analysis"
                        },
                        color = colors.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (currentView != FileViewScreen.ANALYSIS) {
                        IconButton(onClick = {
                            if (currentView == FileViewScreen.HOME) {
                                currentView = FileViewScreen.BROWSER
                            }
                            searchActive = true
                        }) {
                            Icon(Icons.Outlined.Search, contentDescription = "Search", tint = colors.textPrimary)
                        }
                    }
                    if (currentView == FileViewScreen.BROWSER || currentView == FileViewScreen.CATEGORY) {
                        IconButton(onClick = { showViewDialog = true }) {
                            Icon(
                                imageVector = if (layoutMode == LayoutMode.LIST) Icons.Outlined.ViewList else Icons.Outlined.GridView,
                                contentDescription = "View",
                                tint = colors.textPrimary
                            )
                        }
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(Icons.Outlined.MoreVert, contentDescription = "Menu", tint = colors.textPrimary)
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                containerColor = colors.surfaceElevated
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Select", color = colors.textPrimary) },
                                    onClick = {
                                        showMenu = false
                                        if (entries.isNotEmpty()) selectedPaths = setOf(entries.first().path)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Refresh", color = colors.textPrimary) },
                                    onClick = { showMenu = false; refreshTick++ }
                                )
                                DropdownMenuItem(
                                    text = { Text("Sort by", color = colors.textPrimary) },
                                    onClick = { showMenu = false; showSortDialog = true }
                                )
                                if (currentView == FileViewScreen.BROWSER) {
                                    DropdownMenuItem(
                                        text = { Text("Create folder", color = colors.textPrimary) },
                                        onClick = { showMenu = false; createInput = ""; showCreateDialog = true }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Create file", color = colors.textPrimary) },
                                        onClick = { showMenu = false; createInput = ""; showCreateDialog = false }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("Show hidden files", color = colors.textPrimary)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Checkbox(checked = showHidden, onCheckedChange = null)
                                            }
                                        },
                                        onClick = { showMenu = false; showHidden = !showHidden }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // All-files access banner on Android 11+ if not yet granted
            if (!allFilesGranted) {
                Surface(
                    color = colors.accent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .clickable { openAllFilesAccessSettings(context) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Storage, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Tap to grant All Files Access for Move, Copy, Rename & Delete",
                            color = colors.textPrimary,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = colors.accent)
                    }
                }
            }

            when (currentView) {
                FileViewScreen.HOME -> {
                    FileHomeDashboard(
                        roots = roots,
                        breakdown = breakdown,
                        recentFiles = recentFiles,
                        onOpenRoot = { root ->
                            currentPath = root.path
                            currentView = FileViewScreen.BROWSER
                        },
                        onOpenAnalysis = { currentView = FileViewScreen.ANALYSIS },
                        onOpenCategory = { cat ->
                            activeCategory = cat
                            currentView = FileViewScreen.CATEGORY
                        },
                        onOpenRecent = { openEntry(it) }
                    )
                }

                FileViewScreen.ANALYSIS -> {
                    StorageAnalysisView(
                        breakdown = breakdown,
                        onOpenCategory = { cat ->
                            activeCategory = cat
                            currentView = FileViewScreen.CATEGORY
                        }
                    )
                }

                FileViewScreen.BROWSER, FileViewScreen.CATEGORY -> {
                    // Breadcrumbs for browser
                    if (currentView == FileViewScreen.BROWSER) {
                        val rootObj = roots.firstOrNull { currentPath.startsWith(it.path) } ?: roots.firstOrNull()
                        val rootPath = rootObj?.path ?: ""
                        val rel = currentPath.removePrefix(rootPath).trim('/')
                        val segments = if (rel.isEmpty()) emptyList() else rel.split('/')
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.Home,
                                contentDescription = "Home",
                                tint = colors.textSecondary,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { currentView = FileViewScreen.HOME }
                            )
                            Text("  ›  ", color = colors.textTertiary, fontSize = 13.sp)
                            Text(
                                rootObj?.name ?: "Internal storage",
                                color = if (segments.isEmpty()) colors.accent else colors.textSecondary,
                                fontSize = 13.sp,
                                fontWeight = if (segments.isEmpty()) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.clickable {
                                    if (rootPath.isNotEmpty()) currentPath = rootPath
                                }
                            )
                            var built = rootPath
                            segments.forEachIndexed { idx, seg ->
                                built = "$built/$seg"
                                val targetPath = built
                                Text("  ›  ", color = colors.textTertiary, fontSize = 13.sp)
                                Text(
                                    seg,
                                    color = if (idx == segments.lastIndex) colors.accent else colors.textSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = if (idx == segments.lastIndex) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.clickable { currentPath = targetPath }
                                )
                            }
                        }
                    }

                    if (entries.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No files here", color = colors.textSecondary, fontSize = 14.sp)
                        }
                    } else if (layoutMode == LayoutMode.LIST) {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(bottom = 86.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(entries, key = { it.path }) { entry ->
                                val selected = selectedPaths.contains(entry.path)
                                val pinned = pinnedPaths.contains(entry.path)
                                FileListItemRow(
                                    entry = entry,
                                    iconSize = iconSize,
                                    isSelected = selected,
                                    isPinned = pinned,
                                    selectionMode = inSelectionMode,
                                    onClick = {
                                        if (inSelectionMode) {
                                            selectedPaths = if (selected) selectedPaths - entry.path else selectedPaths + entry.path
                                        } else openEntry(entry)
                                    },
                                    onLongClick = {
                                        selectedPaths = if (selected) selectedPaths - entry.path else selectedPaths + entry.path
                                    },
                                    onMoreClick = { actionEntry = entry }
                                )
                            }
                        }
                    } else {
                        val cols = when (iconSize) {
                            FileIconSize.SMALL -> 4
                            FileIconSize.MEDIUM -> 3
                            FileIconSize.LARGE -> 2
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(cols),
                            state = gridState,
                            contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 86.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(entries, key = { it.path }) { entry ->
                                val selected = selectedPaths.contains(entry.path)
                                val pinned = pinnedPaths.contains(entry.path)
                                FileGridItemTile(
                                    entry = entry,
                                    isSelected = selected,
                                    isPinned = pinned,
                                    selectionMode = inSelectionMode,
                                    onClick = {
                                        if (inSelectionMode) {
                                            selectedPaths = if (selected) selectedPaths - entry.path else selectedPaths + entry.path
                                        } else openEntry(entry)
                                    },
                                    onLongClick = {
                                        selectedPaths = if (selected) selectedPaths - entry.path else selectedPaths + entry.path
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Multi-Select Action Bar
        if (inSelectionMode) {
            Surface(
                color = colors.surfaceElevated,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    BottomActionIcon(Icons.Outlined.ContentCopy, "Copy") {
                        clipboardPaths = selectedPaths.toList()
                        clipboardIsMove = false
                        selectedPaths = emptySet()
                        Toast.makeText(context, "Copied ${clipboardPaths.size} item(s). Open folder & tap Paste.", Toast.LENGTH_SHORT).show()
                    }
                    BottomActionIcon(Icons.Outlined.DriveFileMove, "Move") {
                        clipboardPaths = selectedPaths.toList()
                        clipboardIsMove = true
                        selectedPaths = emptySet()
                        Toast.makeText(context, "Ready to move ${clipboardPaths.size} item(s). Open folder & tap Paste.", Toast.LENGTH_SHORT).show()
                    }
                    if (selectedPaths.size == 1) {
                        BottomActionIcon(Icons.Outlined.DriveFileRenameOutline, "Rename") {
                            val target = entries.firstOrNull { it.path == selectedPaths.first() }
                            if (target != null) {
                                renameTarget = target
                                renameInput = target.name
                            }
                        }
                    }
                    BottomActionIcon(Icons.Outlined.Share, "Share") {
                        repo.shareFiles(selectedPaths.toList())
                        selectedPaths = emptySet()
                    }
                    BottomActionIcon(Icons.Outlined.Delete, "Delete") {
                        deleteTargets = selectedPaths.toList()
                    }
                }
            }
        } else if (clipboardPaths.isNotEmpty() && currentView == FileViewScreen.BROWSER) {
            // Paste / Cancel Floating Bar
            Surface(
                color = colors.accent,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${if (clipboardIsMove) "Move" else "Copy"} ${clipboardPaths.size} item(s) here",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { clipboardPaths = emptyList() }) {
                        Text("Cancel", color = Color.White.copy(alpha = 0.85f))
                    }
                    Button(
                        onClick = {
                            val targets = clipboardPaths
                            val isMove = clipboardIsMove
                            clipboardPaths = emptyList()
                            scope.launch {
                                val done = repo.copyOrMovePaths(targets, currentPath, isMove)
                                Toast.makeText(context, "${if (isMove) "Moved" else "Copied"} $done item(s)", Toast.LENGTH_SHORT).show()
                                refreshTick++
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = colors.accent)
                    ) {
                        Icon(Icons.Outlined.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Paste")
                    }
                }
            }
        }
    }

    // View Settings Dialog (List/Grid + Small/Medium/Large icons matching reference screenshot)
    if (showViewDialog) {
        AlertDialog(
            onDismissRequest = { showViewDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("View", color = colors.textPrimary) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { layoutMode = LayoutMode.LIST }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = layoutMode == LayoutMode.LIST, onClick = { layoutMode = LayoutMode.LIST })
                        Icon(Icons.Outlined.ViewList, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("List", color = colors.textPrimary)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { layoutMode = LayoutMode.GRID }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = layoutMode == LayoutMode.GRID, onClick = { layoutMode = LayoutMode.GRID })
                        Icon(Icons.Outlined.GridView, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Grid", color = colors.textPrimary)
                    }
                    HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 8.dp))
                    Text("Icon Size", color = colors.textSecondary, fontSize = 12.sp)
                    FileIconSize.entries.forEach { sz ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { iconSize = sz }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = iconSize == sz, onClick = { iconSize = sz })
                            Text("${sz.label} icon", color = colors.textPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showViewDialog = false }) { Text("OK", color = colors.accent) }
            }
        )
    }

    // Sort Dialog
    if (showSortDialog) {
        AlertDialog(
            onDismissRequest = { showSortDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Sort by", color = colors.textPrimary) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    FileSortMode.entries.forEach { m ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { sortMode = m }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = sortMode == m, onClick = { sortMode = m })
                            Text(m.label, color = colors.textPrimary)
                        }
                    }
                    HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { sortAsc = true }, modifier = Modifier.weight(1f)) {
                            Text("Ascending", color = if (sortAsc) colors.accent else colors.textSecondary, fontSize = 12.sp)
                        }
                        OutlinedButton(onClick = { sortAsc = false }, modifier = Modifier.weight(1f)) {
                            Text("Descending", color = if (!sortAsc) colors.accent else colors.textSecondary, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showSortDialog = false }) { Text("Done", color = colors.accent) } }
        )
    }

    // Create Folder / File Dialog
    showCreateDialog?.let { isFolder ->
        AlertDialog(
            onDismissRequest = { showCreateDialog = null },
            containerColor = colors.surfaceElevated,
            title = { Text(if (isFolder) "Create Folder" else "Create File", color = colors.textPrimary) },
            text = {
                OutlinedTextField(
                    value = createInput,
                    onValueChange = { createInput = it },
                    placeholder = { Text(if (isFolder) "Folder name" else "file.txt") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (createInput.isNotBlank()) {
                        scope.launch {
                            val ok = if (isFolder) repo.createFolder(currentPath, createInput) else repo.createFile(currentPath, createInput)
                            if (ok) refreshTick++ else Toast.makeText(context, "Could not create", Toast.LENGTH_SHORT).show()
                        }
                    }
                    showCreateDialog = null
                }) { Text("Create", color = colors.accent) }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = null }) { Text("Cancel", color = colors.textSecondary) } }
        )
    }

    // Rename Dialog
    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = colors.surfaceElevated,
            title = { Text("Rename", color = colors.textPrimary) },
            text = {
                OutlinedTextField(value = renameInput, onValueChange = { renameInput = it }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    if (renameInput.isNotBlank()) {
                        scope.launch {
                            val ok = repo.rename(target.path, renameInput)
                            if (ok) {
                                selectedPaths = emptySet()
                                refreshTick++
                            } else Toast.makeText(context, "Rename failed", Toast.LENGTH_SHORT).show()
                        }
                    }
                    renameTarget = null
                }) { Text("Rename", color = colors.accent) }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancel", color = colors.textSecondary) } }
        )
    }

    // Delete Confirmation Dialog
    if (deleteTargets.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { deleteTargets = emptyList() },
            containerColor = colors.surfaceElevated,
            title = { Text("Delete ${deleteTargets.size} item(s)?", color = colors.textPrimary) },
            text = { Text("This action cannot be undone.", color = colors.textSecondary, fontSize = 13.sp) },
            confirmButton = {
                TextButton(onClick = {
                    val targets = deleteTargets
                    deleteTargets = emptyList()
                    selectedPaths = emptySet()
                    scope.launch {
                        val del = repo.deletePaths(targets)
                        Toast.makeText(context, "Deleted $del item(s)", Toast.LENGTH_SHORT).show()
                        refreshTick++
                    }
                }) { Text("Delete", color = Color(0xFFE5493A), fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { deleteTargets = emptyList() }) { Text("Cancel", color = colors.textSecondary) } }
        )
    }

    // File Info Dialog
    infoEntry?.let { e ->
        AlertDialog(
            onDismissRequest = { infoEntry = null },
            containerColor = colors.surfaceElevated,
            title = { Text("Properties", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Name: ${e.name}", color = colors.textPrimary, fontSize = 13.sp)
                    Text("Type: ${if (e.isDirectory) "Folder" else e.extension.uppercase().ifBlank { "File" }}", color = colors.textSecondary, fontSize = 13.sp)
                    if (!e.isDirectory) Text("Size: ${formatFileSize(e.sizeBytes)}", color = colors.textSecondary, fontSize = 13.sp)
                    else Text("Items: ${e.childCount}", color = colors.textSecondary, fontSize = 13.sp)
                    Text("Modified: ${formatDateShort(e.lastModifiedMs)}", color = colors.textSecondary, fontSize = 13.sp)
                    Text("Path: ${e.path}", color = colors.textTertiary, fontSize = 11.sp)
                }
            },
            confirmButton = { TextButton(onClick = { infoEntry = null }) { Text("Close", color = colors.accent) } }
        )
    }

    // Single-Item Action Sheet
    actionEntry?.let { e ->
        val pinned = pinnedPaths.contains(e.path)
        ModalBottomSheet(onDismissRequest = { actionEntry = null }, containerColor = colors.surfaceElevated) {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
                Text(
                    e.name,
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
                HorizontalDivider(color = colors.divider)
                if (e.isDirectory) {
                    SheetRow(Icons.Outlined.PushPin, if (pinned) "Unpin folder" else "Pin folder") {
                        onTogglePin(e.path); actionEntry = null
                    }
                }
                SheetRow(Icons.Outlined.DriveFileRenameOutline, "Rename") {
                    renameTarget = e; renameInput = e.name; actionEntry = null
                }
                SheetRow(Icons.Outlined.ContentCopy, "Copy") {
                    clipboardPaths = listOf(e.path); clipboardIsMove = false; actionEntry = null
                }
                SheetRow(Icons.Outlined.DriveFileMove, "Move") {
                    clipboardPaths = listOf(e.path); clipboardIsMove = true; actionEntry = null
                }
                if (!e.isDirectory) {
                    SheetRow(Icons.Outlined.Share, "Share") {
                        repo.shareFiles(listOf(e.path)); actionEntry = null
                    }
                }
                SheetRow(Icons.Outlined.Info, "Properties") {
                    infoEntry = e; actionEntry = null
                }
                SheetRow(Icons.Outlined.Delete, "Delete") {
                    deleteTargets = listOf(e.path); actionEntry = null
                }
            }
        }
    }
}

@Composable
private fun FileHomeDashboard(
    roots: List<StorageRoot>,
    breakdown: DetailedStorageBreakdown?,
    recentFiles: List<FileEntry>,
    onOpenRoot: (StorageRoot) -> Unit,
    onOpenAnalysis: () -> Unit,
    onOpenCategory: (FileCategory) -> Unit,
    onOpenRecent: (FileEntry) -> Unit
) {
    val colors = LocalBubuColors.current
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(roots) { root ->
            Surface(
                color = colors.surfaceElevated,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenRoot(root) }
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (root.isInternal) Icons.Outlined.Storage else Icons.Outlined.SdStorage,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(root.name, color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${root.usedPercent}%",
                                color = colors.textSecondary,
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .background(colors.background, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { root.usedPercent / 100f },
                            color = colors.accent,
                            trackColor = colors.divider,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "${formatFileSize(root.usedBytes)} / ${formatFileSize(root.totalBytes)}",
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Category Grid (matching reference screenshot)
        item {
            val cats = listOf(
                Triple(Icons.Outlined.PieChart, "Analysis", Color(0xFF26A69A)),
                Triple(Icons.Outlined.Download, "Downloads", Color(0xFF4285F4)),
                Triple(Icons.Outlined.VideoFile, "Videos", Color(0xFF2D8CFF)),
                Triple(Icons.Outlined.AudioFile, "Audio", Color(0xFFFFB300)),
                Triple(Icons.Outlined.Image, "Images", Color(0xFFE91E63)),
                Triple(Icons.Outlined.Description, "Documents", Color(0xFFFFA000)),
                Triple(Icons.Outlined.Android, "APKs", Color(0xFF4CAF50)),
                Triple(Icons.Outlined.Storage, "Large Files", Color(0xFF7E57C2))
            )
            val sizes = listOf(
                breakdown?.let { "${((it.usedBytes * 100L) / it.totalBytes.coerceAtLeast(1L))}%" } ?: "",
                breakdown?.let { formatFileSize(it.downloadBytes) } ?: "",
                breakdown?.let { formatFileSize(it.videoBytes) } ?: "",
                breakdown?.let { formatFileSize(it.audioBytes) } ?: "",
                breakdown?.let { formatFileSize(it.imageBytes) } ?: "",
                breakdown?.let { formatFileSize(it.documentBytes) } ?: "",
                breakdown?.let { formatFileSize(it.apkBytes) } ?: "",
                "> 20 MB"
            )

            Surface(
                color = colors.surfaceElevated,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 14.dp)) {
                    for (r in 0..1) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (c in 0..3) {
                                val idx = r * 4 + c
                                val (icon, label, tint) = cats[idx]
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            when (idx) {
                                                0 -> onOpenAnalysis()
                                                1 -> onOpenCategory(FileCategory.DOWNLOADS)
                                                2 -> onOpenCategory(FileCategory.VIDEOS)
                                                3 -> onOpenCategory(FileCategory.AUDIO)
                                                4 -> onOpenCategory(FileCategory.IMAGES)
                                                5 -> onOpenCategory(FileCategory.DOCUMENTS)
                                                6 -> onOpenCategory(FileCategory.APKS)
                                                7 -> onOpenCategory(FileCategory.LARGE_FILES)
                                            }
                                        }
                                        .padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(28.dp))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(label, color = colors.textPrimary, fontSize = 11.sp, maxLines = 1)
                                    Text(sizes[idx], color = colors.textTertiary, fontSize = 10.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // NEW FILES preview strip
        if (recentFiles.isNotEmpty()) {
            item {
                Text("NEW FILES", color = colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    recentFiles.forEach { file ->
                        Column(
                            modifier = Modifier
                                .width(84.dp)
                                .clickable { onOpenRecent(file) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.surfaceElevated)
                            ) {
                                AsyncImage(
                                    model = file.file,
                                    contentDescription = file.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(file.name, color = colors.textSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun StorageAnalysisView(
    breakdown: DetailedStorageBreakdown?,
    onOpenCategory: (FileCategory) -> Unit
) {
    val colors = LocalBubuColors.current
    if (breakdown == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Analyzing storage...", color = colors.textSecondary)
        }
        return
    }
    val total = breakdown.totalBytes.coerceAtLeast(1L).toFloat()
    val rows = listOf(
        Triple("Videos", breakdown.videoBytes, Color(0xFF2D8CFF)) to FileCategory.VIDEOS,
        Triple("Images", breakdown.imageBytes, Color(0xFFE91E63)) to FileCategory.IMAGES,
        Triple("Audio", breakdown.audioBytes, Color(0xFFFFB300)) to FileCategory.AUDIO,
        Triple("Documents", breakdown.documentBytes, Color(0xFF26A69A)) to FileCategory.DOCUMENTS,
        Triple("APKs", breakdown.apkBytes, Color(0xFF4CAF50)) to FileCategory.APKS,
        Triple("System / Other", breakdown.otherBytes, Color(0xFF607D8B)) to null
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(color = colors.surfaceElevated, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    "${formatFileSize(breakdown.usedBytes)} used of ${formatFileSize(breakdown.totalBytes)}",
                    color = colors.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(14.dp))
                // Visual segmented bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.divider)
                ) {
                    rows.forEach { (triple, _) ->
                        val frac = (triple.second / total).coerceAtLeast(0f)
                        if (frac > 0.005f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .weight(frac)
                                    .background(triple.third)
                            )
                        }
                    }
                    val freeFrac = ((breakdown.totalBytes - breakdown.usedBytes).coerceAtLeast(0L) / total)
                    if (freeFrac > 0.005f) Spacer(modifier = Modifier.weight(freeFrac))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Free: ${formatFileSize((breakdown.totalBytes - breakdown.usedBytes).coerceAtLeast(0L))}",
                    color = colors.textSecondary,
                    fontSize = 12.sp
                )
            }
        }

        Surface(color = colors.surfaceElevated, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                rows.forEach { (triple, cat) ->
                    val (label, bytes, tint) = triple
                    val pct = ((bytes * 100f) / total)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = cat != null) { cat?.let(onOpenCategory) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(tint))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(label, color = colors.textPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text("${formatFileSize(bytes)} (${String.format("%.1f", pct)}%)", color = colors.textSecondary, fontSize = 12.sp)
                        if (cat != null) {
                            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = colors.textTertiary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        Button(
            onClick = { onOpenCategory(FileCategory.LARGE_FILES) },
            colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Inspect Large Files (> 20 MB)", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileListItemRow(
    entry: FileEntry,
    iconSize: FileIconSize,
    isSelected: Boolean,
    isPinned: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val colors = LocalBubuColors.current
    val thumbDp = when (iconSize) {
        FileIconSize.SMALL -> 36.dp
        FileIconSize.MEDIUM -> 48.dp
        FileIconSize.LARGE -> 60.dp
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isSelected) colors.accent.copy(alpha = 0.16f) else Color.Transparent)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(thumbDp)) {
            FileThumbnail(entry, Modifier.fillMaxSize())
            if (isPinned) {
                Icon(
                    Icons.Outlined.PushPin,
                    contentDescription = "Pinned",
                    tint = colors.accent,
                    modifier = Modifier
                        .size(14.dp)
                        .align(Alignment.TopStart)
                        .background(colors.background.copy(alpha = 0.8f), CircleShape)
                        .padding(1.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(entry.name, color = colors.textPrimary, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(2.dp))
            val meta = if (entry.isDirectory) "${formatDateShort(entry.lastModifiedMs)} • ${entry.childCount} items"
            else "${formatDateShort(entry.lastModifiedMs)} • ${formatFileSize(entry.sizeBytes)}"
            Text(meta, color = colors.textSecondary, fontSize = 11.sp)
        }
        if (selectionMode) {
            Icon(
                imageVector = if (isSelected) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (isSelected) colors.accent else colors.textSecondary,
                modifier = Modifier.padding(end = 10.dp).size(22.dp)
            )
        } else {
            IconButton(onClick = onMoreClick) {
                Icon(Icons.Outlined.MoreVert, contentDescription = "More", tint = colors.textSecondary)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileGridItemTile(
    entry: FileEntry,
    isSelected: Boolean,
    isPinned: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val colors = LocalBubuColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) colors.accent.copy(alpha = 0.22f) else colors.surfaceElevated)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp))
        ) {
            FileThumbnail(entry, Modifier.fillMaxSize())
            if (isPinned) {
                Icon(
                    Icons.Outlined.PushPin,
                    contentDescription = "Pinned",
                    tint = colors.accent,
                    modifier = Modifier.size(16.dp).align(Alignment.TopStart)
                )
            }
            if (selectionMode) {
                Icon(
                    imageVector = if (isSelected) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (isSelected) colors.accent else Color.White,
                    modifier = Modifier.size(20.dp).align(Alignment.TopEnd)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(entry.name, color = colors.textPrimary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    }
}

@Composable
private fun FileThumbnail(entry: FileEntry, modifier: Modifier) {
    val colors = LocalBubuColors.current
    when {
        entry.isDirectory -> {
            Box(
                modifier = modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Folder, contentDescription = null, tint = colors.accent, modifier = Modifier.fillMaxSize(0.68f))
            }
        }
        entry.isImage || entry.isVideo -> {
            AsyncImage(
                model = entry.file,
                contentDescription = entry.name,
                contentScale = ContentScale.Crop,
                modifier = modifier.clip(RoundedCornerShape(8.dp)).background(colors.surface)
            )
        }
        entry.isAudio -> IconBox(Icons.Outlined.MusicNote, Color(0xFFFFB300), modifier)
        entry.isApk -> IconBox(Icons.Outlined.Android, Color(0xFF4CAF50), modifier)
        entry.isArchive -> IconBox(Icons.Outlined.Archive, Color(0xFFFF9800), modifier)
        entry.isDocument -> IconBox(Icons.Outlined.Description, Color(0xFF42A5F5), modifier)
        else -> IconBox(Icons.Outlined.InsertDriveFile, colors.textSecondary, modifier)
    }
}

@Composable
private fun IconBox(icon: ImageVector, tint: Color, modifier: Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(tint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.fillMaxSize(0.55f))
    }
}

@Composable
private fun BottomActionIcon(icon: ImageVector, label: String, onClick: () -> Unit) {
    val colors = LocalBubuColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }.padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = colors.textPrimary, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, color = colors.textSecondary, fontSize = 10.sp)
    }
}

@Composable
private fun SheetRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    val colors = LocalBubuColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(label, color = colors.textPrimary, fontSize = 14.sp)
    }
}

@Composable
private fun ImageGalleryViewer(
    images: List<FileEntry>,
    initialIndex: Int,
    onShare: (FileEntry) -> Unit,
    onDelete: (FileEntry) -> Unit,
    onClose: () -> Unit
) {
    var index by remember { mutableIntStateOf(initialIndex.coerceIn(0, (images.size - 1).coerceAtLeast(0))) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    val current = images.getOrNull(index) ?: return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AsyncImage(
            model = current.file,
            contentDescription = current.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(index) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 4f)
                        if (scale > 1f) {
                            offsetX += pan.x
                            offsetY += pan.y
                        } else {
                            offsetX = 0f
                            offsetY = 0f
                        }
                    }
                }
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offsetX,
                    translationY = offsetY
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Color.White) }
            Column(modifier = Modifier.weight(1f)) {
                Text(current.name, color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${index + 1} / ${images.size} • ${formatFileSize(current.sizeBytes)}", color = Color(0xFFB0B8C4), fontSize = 11.sp)
            }
            IconButton(onClick = { onShare(current) }) { Icon(Icons.Outlined.Share, contentDescription = "Share", tint = Color.White) }
            IconButton(onClick = { onDelete(current) }) { Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = Color(0xFFE5493A)) }
        }

        if (images.size > 1) {
            if (index > 0) {
                IconButton(
                    onClick = { index--; scale = 1f; offsetX = 0f; offsetY = 0f },
                    modifier = Modifier.align(Alignment.CenterStart).padding(8.dp).background(Color.Black.copy(0.5f), CircleShape)
                ) { Icon(Icons.Outlined.KeyboardArrowLeft, contentDescription = "Prev", tint = Color.White) }
            }
            if (index < images.lastIndex) {
                IconButton(
                    onClick = { index++; scale = 1f; offsetX = 0f; offsetY = 0f },
                    modifier = Modifier.align(Alignment.CenterEnd).padding(8.dp).background(Color.Black.copy(0.5f), CircleShape)
                ) { Icon(Icons.Outlined.KeyboardArrowRight, contentDescription = "Next", tint = Color.White) }
            }
        }
    }
}
