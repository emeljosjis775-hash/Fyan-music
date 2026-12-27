package com.fyan.music.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fyan.music.player.PlayerViewModel
import com.fyan.music.ui.*

private fun time(ms: Long) = "%d:%02d".format(ms / 60000, ms / 1000 % 60)

@Composable
fun MusicLibrary(vm: PlayerViewModel) {
    val permission = if (Build.VERSION.SDK_INT >= 33)
        Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
    val context = LocalContext.current
    var allowed by remember {
        mutableStateOf(context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED)
    }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        allowed = it
    }
    var search by remember { mutableStateOf("") }
    LaunchedEffect(allowed) { if (allowed) vm.scan() }

    Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp)) {
        Text("Library", color = Color.White, fontSize = 30.sp)
        if (!allowed) {
            Text("Izinkan akses audio untuk menampilkan lagu di HP.", color = Muted)
            Button(onClick = { ask.launch(permission) }) { Text("Izinkan akses lagu") }
            return@Column
        }
        OutlinedTextField(
            value = search, onValueChange = { search = it },
            label = { Text("Cari judul atau artis") },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        if (vm.message.isNotEmpty()) Text(vm.message, color = Cyan)
        val shown = vm.songs.filter {
            it.title.contains(search, true) || it.artist.contains(search, true)
        }
        LazyColumn(Modifier.weight(1f)) {
            items(shown, key = { it.id }) { song ->
                Column(Modifier.fillMaxWidth().clickable { vm.play(song) }.padding(vertical = 10.dp)) {
                    Text(
                        song.title, color = if (song == vm.current) Cyan else Color.White,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(song.artist, color = Muted, fontSize = 12.sp, maxLines = 1)
                }
            }
        }
        vm.current?.let { song ->
            GlassCard {
                Text(song.title, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                var drag by remember { mutableStateOf<Float?>(null) }
                Slider(
                    value = drag ?: vm.position.toFloat(),
                    valueRange = 0f..vm.duration.coerceAtLeast(1L).toFloat(),
                    onValueChange = { drag = it },
                    onValueChangeFinished = {
                        drag?.let { vm.seek(it.toLong()) }
                        drag = null
                    }
                )
                Text("${time(vm.position)} / ${time(vm.duration)}", color = Muted, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = vm::toggleShuffle) {
                        Text("🔀", color = Color.White, fontSize = if (vm.shuffle) 22.sp else 14.sp)
                    }
                    TextButton(onClick = { vm.previous() }) { Text("⏮") }
                    TextButton(onClick = vm::toggle) { Text(if (vm.playing) "⏸" else "▶", fontSize = 24.sp) }
                    TextButton(onClick = { vm.next() }) { Text("⏭") }
                    TextButton(onClick = vm::cycleRepeat) {
                        Text(listOf("Ulang: off", "Ulang 1", "Ulang semua")[vm.repeat], fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
