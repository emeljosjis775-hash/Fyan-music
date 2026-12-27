package com.fyan.music.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fyan.music.ui.*
import java.util.Calendar

private fun greeting() = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 4..10 -> "Selamat pagi"
    in 11..14 -> "Selamat siang"
    in 15..17 -> "Selamat sore"
    else -> "Selamat malam"
}

@Composable
private fun Page(title: String, subtitle: String, sections: List<Pair<String, String>>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp, 24.dp, 20.dp, 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(title, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Cyan, fontSize = 14.sp)
        }
        items(sections) { (name, info) ->
            GlassCard {
                Text(name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(info, color = Muted, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun HomeScreen() = Page(
    "FYAN MUSIC", greeting(),
    listOf(
        "Baru diputar" to "Belum ada lagu yang diputar.",
        "Baru ditambahkan" to "Lagu dari HP akan muncul setelah pemindai dibuat.",
        "Playlist kamu" to "Belum ada playlist.",
        "Lagu favorit" to "Belum ada favorit."
    )
)

@Composable
fun DiscoverScreen() = Page(
    "Discover", "Musik online",
    listOf("Belum tersambung" to "Katalog online legal akan dipasang di Tahap 9.")
)

@Composable
fun LibraryScreen() = Page(
    "Library", "Koleksi di HP",
    listOf("Lagu, album, artis" to "Pemindai musik lokal dibuat di Tahap 4.")
)

@Composable
fun ProfileScreen() = Page(
    "Profile", "Statistik dan pengaturan",
    listOf(
        "Music Streak" to "0 hari. Penghitungan dimulai di Tahap 10.",
        "Tentang" to "FYAN MUSIC 0.2\nYOUR MUSIC. YOUR WORLD."
    )
)
