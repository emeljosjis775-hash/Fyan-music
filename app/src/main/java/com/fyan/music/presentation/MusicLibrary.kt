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

    Column(Modifier.fillMaxSize().padding(16.dp)) {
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
                        song.title, color = if (song.id == vm.current?.id) Cyan else Color.White,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(song.artist, color = Muted, fontSize = 12.sp, maxLines = 1)
                }
            }
        }
    }
}
