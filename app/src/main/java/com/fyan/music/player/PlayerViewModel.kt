package com.fyan.music.player

import android.app.Application
import android.content.ComponentName
import android.content.ContentUris
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.*
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.fyan.music.service.PlaybackService
import kotlinx.coroutines.*

data class Song(val id: Long, val title: String, val artist: String, val uri: Uri)

class PlayerViewModel(app: Application) : AndroidViewModel(app), Player.Listener {
    private var player: MediaController? = null
    private val future = MediaController.Builder(
        app, SessionToken(app, ComponentName(app, PlaybackService::class.java))
    ).buildAsync()

    var songs by mutableStateOf(emptyList<Song>()); private set
    var current by mutableStateOf<Song?>(null); private set
    var art by mutableStateOf<ImageBitmap?>(null); private set
    var playing by mutableStateOf(false); private set
    var position by mutableLongStateOf(0L); private set
    var duration by mutableLongStateOf(0L); private set
    var shuffle by mutableStateOf(false); private set
    var repeat by mutableIntStateOf(Player.REPEAT_MODE_OFF); private set
    var speed by mutableFloatStateOf(1f); private set
    var message by mutableStateOf("Belum ada lagu."); private set

    init {
        future.addListener({
            player = future.get().also {
                it.addListener(this)
                sync(it)
                loadArt(it.mediaMetadata)
            }
        }, ContextCompat.getMainExecutor(app))
        viewModelScope.launch {
            while (true) {
                position = player?.currentPosition ?: 0L
                duration = player?.duration?.coerceAtLeast(0L) ?: 0L
                delay(500)
            }
        }
    }

    fun scan() {
        viewModelScope.launch {
            message = "Mencari lagu..."
            try {
                songs = withContext(Dispatchers.IO) { query() }
                message = if (songs.isEmpty()) "Tidak ada lagu di HP ini." else ""
            } catch (e: Exception) {
                message = "Gagal membaca lagu: ${e.message}"
            }
        }
    }

    private fun query(): List<Song> {
        val base = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val columns = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST
        )
        val result = mutableListOf<Song>()
        getApplication<Application>().contentResolver.query(
            base, columns, "is_music != 0 AND duration >= 30000", null, "title ASC"
        )?.use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                result += Song(
                    id,
                    c.getString(1) ?: "Tanpa judul",
                    c.getString(2) ?: "Artis tidak diketahui",
                    ContentUris.withAppendedId(base, id)
                )
            }
        }
        return result
    }

    fun play(song: Song) {
        val p = player ?: return
        val items = songs.map {
            MediaItem.Builder()
                .setMediaId(it.id.toString())
                .setRequestMetadata(
                    MediaItem.RequestMetadata.Builder().setMediaUri(it.uri).build()
                )
                .setMediaMetadata(
                    MediaMetadata.Builder().setTitle(it.title).setArtist(it.artist).build()
                )
                .build()
        }
        p.setMediaItems(items, songs.indexOf(song), 0L)
        p.prepare()
        p.play()
    }

    fun toggle() {
        val p = player ?: return
        if (p.isPlaying) {
            p.pause()
        } else {
            if (p.playbackState == Player.STATE_ENDED) p.seekTo(0L)
            p.prepare()
            p.play()
        }
    }

    fun next() { player?.seekToNext() }
    fun previous() { player?.seekToPrevious() }
    fun seek(ms: Long) { player?.seekTo(ms) }
    fun toggleShuffle() { player?.let { it.shuffleModeEnabled = !it.shuffleModeEnabled } }
    fun cycleRepeat() { player?.let { it.repeatMode = (it.repeatMode + 1) % 3 } }
    fun cycleSpeed() {
        player?.setPlaybackSpeed(if (speed >= 1.5f) 0.75f else speed + 0.25f)
    }

    private fun sync(p: Player) {
        playing = p.isPlaying
        shuffle = p.shuffleModeEnabled
        repeat = p.repeatMode
        speed = p.playbackParameters.speed
        current = p.currentMediaItem?.let {
            Song(
                it.mediaId.toLongOrNull() ?: 0L,
                it.mediaMetadata.title?.toString() ?: "Tanpa judul",
                it.mediaMetadata.artist?.toString() ?: "",
                Uri.EMPTY
            )
        }
    }

    private fun loadArt(data: MediaMetadata) {
        art = data.artworkData?.let {
            BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap()
        }
    }

    override fun onEvents(p: Player, events: Player.Events) = sync(p)

    override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) = loadArt(mediaMetadata)

    override fun onPlayerError(error: PlaybackException) {
        message = "Lagu ini tidak bisa diputar."
    }

    override fun onCleared() = MediaController.releaseFuture(future)
}
