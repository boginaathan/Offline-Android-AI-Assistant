package com.example.gemmaai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import com.example.gemmaai.navigation.BottomNav

val GemmaBlue    = Color(0xFF4F8EF7)
val GemmaPurple  = Color(0xFF7C4DFF)
val GemmaTeal    = Color(0xFF00BCD4)
val GemmaGreen   = Color(0xFF4CAF50)
val GemmaAmber   = Color(0xFFFFB300)
val GemmaPink    = Color(0xFFE91E63)
val GemmaDark    = Color(0xFF0D1117)
val GemmaSurface = Color(0xFF161B22)
val GemmaCard    = Color(0xFF21262D)
val GemmaBorder  = Color(0xFF30363D)

private val DarkColors = darkColorScheme(
    primary        = GemmaBlue,
    secondary      = GemmaPurple,
    tertiary       = GemmaTeal,
    background     = GemmaDark,
    surface        = GemmaSurface,
    surfaceVariant = GemmaCard,
    onPrimary      = Color.White,
    onSecondary    = Color.White,
    onBackground   = Color(0xFFE6EDF3),
    onSurface      = Color(0xFFE6EDF3),
    outline        = GemmaBorder
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(colorScheme = DarkColors) {
                BottomNav()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        GemmaAIService.release()
    }
}
