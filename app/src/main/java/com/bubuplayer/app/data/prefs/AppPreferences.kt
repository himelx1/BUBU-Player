package com.bubuplayer.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.bubuplayer.app.data.model.MediaPlaylist
import com.bubuplayer.app.data.model.PipControlMode
import com.bubuplayer.app.data.model.StreamHistoryItem
import com.bubuplayer.app.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "bubu_player_prefs")

class AppPreferences(private val context: Context) {
    private val gson = Gson()

    companion object {
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_ACCENT_COLOR = longPreferencesKey("accent_color")
        private val KEY_PIP_MODE = stringPreferencesKey("pip_control_mode")
        private val KEY_PRIVATE_PIN = stringPreferencesKey("private_pin")
        private val KEY_PRIVATE_URIS = stringSetPreferencesKey("private_uris")
        private val KEY_FAV_VIDEO_URIS = stringSetPreferencesKey("fav_video_uris")
        private val KEY_FAV_AUDIO_URIS = stringSetPreferencesKey("fav_audio_uris")
        private val KEY_RECENT_VIDEO_URIS = stringPreferencesKey("recent_video_uris_json")
        private val KEY_RECENT_AUDIO_URIS = stringPreferencesKey("recent_audio_uris_json")
        private val KEY_LAST_PLAYED_POS = stringPreferencesKey("last_played_pos_json")
        private val KEY_VIDEO_PLAYLISTS = stringPreferencesKey("video_playlists_json")
        private val KEY_AUDIO_PLAYLISTS = stringPreferencesKey("audio_playlists_json")
        private val KEY_STREAM_HISTORY = stringPreferencesKey("stream_history_json")
        private val KEY_DECODER_MODE = stringPreferencesKey("decoder_mode")
        private val KEY_EQ_PRESET = intPreferencesKey("eq_preset")
        private val KEY_PINNED_FOLDERS = stringSetPreferencesKey("pinned_folders")
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        runCatching { ThemeMode.valueOf(prefs[KEY_THEME_MODE] ?: ThemeMode.DARK.name) }
            .getOrDefault(ThemeMode.DARK)
    }

    val accentColorHex: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[KEY_ACCENT_COLOR] ?: 0xFF2D8CFFL
    }

    val pipControlMode: Flow<PipControlMode> = context.dataStore.data.map { prefs ->
        runCatching { PipControlMode.valueOf(prefs[KEY_PIP_MODE] ?: PipControlMode.PREV_NEXT.name) }
            .getOrDefault(PipControlMode.PREV_NEXT)
    }

    val privatePin: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_PRIVATE_PIN]
    }

    val privateVideoUris: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[KEY_PRIVATE_URIS] ?: emptySet()
    }

    val favouriteVideoUris: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[KEY_FAV_VIDEO_URIS] ?: emptySet()
    }

    val favouriteAudioUris: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[KEY_FAV_AUDIO_URIS] ?: emptySet()
    }

    val recentVideoUris: Flow<List<String>> = context.dataStore.data.map { prefs ->
        decodeStringList(prefs[KEY_RECENT_VIDEO_URIS])
    }

    val recentAudioUris: Flow<List<String>> = context.dataStore.data.map { prefs ->
        decodeStringList(prefs[KEY_RECENT_AUDIO_URIS])
    }

    val videoPlaylists: Flow<List<MediaPlaylist>> = context.dataStore.data.map { prefs ->
        decodePlaylists(prefs[KEY_VIDEO_PLAYLISTS])
    }

    val audioPlaylists: Flow<List<MediaPlaylist>> = context.dataStore.data.map { prefs ->
        decodePlaylists(prefs[KEY_AUDIO_PLAYLISTS])
    }

    val streamHistory: Flow<List<StreamHistoryItem>> = context.dataStore.data.map { prefs ->
        decodeStreamHistory(prefs[KEY_STREAM_HISTORY])
    }

    val pinnedFolders: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[KEY_PINNED_FOLDERS] ?: emptySet()
    }

    suspend fun togglePinnedFolder(path: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[KEY_PINNED_FOLDERS] ?: emptySet()).toMutableSet()
            if (!current.add(path)) current.remove(path)
            prefs[KEY_PINNED_FOLDERS] = current
        }
    }

    val decoderMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_DECODER_MODE] ?: "HW"
    }

    val lastPositions: Flow<Map<String, Long>> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_LAST_PLAYED_POS] ?: return@map emptyMap()
        runCatching {
            val type = object : TypeToken<Map<String, Long>>() {}.type
            gson.fromJson<Map<String, Long>>(raw, type) ?: emptyMap()
        }.getOrDefault(emptyMap())
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[KEY_THEME_MODE] = mode.name }
    }

    suspend fun setAccentColor(colorHex: Long) {
        context.dataStore.edit { it[KEY_ACCENT_COLOR] = colorHex }
    }

    suspend fun setPipControlMode(mode: PipControlMode) {
        context.dataStore.edit { it[KEY_PIP_MODE] = mode.name }
    }

    suspend fun setDecoderMode(mode: String) {
        context.dataStore.edit { it[KEY_DECODER_MODE] = mode }
    }

    suspend fun setPrivatePin(pin: String) {
        context.dataStore.edit { it[KEY_PRIVATE_PIN] = pin }
    }

    suspend fun togglePrivateVideo(uri: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[KEY_PRIVATE_URIS] ?: emptySet()).toMutableSet()
            if (!current.add(uri)) current.remove(uri)
            prefs[KEY_PRIVATE_URIS] = current
        }
    }

    suspend fun toggleFavouriteVideo(uri: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[KEY_FAV_VIDEO_URIS] ?: emptySet()).toMutableSet()
            if (!current.add(uri)) current.remove(uri)
            prefs[KEY_FAV_VIDEO_URIS] = current
        }
    }

    suspend fun toggleFavouriteAudio(uri: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[KEY_FAV_AUDIO_URIS] ?: emptySet()).toMutableSet()
            if (!current.add(uri)) current.remove(uri)
            prefs[KEY_FAV_AUDIO_URIS] = current
        }
    }

    suspend fun addRecentVideo(uri: String) {
        context.dataStore.edit { prefs ->
            val list = decodeStringList(prefs[KEY_RECENT_VIDEO_URIS]).toMutableList()
            list.remove(uri)
            list.add(0, uri)
            prefs[KEY_RECENT_VIDEO_URIS] = gson.toJson(list.take(50))
        }
    }

    suspend fun addRecentAudio(uri: String) {
        context.dataStore.edit { prefs ->
            val list = decodeStringList(prefs[KEY_RECENT_AUDIO_URIS]).toMutableList()
            list.remove(uri)
            list.add(0, uri)
            prefs[KEY_RECENT_AUDIO_URIS] = gson.toJson(list.take(50))
        }
    }

    suspend fun savePosition(uri: String, positionMs: Long) {
        context.dataStore.edit { prefs ->
            val raw = prefs[KEY_LAST_PLAYED_POS]
            val map = runCatching {
                val type = object : TypeToken<MutableMap<String, Long>>() {}.type
                gson.fromJson<MutableMap<String, Long>>(raw, type) ?: mutableMapOf()
            }.getOrDefault(mutableMapOf())
            map[uri] = positionMs
            prefs[KEY_LAST_PLAYED_POS] = gson.toJson(map)
        }
    }

    suspend fun createPlaylist(name: String, isVideo: Boolean) {
        val key = if (isVideo) KEY_VIDEO_PLAYLISTS else KEY_AUDIO_PLAYLISTS
        context.dataStore.edit { prefs ->
            val list = decodePlaylists(prefs[key]).toMutableList()
            list.add(
                MediaPlaylist(
                    id = "pl_${System.currentTimeMillis()}",
                    name = name.trim(),
                    isVideo = isVideo
                )
            )
            prefs[key] = gson.toJson(list)
        }
    }

    suspend fun addToPlaylist(playlistId: String, uri: String, isVideo: Boolean) {
        val key = if (isVideo) KEY_VIDEO_PLAYLISTS else KEY_AUDIO_PLAYLISTS
        context.dataStore.edit { prefs ->
            val list = decodePlaylists(prefs[key]).map { pl ->
                if (pl.id == playlistId && !pl.itemUris.contains(uri)) {
                    pl.copy(itemUris = pl.itemUris + uri)
                } else pl
            }
            prefs[key] = gson.toJson(list)
        }
    }

    suspend fun deletePlaylist(playlistId: String, isVideo: Boolean) {
        val key = if (isVideo) KEY_VIDEO_PLAYLISTS else KEY_AUDIO_PLAYLISTS
        context.dataStore.edit { prefs ->
            val list = decodePlaylists(prefs[key]).filterNot { it.id == playlistId }
            prefs[key] = gson.toJson(list)
        }
    }

    suspend fun addStreamHistory(url: String, title: String = url) {
        context.dataStore.edit { prefs ->
            val list = decodeStreamHistory(prefs[KEY_STREAM_HISTORY]).toMutableList()
            list.removeAll { it.url == url }
            list.add(0, StreamHistoryItem(url = url, title = title))
            prefs[KEY_STREAM_HISTORY] = gson.toJson(list.take(30))
        }
    }

    suspend fun clearStreamHistory() {
        context.dataStore.edit { it.remove(KEY_STREAM_HISTORY) }
    }

    private fun decodeStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson<List<String>>(raw, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    private fun decodePlaylists(raw: String?): List<MediaPlaylist> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val type = object : TypeToken<List<MediaPlaylist>>() {}.type
            gson.fromJson<List<MediaPlaylist>>(raw, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    private fun decodeStreamHistory(raw: String?): List<StreamHistoryItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val type = object : TypeToken<List<StreamHistoryItem>>() {}.type
            gson.fromJson<List<StreamHistoryItem>>(raw, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }
}
