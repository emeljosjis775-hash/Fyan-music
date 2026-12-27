package com.fyan.music.player

import android.app.Application
import android.content.ContentUris
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.*
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.*

data class Song(val id: Long, val title: String, val artist: String, val uri: Uri)

class PlayerViewModel(app: Application) : AndroidViewModel(app), Player.Listener {
    val player = ExoPlayer.Builder(app).build()
    var songs by mutableStateOf(emptyList<Song>()); private set
    var current by mutableStateOf<Song?>(null); private set
    var playing by mutableStateOf(false); private set
    var position by mutableLongStateOf(0L); private set
    var duration by mutableLongStateOf(0L); private set
    var shuffle by mutableStateOf(false); private set
    var repeat by mutableIntStateOf(Player.REPEAT_MODE_OFF); private set
    var message by mutableStateOf("Belum ada lagu."); private set

    init {
        val audio = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()
        player.setAudioAttributes(audio, true)
        player.setHandleAudioBecomingNoisy(true)
        player.addListener(this)
        viewModelScope.launch {
            while (true) {
                position = player.currentPosition
                duration = player.duration.coerceAtLeast(0L)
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
        val items = songs.map {
            MediaItem.Builder().setUri(it.uri).setMediaId(it.id.toString()).build()
        }
        player.setMediaItems(items, songs.indexOf(song), 0L)
        player.prepare()
        player.play()
    }

    fun toggle() {
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_ENDED) player.seekTo(0L)
            player.prepare()
            player.play()
        }
    }

    fun next() = player.seekToNext()
    fun previous() = player.seekToPrevious()
    fun seek(ms: Long) = player.seekTo(ms)
    fun toggleShuffle() { player.shuffleModeEnabled = !player.shuffleModeEnabled }
    fun cycleRepeat() { player.repeatMode = (player.repeatMode + 1) % 3 }

    override fun onEvents(p: Player, events: Player.Events) {
        playing = p.isPlaying
        shuffle = p.shuffleModeEnabled
        repeat = p.repeatMode
        current = songs.find { it.id.toString() == p.currentMediaItem?.mediaId }
    }

    override fun onPlayerError(error: PlaybackException) {
        message = "Lagu ini tidak bisa diputar."
    }

    override fun onCleared() = player.release()
}
