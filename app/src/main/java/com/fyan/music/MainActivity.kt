package com.fyan.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Column(
                modifier = Modifier.fillMaxSize().background(
                    Brush.linearGradient(
                        listOf(Color(0xFF080A12), Color(0xFF101528), Color(0xFF3B2A7A))
                    )
                ),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("FYAN MUSIC", color = Color.White, fontSize = 32.sp)
                Text("YOUR MUSIC. YOUR WORLD.", color = Color(0xFF36D9D0), fontSize = 14.sp)
            }
        }
    }
}
