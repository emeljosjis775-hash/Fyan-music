package com.fyan.music.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fyan.music.ui.*

private val tabs = listOf("⌂" to "Home", "◎" to "Discover", "♫" to "Library", "☺" to "Profile")

@Composable
fun FloatingNav(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(32.dp)
    Row(
        modifier.padding(16.dp).fillMaxWidth()
            .background(Color(0xE6101528), shape)
            .border(1.dp, Color.White.copy(alpha = 0.2f), shape)
            .padding(6.dp)
    ) {
        tabs.forEachIndexed { index, (icon, label) ->
            val active = index == selected
            val fill by animateColorAsState(
                if (active) Purple.copy(alpha = 0.55f) else Color.Transparent, label = "tab"
            )
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(26.dp)).background(fill)
                    .selectable(active, role = Role.Tab) { onSelect(index) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(icon, color = if (active) Color.White else Muted, fontSize = 20.sp)
                Text(label, color = if (active) Color.White else Muted, fontSize = 11.sp)
            }
        }
    }
}
