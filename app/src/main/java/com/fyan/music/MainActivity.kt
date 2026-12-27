package com.fyan.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.fyan.music.navigation.FloatingNav
import com.fyan.music.player.PlayerViewModel
import com.fyan.music.presentation.*
import com.fyan.music.ui.AuroraBackground
import com.fyan.music.ui.Purple

class MainActivity : ComponentActivity() {
    private val vm: PlayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0),
            navigationBarStyle = SystemBarStyle.dark(0)
        )
        setContent {
            var tab by rememberSaveable { mutableIntStateOf(0) }
            var full by rememberSaveable { mutableStateOf(false) }
            BackHandler(full) { full = false }
            MaterialTheme(colorScheme = darkColorScheme(primary = Purple)) {
                AuroraBackground {
                    Crossfade(full, Modifier.safeDrawingPadding(), label = "player") { open ->
                        if (open) {
                            FullPlayer(vm) { full = false }
                        } else {
                            Column(Modifier.fillMaxSize()) {
                                Box(Modifier.weight(1f)) {
                                    when (tab) {
                                        0 -> HomeScreen()
                                        1 -> DiscoverScreen()
                                        2 -> MusicLibrary(vm)
                                        else -> ProfileScreen()
                                    }
                                }
                                MiniPlayer(vm) { full = true }
                                FloatingNav(tab, { tab = it })
                            }
                        }
                    }
                }
            }
        }
    }
}
