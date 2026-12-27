package com.bubuplayer.app.data.files

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import android.provider.Settings
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class FileCategory(val label: String) {
    VIDEOS("Videos"),
    AUDIO("Audio"),
    IMAGES("Images"),
    DOCUMENTS("Documents"),
    APKS("APKs"),
    DOWNLOADS("Downloads"),
    LARGE_FILES("Large Files")
}

enum class FileIconSize(val label: String) { SMALL("Small"), MEDIUM("Medium"), LARGE("Large") }
enum class FileSortMode(val label: String) { NAME("Name"), DATE("Date"), SIZE("Size"), TYPE("Type") }

data class StorageRoot(
    val name: String,
    val path: String,
    val totalBytes: Long,
    val usedBytes: Long,
    val isInternal: Boolean
) {
    val usedPercent: Int
        get() = if (totalBytes > 0) ((usedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100) else 0
}

data class FileEntry(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModifiedMs: Long,
    val childCount: Int = 0,
    val extension: String = ""
) {
    val file: File get() = File(path)
    val isVideo: Boolean get() = extension in setOf("mp4", "mkv", "avi", "mov", "wmv", "flv", "webm", "m4v", "3gp", "ts")
    val isAudio: Boolean get() = extension in setOf("mp3", "m4a", "aac", "wav", "flac", "ogg", "opus", "wma")
    val isImage: Boolean get() = extension in setOf("jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "heif")
    val isApk: Boolean get() = extension == "apk"
    val isArchive: Boolean get() = extension in setOf("zip", "rar", "7z", "tar", "gz")
    val isDocument: Boolean get() = extension in setOf("pdf", "doc", "docx", "txt", "xls", "xlsx", "ppt", "pptx", "csv", "md", "json", "xml")
}

data class DetailedStorageBreakdown(
    val totalBytes: Long,
    val usedBytes: Long,
    val videoBytes: Long,
    val audioBytes: Long,
    val imageBytes: Long,
    val documentBytes: Long,
    val apkBytes: Long,
    val downloadBytes: Long
) {
    val otherBytes: Long
        get() = (usedBytes - (videoBytes + audioBytes + imageBytes + documentBytes + apkBytes)).coerceAtLeast(0L)
}

fun hasAllFilesAccess(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Environment.isExternalStorageManager()
    } else true
}

fun openAllFilesAccessSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val intent = runCatching {
            Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                data = Uri.parse("package:${context.packageName}")
            }
        }.getOrElse {
            Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }
}

fun formatDateShort(ms: Long): String {
    if (ms <= 0L) return ""
    return SimpleDateFormat("MM/dd/yy", Locale.getDefault()).format(Date(ms))
}

class FileManagerRepository(private val context: Context) {

    fun getStorageRoots(): List<StorageRoot> {
        val roots = mutableListOf<StorageRoot>()
        val internalPath = Environment.getExternalStorageDirectory().absolutePath
        runCatching {
            val st = StatFs(internalPath)
            val total = st.totalBytes
            val used = (total - st.availableBytes).coerceAtLeast(0L)
            roots.add(StorageRoot("Internal storage", internalPath, total, used, isInternal = true))
        }
        // Detect external SD cards if mounted
        context.getExternalFilesDirs(null).forEachIndexed { idx, dir ->
            if (idx > 0 && dir != null) {
                val rootPath = dir.absolutePath.substringBefore("/Android")
                if (rootPath.isNotBlank() && rootPath != internalPath && File(rootPath).exists()) {
                    runCatching {
                        val st = StatFs(rootPath)
                        val total = st.totalBytes
                        val used = (total - st.availableBytes).coerceAtLeast(0L)
                        roots.add(StorageRoot("SD Card", rootPath, total, used, isInternal = false))
                    }
                }
            }
        }
        return roots
    }

    suspend fun listDirectory(
        path: String,
        showHidden: Boolean,
        sortMode: FileSortMode,
        ascending: Boolean,
        pinnedPaths: Set<String>
    ): List<FileEntry> = withContext(Dispatchers.IO) {
        val dir = File(path)
        val raw = dir.listFiles() ?: return@withContext emptyList()
        val entries = raw.filter { showHidden || !it.name.startsWith(".") }.map { f ->
            FileEntry(
                name = f.name,
                path = f.absolutePath,
                isDirectory = f.isDirectory,
                sizeBytes = if (f.isFile) f.length() else 0L,
                lastModifiedMs = f.lastModified(),
                childCount = if (f.isDirectory) (f.listFiles()?.count { showHidden || !it.name.startsWith(".") } ?: 0) else 0,
                extension = f.extension.lowercase(Locale.ROOT)
            )
        }
        val comparator: Comparator<FileEntry> = when (sortMode) {
            FileSortMode.NAME -> compareBy { it.name.lowercase(Locale.ROOT) }
            FileSortMode.DATE -> compareBy { it.lastModifiedMs }
            FileSortMode.SIZE -> compareBy { it.sizeBytes }
            FileSortMode.TYPE -> compareBy { it.extension }
        }
        val sortedDirs = entries.filter { it.isDirectory }.sortedWith(
            compareByDescending<FileEntry> { pinnedPaths.contains(it.path) }.then(
                if (ascending) comparator else comparator.reversed()
            )
        )
        val sortedFiles = entries.filterNot { it.isDirectory }.sortedWith(
            if (ascending) comparator else comparator.reversed()
        )
        sortedDirs + sortedFiles
    }

    suspend fun searchDirectory(rootPath: String, query: String, showHidden: Boolean): List<FileEntry> =
        withContext(Dispatchers.IO) {
            if (query.isBlank()) return@withContext emptyList()
            val q = query.lowercase(Locale.ROOT)
            val results = mutableListOf<FileEntry>()
            val queue = ArrayDeque<File>()
            queue.add(File(rootPath))
            var visited = 0
            while (queue.isNotEmpty() && results.size < 150 && visited < 4000) {
                val cur = queue.removeFirst()
                val children = cur.listFiles() ?: continue
                for (f in children) {
                    visited++
                    if (!showHidden && f.name.startsWith(".")) continue
                    if (f.name.lowercase(Locale.ROOT).contains(q)) {
                        results.add(
                            FileEntry(
                                name = f.name,
                                path = f.absolutePath,
                                isDirectory = f.isDirectory,
                                sizeBytes = if (f.isFile) f.length() else 0L,
                                lastModifiedMs = f.lastModified(),
                                childCount = if (f.isDirectory) (f.listFiles()?.size ?: 0) else 0,
                                extension = f.extension.lowercase(Locale.ROOT)
                            )
                        )
                    }
                    if (f.isDirectory && !f.absolutePath.endsWith("/Android/data") && !f.absolutePath.endsWith("/Android/obb")) {
                        queue.add(f)
                    }
                }
            }
            results
        }

    suspend fun loadCategoryFiles(category: FileCategory): List<FileEntry> = withContext(Dispatchers.IO) {
        if (category == FileCategory.DOWNLOADS) {
            val dl = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            return@withContext (dl.listFiles() ?: emptyArray())
                .filter { !it.name.startsWith(".") }
                .sortedByDescending { it.lastModified() }
                .map { f ->
                    FileEntry(
                        name = f.name,
                        path = f.absolutePath,
                        isDirectory = f.isDirectory,
                        sizeBytes = if (f.isFile) f.length() else 0L,
                        lastModifiedMs = f.lastModified(),
                        childCount = if (f.isDirectory) (f.listFiles()?.size ?: 0) else 0,
                        extension = f.extension.lowercase(Locale.ROOT)
                    )
                }
        }

        val results = mutableListOf<FileEntry>()
        val uri: Uri
        val selection: String?
        val sortOrder: String
        when (category) {
            FileCategory.VIDEOS -> {
                uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                selection = null
                sortOrder = "${MediaStore.Video.Media.DATE_MODIFIED} DESC"
            }
            FileCategory.AUDIO -> {
                uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
                sortOrder = "${MediaStore.Audio.Media.DATE_MODIFIED} DESC"
            }
            FileCategory.IMAGES -> {
                uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                selection = null
                sortOrder = "${MediaStore.Images.Media.DATE_MODIFIED} DESC"
            }
            FileCategory.DOCUMENTS -> {
                uri = MediaStore.Files.getContentUri("external")
                selection = "${MediaStore.Files.FileColumns.MEDIA_TYPE} = ${MediaStore.Files.FileColumns.MEDIA_TYPE_NONE} AND (" +
                    "${MediaStore.Files.FileColumns.DATA} LIKE '%.pdf' OR " +
                    "${MediaStore.Files.FileColumns.DATA} LIKE '%.doc%' OR " +
                    "${MediaStore.Files.FileColumns.DATA} LIKE '%.txt' OR " +
                    "${MediaStore.Files.FileColumns.DATA} LIKE '%.xls%' OR " +
                    "${MediaStore.Files.FileColumns.DATA} LIKE '%.ppt%')"
                sortOrder = "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC"
            }
            FileCategory.APKS -> {
                uri = MediaStore.Files.getContentUri("external")
                selection = "${MediaStore.Files.FileColumns.DATA} LIKE '%.apk'"
                sortOrder = "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC"
            }
            FileCategory.LARGE_FILES -> {
                uri = MediaStore.Files.getContentUri("external")
                selection = "${MediaStore.Files.FileColumns.SIZE} > 20971520" // > 20 MB
                sortOrder = "${MediaStore.Files.FileColumns.SIZE} DESC"
            }
            FileCategory.DOWNLOADS -> return@withContext emptyList()
        }

        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(
                    MediaStore.Files.FileColumns.DATA,
                    MediaStore.Files.FileColumns.DISPLAY_NAME,
                    MediaStore.Files.FileColumns.SIZE,
                    MediaStore.Files.FileColumns.DATE_MODIFIED
                ),
                selection,
                null,
                sortOrder
            )?.use { c ->
                val dataCol = c.getColumnIndex(MediaStore.Files.FileColumns.DATA)
                val nameCol = c.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME)
                val sizeCol = c.getColumnIndex(MediaStore.Files.FileColumns.SIZE)
                val modCol = c.getColumnIndex(MediaStore.Files.FileColumns.DATE_MODIFIED)
                while (c.moveToNext() && results.size < 400) {
                    val path = if (dataCol >= 0) c.getString(dataCol) ?: continue else continue
                    val f = File(path)
                    if (!f.exists() || f.isDirectory) continue
                    val name = if (nameCol >= 0) c.getString(nameCol) ?: f.name else f.name
                    val size = if (sizeCol >= 0) c.getLong(sizeCol) else f.length()
                    val mod = if (modCol >= 0) c.getLong(modCol) * 1000L else f.lastModified()
                    results.add(
                        FileEntry(
                            name = name,
                            path = path,
                            isDirectory = false,
                            sizeBytes = size,
                            lastModifiedMs = mod,
                            extension = f.extension.lowercase(Locale.ROOT)
                        )
                    )
                }
            }
        }
        results
    }

    suspend fun getRecentFiles(limit: Int = 12): List<FileEntry> = withContext(Dispatchers.IO) {
        val list = mutableListOf<FileEntry>()
        runCatching {
            context.contentResolver.query(
                MediaStore.Files.getContentUri("external"),
                arrayOf(
                    MediaStore.Files.FileColumns.DATA,
                    MediaStore.Files.FileColumns.DISPLAY_NAME,
                    MediaStore.Files.FileColumns.SIZE,
                    MediaStore.Files.FileColumns.DATE_MODIFIED
                ),
                "${MediaStore.Files.FileColumns.MEDIA_TYPE} IN (${MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE}, ${MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO})",
                null,
                "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC"
            )?.use { c ->
                val dataCol = c.getColumnIndex(MediaStore.Files.FileColumns.DATA)
                val nameCol = c.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME)
                val sizeCol = c.getColumnIndex(MediaStore.Files.FileColumns.SIZE)
                val modCol = c.getColumnIndex(MediaStore.Files.FileColumns.DATE_MODIFIED)
                while (c.moveToNext() && list.size < limit) {
                    val path = if (dataCol >= 0) c.getString(dataCol) ?: continue else continue
                    val f = File(path)
                    if (!f.exists() || f.isDirectory) continue
                    list.add(
                        FileEntry(
                            name = if (nameCol >= 0) c.getString(nameCol) ?: f.name else f.name,
                            path = path,
                            isDirectory = false,
                            sizeBytes = if (sizeCol >= 0) c.getLong(sizeCol) else f.length(),
                            lastModifiedMs = if (modCol >= 0) c.getLong(modCol) * 1000L else f.lastModified(),
                            extension = f.extension.lowercase(Locale.ROOT)
                        )
                    )
                }
            }
        }
        list
    }

    suspend fun getDetailedStorageBreakdown(): DetailedStorageBreakdown = withContext(Dispatchers.IO) {
        val internal = getStorageRoots().firstOrNull()
        val total = internal?.totalBytes ?: 1L
        val used = internal?.usedBytes ?: 0L

        val vBytes = loadCategoryFiles(FileCategory.VIDEOS).sumOf { it.sizeBytes }
        val aBytes = loadCategoryFiles(FileCategory.AUDIO).sumOf { it.sizeBytes }
        val iBytes = loadCategoryFiles(FileCategory.IMAGES).sumOf { it.sizeBytes }
        val dBytes = loadCategoryFiles(FileCategory.DOCUMENTS).sumOf { it.sizeBytes }
        val apkBytes = loadCategoryFiles(FileCategory.APKS).sumOf { it.sizeBytes }
        val dlBytes = loadCategoryFiles(FileCategory.DOWNLOADS).sumOf { it.sizeBytes }
        DetailedStorageBreakdown(total, used, vBytes, aBytes, iBytes, dBytes, apkBytes, dlBytes)
    }

    suspend fun createFolder(parentPath: String, name: String): Boolean = withContext(Dispatchers.IO) {
        runCatching { File(parentPath, name.trim()).mkdirs() }.getOrDefault(false)
    }

    suspend fun createFile(parentPath: String, name: String): Boolean = withContext(Dispatchers.IO) {
        runCatching { File(parentPath, name.trim()).createNewFile() }.getOrDefault(false)
    }

    suspend fun rename(path: String, newName: String): Boolean = withContext(Dispatchers.IO) {
        val src = File(path)
        val dst = File(src.parentFile, newName.trim())
        runCatching { src.renameTo(dst) }.getOrDefault(false)
    }

    suspend fun deletePaths(paths: List<String>): Int = withContext(Dispatchers.IO) {
        var count = 0
        paths.forEach { p ->
            val f = File(p)
            val ok = runCatching { if (f.isDirectory) f.deleteRecursively() else f.delete() }.getOrDefault(false)
            if (ok) count++
        }
        count
    }

    suspend fun copyOrMovePaths(paths: List<String>, targetDir: String, isMove: Boolean): Int =
        withContext(Dispatchers.IO) {
            var count = 0
            val dstRoot = File(targetDir)
            if (!dstRoot.exists()) dstRoot.mkdirs()
            paths.forEach { p ->
                val src = File(p)
                if (!src.exists()) return@forEach
                var dst = File(dstRoot, src.name)
                if (dst.absolutePath == src.absolutePath) return@forEach
                if (dst.exists()) {
                    val base = src.nameWithoutExtension
                    val ext = if (src.extension.isNotEmpty()) ".${src.extension}" else ""
                    dst = File(dstRoot, "${base}_copy_${System.currentTimeMillis() % 10000}$ext")
                }
                val ok = runCatching {
                    if (isMove && src.renameTo(dst)) {
                        true
                    } else if (src.isDirectory) {
                        src.copyRecursively(dst, overwrite = true) && (!isMove || src.deleteRecursively())
                    } else {
                        src.copyTo(dst, overwrite = true)
                        if (isMove) src.delete() else true
                    }
                }.getOrDefault(false)
                if (ok) count++
            }
            count
        }

    fun openExternalFile(file: File) {
        runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val mime = getMimeType(file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Open with"))
        }
    }

    fun shareFiles(paths: List<String>) {
        if (paths.isEmpty()) return
        runCatching {
            val uris = ArrayList<Uri>()
            paths.forEach { p ->
                val f = File(p)
                if (f.exists() && f.isFile) {
                    uris.add(FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f))
                }
            }
            if (uris.isEmpty()) return
            val intent = if (uris.size == 1) {
                Intent(Intent.ACTION_SEND).apply {
                    type = getMimeType(File(paths.first()))
                    putExtra(Intent.EXTRA_STREAM, uris.first())
                }
            } else {
                Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                    type = "*/*"
                    putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                }
            }
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            context.startActivity(Intent.createChooser(intent, "Share"))
        }
    }

    private fun getMimeType(file: File): String {
        val ext = file.extension.lowercase(Locale.ROOT)
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
    }
}
