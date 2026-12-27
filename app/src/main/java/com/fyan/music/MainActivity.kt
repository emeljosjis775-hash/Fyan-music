package com.fyan.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.fyan.music.navigation.FloatingNav
import com.fyan.music.presentation.*
import com.fyan.music.ui.AuroraBackground

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0),
            navigationBarStyle = SystemBarStyle.dark(0)
        )
        setContent {
            var tab by rememberSaveable { mutableIntStateOf(0) }
            AuroraBackground {
                Box(Modifier.fillMaxSize().safeDrawingPadding()) {
                    Crossfade(tab, label = "page") { page ->
                        when (page) {
                            0 -> HomeScreen()
                            1 -> DiscoverScreen()
                            2 -> LibraryScreen()
                            else -> ProfileScreen()
                        }
                    }
                    FloatingNav(tab, { tab = it }, Modifier.align(Alignment.BottomCenter))
                }
            }
        }
    }
}
