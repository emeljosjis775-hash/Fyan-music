package com.fyan.music.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fyan.music.player.PlayerViewModel
import com.fyan.music.ui.*

private fun time(ms: Long) = "%d:%02d".format(ms / 60000, ms / 1000 % 60)

@Composable
fun MiniPlayer(vm: PlayerViewModel, onOpen: () -> Unit) {
    val song = vm.current ?: return
    GlassCard(Modifier.padding(horizontal = 16.dp).clickable(onClick = onOpen)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            vm.art?.let {
                Image(it, null, Modifier.size(44.dp), contentScale = ContentScale.Crop)
                Spacer(Modifier.width(10.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(song.title, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.artist, color = Muted, fontSize = 12.sp, maxLines = 1)
            }
            TextButton(onClick = vm::toggle) { Text(if (vm.playing) "⏸" else "▶", fontSize = 22.sp) }
            TextButton(onClick = { vm.next() }) { Text("⏭") }
        }
        LinearProgressIndicator(
            progress = { vm.position.toFloat() / vm.duration.coerceAtLeast(1L) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun FullPlayer(vm: PlayerViewModel, onClose: () -> Unit) {
    val song = vm.current
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TextButton(onClick = onClose) { Text("⌄ Tutup") }
        vm.art?.let {
            Image(it, "Sampul", Modifier.size(260.dp), contentScale = ContentScale.Crop)
        } ?: Text("♫", color = Cyan, fontSize = 120.sp)
        Spacer(Modifier.height(20.dp))
        Text(song?.title ?: "Belum ada lagu", color = Color.White, fontSize = 22.sp, maxLines = 2)
        Text(song?.artist ?: "", color = Muted)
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
        Text("${time(vm.position)} / ${time(vm.duration)}", color = Muted)
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { vm.previous() }) { Text("⏮", fontSize = 28.sp) }
            TextButton(onClick = vm::toggle) { Text(if (vm.playing) "⏸" else "▶", fontSize = 40.sp) }
            TextButton(onClick = { vm.next() }) { Text("⏭", fontSize = 28.sp) }
        }
        TextButton(onClick = vm::toggleShuffle) { Text(if (vm.shuffle) "Acak: nyala" else "Acak: mati") }
        TextButton(onClick = vm::cycleRepeat) {
            Text(listOf("Ulang: mati", "Ulang satu", "Ulang semua")[vm.repeat])
        }
        TextButton(onClick = vm::cycleSpeed) { Text("Kecepatan ${vm.speed}x") }
    }
}
