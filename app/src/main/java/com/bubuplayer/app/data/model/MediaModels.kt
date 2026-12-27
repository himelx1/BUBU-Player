package com.bubuplayer.app.data.model

import android.net.Uri

data class VideoItem(
    val id: Long,
    val title: String,
    val displayName: String,
    val path: String,
    val uriString: String,
    val folderName: String,
    val bucketId: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val dateAddedSec: Long,
    val width: Int = 0,
    val height: Int = 0,
    val mimeType: String = "video/*"
) {
    val uri: Uri get() = Uri.parse(uriString)
    val isNew: Boolean
        get() = (System.currentTimeMillis() / 1000L - dateAddedSec) < 7 * 24 * 3600L
    val resolutionLabel: String
        get() = if (width > 0 && height > 0) "${width}x${height}" else "HD"
}

data class VideoFolder(
    val bucketId: String,
    val name: String,
    val videoCount: Int,
    val newCount: Int,
    val totalSizeBytes: Long,
    val previewUri: String?,
    val latestDateSec: Long
)

data class AudioItem(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val folderName: String,
    val path: String,
    val uriString: String,
    val albumArtUri: String?,
    val durationMs: Long,
    val sizeBytes: Long,
    val dateAddedSec: Long
) {
    val uri: Uri get() = Uri.parse(uriString)
}

data class AudioFolder(
    val name: String,
    val songCount: Int,
    val tracks: List<AudioItem>
)

data class MediaPlaylist(
    val id: String,
    val name: String,
    val isVideo: Boolean,
    val itemUris: List<String> = emptyList(),
    val createdAtMs: Long = System.currentTimeMillis()
)

data class StreamHistoryItem(
    val url: String,
    val title: String,
    val playedAtMs: Long = System.currentTimeMillis()
)

data class StorageStats(
    val totalBytes: Long,
    val usedBytes: Long,
    val videoBytes: Long,
    val audioBytes: Long,
    val imageBytes: Long
)

enum class LocalViewMode { FOLDERS, VIDEOS }
enum class LayoutMode { LIST, GRID }
enum class VideoSortField {
    TITLE, DATE, PLAYED_TIME, STATUS, LENGTH, SIZE, RESOLUTION, PATH, FRAME_RATE, TYPE
}
enum class MusicSortField { TITLE, DATE }
enum class DecoderMode(val label: String) {
    HW("HW"),
    HW_PLUS("HW+"),
    SW("SW")
}
enum class AspectMode(val label: String) {
    FIT("Fit"),
    CROP("Crop"),
    STRETCH("Stretch")
}
enum class ThemeMode { ADAPTIVE, LIGHT, DARK }
enum class PipControlMode { PREV_NEXT, SEEK }

fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSeconds = ms / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format("%.2f GB", gb)
        mb >= 1.0 -> String.format("%.1f MB", mb)
        kb >= 1.0 -> String.format("%.0f KB", kb)
        else -> "$bytes B"
    }
}
