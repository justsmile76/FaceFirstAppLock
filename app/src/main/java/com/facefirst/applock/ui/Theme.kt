package com.facefirst.applock.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val Brand = Color(0xFF5B3DF5)
val BrandAccent = Color(0xFF00C2A8)
private val BrandPink = Color(0xFFB23DF5)

private val Light = lightColorScheme(
    primary = Brand, onPrimary = Color.White,
    primaryContainer = Color(0xFFE8E2FF), onPrimaryContainer = Color(0xFF2A1A8F),
    secondary = BrandAccent, onSecondary = Color.White,
    secondaryContainer = Color(0xFFD3F7F0), onSecondaryContainer = Color(0xFF00473E),
    tertiary = Color(0xFFFF6B4A),
    background = Color(0xFFF7F5FF), surface = Color(0xFFF7F5FF), onSurface = Color(0xFF1B1730),
    surfaceVariant = Color(0xFFE9E5F7), outlineVariant = Color(0xFFC9C3E3),
    error = Color(0xFFE5334B),
)
private val Dark = darkColorScheme(
    primary = Color(0xFF9D8CFF), onPrimary = Color(0xFF1B0F66),
    primaryContainer = Color(0xFF34298A), onPrimaryContainer = Color(0xFFE8E2FF),
    secondary = Color(0xFF3DE0C6), onSecondary = Color(0xFF00382F),
    secondaryContainer = Color(0xFF0A4D43), onSecondaryContainer = Color(0xFFD3F7F0),
    tertiary = Color(0xFFFF8F75),
    background = Color(0xFF110F1F), surface = Color(0xFF110F1F), onSurface = Color(0xFFEDE9FF),
    surfaceVariant = Color(0xFF2A2640), outlineVariant = Color(0xFF4A4468),
    error = Color(0xFFFF6B7E),
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) Dark else Light,
        shapes = Shapes(
            small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(24.dp),
        ),
        content = content,
    )
}

/** Degrade zeminli, çizilmiş kilit rozeti (ek ikon kütüphanesi gerektirmez). */
@Composable
fun LockBadge(size: Dp = 72.dp) {
    Canvas(Modifier.size(size)) {
        val s = this.size.minDimension
        drawRoundRect(
            Brush.linearGradient(listOf(Brand, BrandPink, BrandAccent)),
            cornerRadius = CornerRadius(s * 0.3f),
        )
        val stroke = s * 0.07f
        val bw = s * 0.42f; val bh = s * 0.3f
        val left = (s - bw) / 2; val top = s * 0.47f
        // kilit kolu
        drawArc(
            Color.White, 180f, 180f, false,
            topLeft = Offset(left + bw * 0.14f, top - bh * 0.62f), size = Size(bw * 0.72f, bh * 1.0f),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
        drawRoundRect(Color.White, Offset(left, top), Size(bw, bh), CornerRadius(s * 0.06f))
        drawCircle(Brand, s * 0.04f, Offset(s / 2, top + bh * 0.45f))
    }
}
