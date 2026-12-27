package com.bubuplayer.app.player

import android.content.Context
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.bubuplayer.app.data.model.AudioItem
import com.bubuplayer.app.data.model.VideoItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EqState(
    val enabled: Boolean = false,
    val presetName: String = "Normal",
    val bandLevels: List<Int> = listOf(0, 0, 0, 0, 0), // -1500..1500 mB
    val bassBoost: Int = 0, // 0..1000
    val virtualizer: Int = 0, // 0..1000
    val reverb: String = "None"
)

@OptIn(UnstableApi::class)
class PlayerController(context: Context) {

    val exoPlayer: ExoPlayer = ExoPlayer.Builder(context)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                .build(),
            true
        )
        .setHandleAudioBecomingNoisy(true)
        .build()

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentTitle = MutableStateFlow("")
    val currentTitle: StateFlow<String> = _currentTitle.asStateFlow()

    private val _currentArtist = MutableStateFlow("Unknown")
    val currentArtist: StateFlow<String> = _currentArtist.asStateFlow()

    private val _currentUri = MutableStateFlow<String?>(null)
    val currentUri: StateFlow<String?> = _currentUri.asStateFlow()

    private val _currentArtUri = MutableStateFlow<String?>(null)
    val currentArtUri: StateFlow<String?> = _currentArtUri.asStateFlow()

    private val _isVideoActive = MutableStateFlow(false)
    val isVideoActive: StateFlow<Boolean> = _isVideoActive.asStateFlow()

    private val _videoQueue = MutableStateFlow<List<VideoItem>>(emptyList())
    val videoQueue: StateFlow<List<VideoItem>> = _videoQueue.asStateFlow()

    private val _audioQueue = MutableStateFlow<List<AudioItem>>(emptyList())
    val audioQueue: StateFlow<List<AudioItem>> = _audioQueue.asStateFlow()

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _shuffleEnabled = MutableStateFlow(false)
    val shuffleEnabled: StateFlow<Boolean> = _shuffleEnabled.asStateFlow()

    private val _repeatMode = MutableStateFlow(Player.REPEAT_MODE_OFF)
    val repeatMode: StateFlow<Int> = _repeatMode.asStateFlow()

    private val _eqState = MutableStateFlow(EqState())
    val eqState: StateFlow<EqState> = _eqState.asStateFlow()

    init {
        exoPlayer.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _isPlaying.value = isPlaying
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val idx = exoPlayer.currentMediaItemIndex
                _currentIndex.value = idx
                mediaItem?.mediaMetadata?.let { meta ->
                    _currentTitle.value = meta.title?.toString() ?: _currentTitle.value
                    _currentArtist.value = meta.artist?.toString() ?: "Unknown"
                    _currentArtUri.value = meta.artworkUri?.toString()
                }
                _currentUri.value = mediaItem?.localConfiguration?.uri?.toString()
            }

            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                attachAudioEffects(audioSessionId)
            }
        })
        attachAudioEffects(exoPlayer.audioSessionId)
    }

    private fun attachAudioEffects(sessionId: Int) {
        if (sessionId == C.AUDIO_SESSION_ID_UNSET || sessionId <= 0) return
        runCatching {
            equalizer?.release()
            bassBoost?.release()
            virtualizer?.release()

            equalizer = Equalizer(0, sessionId).apply { enabled = _eqState.value.enabled }
            bassBoost = BassBoost(0, sessionId).apply { enabled = _eqState.value.enabled }
            virtualizer = Virtualizer(0, sessionId).apply { enabled = _eqState.value.enabled }
            applyEqState(_eqState.value)
        }
    }

    fun applyEqState(state: EqState) {
        _eqState.value = state
        runCatching {
            equalizer?.let { eq ->
                eq.enabled = state.enabled
                val bands = eq.numberOfBands.toInt().coerceAtMost(state.bandLevels.size)
                val min = eq.bandLevelRange[0].toInt()
                val max = eq.bandLevelRange[1].toInt()
                for (i in 0 until bands) {
                    val lvl = state.bandLevels[i].coerceIn(min, max).toShort()
                    eq.setBandLevel(i.toShort(), lvl)
                }
            }
            bassBoost?.let { bb ->
                bb.enabled = state.enabled
                if (bb.strengthSupported) bb.setStrength(state.bassBoost.coerceIn(0, 1000).toShort())
            }
            virtualizer?.let { v ->
                v.enabled = state.enabled
                if (v.strengthSupported) v.setStrength(state.virtualizer.coerceIn(0, 1000).toShort())
            }
        }
    }

    fun playVideoQueue(videos: List<VideoItem>, startIndex: Int, startPositionMs: Long = 0L) {
        if (videos.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, videos.lastIndex)
        _isVideoActive.value = true
        _videoQueue.value = videos
        _currentIndex.value = safeIndex
        val items = videos.map { v ->
            MediaItem.Builder()
                .setUri(v.uri)
                .setMediaId(v.uriString)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(v.title)
                        .setArtist(v.folderName)
                        .build()
                )
                .build()
        }
        exoPlayer.setMediaItems(items, safeIndex, startPositionMs)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        _currentTitle.value = videos[safeIndex].title
        _currentArtist.value = videos[safeIndex].folderName
        _currentUri.value = videos[safeIndex].uriString
        _currentArtUri.value = null
    }

    fun playStreamUrl(url: String, title: String = url) {
        _isVideoActive.value = true
        val item = MediaItem.Builder()
            .setUri(Uri.parse(url))
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist("Network Stream")
                    .build()
            )
            .build()
        exoPlayer.setMediaItem(item)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        _currentTitle.value = title
        _currentArtist.value = "Network Stream"
        _currentUri.value = url
    }

    fun playAudioQueue(tracks: List<AudioItem>, startIndex: Int) {
        if (tracks.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, tracks.lastIndex)
        _isVideoActive.value = false
        _audioQueue.value = tracks
        _currentIndex.value = safeIndex
        val items = tracks.map { a ->
            MediaItem.Builder()
                .setUri(a.uri)
                .setMediaId(a.uriString)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(a.title)
                        .setArtist(a.artist)
                        .setAlbumTitle(a.album)
                        .setArtworkUri(a.albumArtUri?.let { Uri.parse(it) })
                        .build()
                )
                .build()
        }
        exoPlayer.setMediaItems(items, safeIndex, 0L)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        _currentTitle.value = tracks[safeIndex].title
        _currentArtist.value = tracks[safeIndex].artist
        _currentUri.value = tracks[safeIndex].uriString
        _currentArtUri.value = tracks[safeIndex].albumArtUri
    }

    fun togglePlayPause() {
        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
    }

    fun seekTo(posMs: Long) {
        exoPlayer.seekTo(posMs.coerceAtLeast(0L))
    }

    fun seekBy(deltaMs: Long) {
        val target = (exoPlayer.currentPosition + deltaMs).coerceIn(0L, exoPlayer.duration.coerceAtLeast(0L))
        exoPlayer.seekTo(target)
    }

    fun skipNext() {
        if (exoPlayer.hasNextMediaItem()) exoPlayer.seekToNextMediaItem()
    }

    fun skipPrev() {
        if (exoPlayer.hasPreviousMediaItem()) exoPlayer.seekToPreviousMediaItem()
    }

    fun setSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.25f, 4.0f)
        _playbackSpeed.value = clamped
        exoPlayer.playbackParameters = PlaybackParameters(clamped)
    }

    fun toggleShuffle() {
        val next = !_shuffleEnabled.value
        _shuffleEnabled.value = next
        exoPlayer.shuffleModeEnabled = next
    }

    fun cycleRepeatMode() {
        val next = when (_repeatMode.value) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        _repeatMode.value = next
        exoPlayer.repeatMode = next
    }

    fun setMuted(muted: Boolean) {
        exoPlayer.volume = if (muted) 0f else 1f
    }

    fun release() {
        runCatching {
            equalizer?.release()
            bassBoost?.release()
            virtualizer?.release()
        }
        exoPlayer.release()
    }
}
