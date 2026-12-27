package com.fyan.music.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val DeepBlack = Color(0xFF080A12)
val Purple = Color(0xFF8157FF)
val Blue = Color(0xFF328BFF)
val Cyan = Color(0xFF36D9D0)
val Pink = Color(0xFFE38AFF)
val Muted = Color(0xFFB4BAD6)

@Composable
fun AuroraBackground(content: @Composable BoxScope.() -> Unit) {
    val move by rememberInfiniteTransition(label = "aurora").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000), RepeatMode.Reverse),
        label = "move"
    )
    Box(
        Modifier.fillMaxSize().background(DeepBlack).drawBehind {
            fun glow(color: Color, x: Float, y: Float) {
                val center = Offset(size.width * x, size.height * y)
                val radius = size.width * 0.9f
                drawCircle(
                    Brush.radialGradient(
                        listOf(color.copy(alpha = 0.38f), Color.Transparent), center, radius
                    ),
                    radius, center
                )
            }
            glow(Purple, 0.1f + move * 0.4f, 0.1f)
            glow(Blue, 1f - move * 0.3f, 0.45f)
            glow(Cyan, 0.2f, 0.95f - move * 0.2f)
            glow(Pink, 0.95f, 0.85f + move * 0.1f)
        },
        content = content
    )
}

@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier.fillMaxWidth()
            .background(Color.White.copy(alpha = 0.08f), shape)
            .border(1.dp, Color.White.copy(alpha = 0.18f), shape)
            .padding(20.dp),
        content = content
    )
}
