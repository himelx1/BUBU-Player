package com.bubuplayer.app.data.repository

import android.content.ContentUris
import android.content.Context
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import com.bubuplayer.app.data.model.AudioFolder
import com.bubuplayer.app.data.model.AudioItem
import com.bubuplayer.app.data.model.StorageStats
import com.bubuplayer.app.data.model.VideoFolder
import com.bubuplayer.app.data.model.VideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class MediaRepository(private val context: Context) {

    suspend fun loadVideos(): List<VideoItem> = withContext(Dispatchers.IO) {
        val result = mutableListOf<VideoItem>()
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.TITLE,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DATA,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Video.Media.BUCKET_ID,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.MIME_TYPE
        )
        val sortOrder = "${MediaStore.Video.Media.DATE_ADDED} DESC"
        runCatching {
            context.contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
                val bucketCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                val bucketIdCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_ID)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
                val widthCol = cursor.getColumnIndex(MediaStore.Video.Media.WIDTH)
                val heightCol = cursor.getColumnIndex(MediaStore.Video.Media.HEIGHT)
                val mimeCol = cursor.getColumnIndex(MediaStore.Video.Media.MIME_TYPE)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val path = cursor.getString(dataCol) ?: ""
                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                        id
                    )
                    val folder = cursor.getString(bucketCol)
                        ?: path.takeIf { it.isNotEmpty() }?.let { File(it).parentFile?.name }
                        ?: "Internal memory"
                    result.add(
                        VideoItem(
                            id = id,
                            title = cursor.getString(titleCol) ?: cursor.getString(nameCol) ?: "Video",
                            displayName = cursor.getString(nameCol) ?: cursor.getString(titleCol) ?: "Video",
                            path = path,
                            uriString = contentUri.toString(),
                            folderName = folder,
                            bucketId = cursor.getString(bucketIdCol) ?: folder,
                            durationMs = cursor.getLong(durCol),
                            sizeBytes = cursor.getLong(sizeCol),
                            dateAddedSec = cursor.getLong(dateCol),
                            width = if (widthCol >= 0) cursor.getInt(widthCol) else 0,
                            height = if (heightCol >= 0) cursor.getInt(heightCol) else 0,
                            mimeType = if (mimeCol >= 0) cursor.getString(mimeCol) ?: "video/*" else "video/*"
                        )
                    )
                }
            }
        }
        result
    }

    fun groupVideoFolders(videos: List<VideoItem>): List<VideoFolder> {
        return videos.groupBy { it.bucketId }.map { (bucketId, list) ->
            val sorted = list.sortedByDescending { it.dateAddedSec }
            VideoFolder(
                bucketId = bucketId,
                name = sorted.first().folderName,
                videoCount = sorted.size,
                newCount = sorted.count { it.isNew },
                totalSizeBytes = sorted.sumOf { it.sizeBytes },
                previewUri = sorted.firstOrNull()?.uriString,
                latestDateSec = sorted.firstOrNull()?.dateAddedSec ?: 0L
            )
        }.sortedBy { it.name.lowercase() }
    }

    suspend fun loadAudio(): List<AudioItem> = withContext(Dispatchers.IO) {
        val result = mutableListOf<AudioItem>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DATE_ADDED
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"
        runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                null,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val path = cursor.getString(dataCol) ?: ""
                    val albumId = cursor.getLong(albumIdCol)
                    val uri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        id
                    )
                    val artUri = ContentUris.withAppendedId(
                        android.net.Uri.parse("content://media/external/audio/albumart"),
                        albumId
                    ).toString()
                    val folder = path.takeIf { it.isNotEmpty() }?.let { File(it).parentFile?.name } ?: "Music"
                    val rawArtist = cursor.getString(artistCol)
                    val artist = if (rawArtist.isNullOrBlank() || rawArtist == "<unknown>") "Unknown" else rawArtist
                    result.add(
                        AudioItem(
                            id = id,
                            title = cursor.getString(titleCol) ?: "Track",
                            artist = artist,
                            album = cursor.getString(albumCol) ?: "Unknown Album",
                            folderName = folder,
                            path = path,
                            uriString = uri.toString(),
                            albumArtUri = artUri,
                            durationMs = cursor.getLong(durCol),
                            sizeBytes = cursor.getLong(sizeCol),
                            dateAddedSec = cursor.getLong(dateCol)
                        )
                    )
                }
            }
        }
        result
    }

    fun groupAudioFolders(tracks: List<AudioItem>): List<AudioFolder> {
        return tracks.groupBy { it.folderName }.map { (name, list) ->
            AudioFolder(name = name, songCount = list.size, tracks = list)
        }.sortedBy { it.name.lowercase() }
    }

    suspend fun getStorageStats(videos: List<VideoItem>, audio: List<AudioItem>): StorageStats =
        withContext(Dispatchers.IO) {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = stat.totalBytes
            val free = stat.availableBytes
            val used = (total - free).coerceAtLeast(0L)
            val videoBytes = videos.sumOf { it.sizeBytes }
            val audioBytes = audio.sumOf { it.sizeBytes }
            var imageBytes = 0L
            runCatching {
                context.contentResolver.query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    arrayOf(MediaStore.Images.Media.SIZE),
                    null,
                    null,
                    null
                )?.use { c ->
                    val sCol = c.getColumnIndex(MediaStore.Images.Media.SIZE)
                    while (c.moveToNext() && sCol >= 0) {
                        imageBytes += c.getLong(sCol)
                    }
                }
            }
            StorageStats(total, used, videoBytes, audioBytes, imageBytes)
        }
}
