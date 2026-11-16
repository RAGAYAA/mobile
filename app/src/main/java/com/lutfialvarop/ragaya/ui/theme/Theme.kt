package com.lutfialvarop.ragaya.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = RagayaNeutral,      // Warna utama menjadi terang di Dark Mode
    secondary = RagayaSecondary,
    tertiary = RagayaTertiary,

    // Override warna default
    background = RagayaDarkBackground,   // Background utama menjadi gelap (#1C1A17)
    surface = Color(0xFF2A2825),  // Background komponen (Card, BottomNav) menjadi abu-abu gelap
    onPrimary = RagayaPrimary,    // Teks/Ikon di atas warna primary menjadi gelap
    onBackground = RagayaNeutral, // Teks di atas background menjadi terang
    onSurface = RagayaNeutral,    // Teks di atas surface menjadi terang

    surfaceVariant = Color(0xFF3B3835), // Untuk warna latar filter/chip
    onSurfaceVariant = Color.LightGray  // Untuk warna teks/ikon yang tidak aktif
)

private val LightColorScheme = lightColorScheme(
    primary = RagayaPrimary,      // Warna utama menjadi gelap (#1C1A17) di Light Mode
    secondary = RagayaSecondary,
    tertiary = RagayaTertiary,

    // Override warna default
    background = RagayaLightBackground,   // Background utama menjadi krem (#F2EFEA)
    surface = Color.White,  // Background komponen (Card, BottomNav) menjadi putih
    onPrimary = RagayaNeutral,    // Teks/Ikon di atas warna primary menjadi terang
    onBackground = RagayaPrimary, // Teks di atas background menjadi gelap
    onSurface = RagayaPrimary,    // Teks di atas surface menjadi gelap

    surfaceVariant = Color(0xFFE5E2DD), // Untuk warna latar filter/chip
    onSurfaceVariant = Color.DarkGray   // Untuk warna teks/ikon yang tidak aktif
)

@Composable
fun RAGAYATheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

fun Modifier.figmaShadow(
    color: Color = Color.Black,
    alpha: Float = 0.03f, // Coba naikkan ini jadi 0.10f jika masih terlalu tipis
    blurRadius: Dp = 12.dp,
    offsetX: Dp = 0.dp,
    offsetY: Dp = (-2).dp,
) = this.drawBehind {
    val shadowColor = android.graphics.Color.argb(
        (alpha * 255).toInt(),
        (color.red * 255).toInt(),
        (color.green * 255).toInt(),
        (color.blue * 255).toInt()
    )

    this.drawIntoCanvas {
        val paint = Paint()
        val frameworkPaint = paint.asFrameworkPaint()

        // PERBAIKAN DI SINI: Gunakan warna solid (White) agar bayangan mau dirender oleh sistem.
        // Jangan khawatir, warna putih ini akan tertutup oleh background Bottom Nav Anda.
        frameworkPaint.color = android.graphics.Color.WHITE

        frameworkPaint.setShadowLayer(
            blurRadius.toPx(),
            offsetX.toPx(),
            offsetY.toPx(),
            shadowColor
        )

        it.drawRect(
            0f,
            0f,
            this.size.width,
            this.size.height,
            paint
        )
    }
}