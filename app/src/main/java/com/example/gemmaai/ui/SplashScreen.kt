package com.example.gemmaai.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gemmaai.GemmaAIService
import com.example.gemmaai.GemmaBlue
import com.example.gemmaai.GemmaCard
import com.example.gemmaai.GemmaDark
import com.example.gemmaai.GemmaPurple
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onReady: () -> Unit, onError: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var status by remember { mutableStateOf("Initializing Gemma AI...") }
    var progress by remember { mutableStateOf(0f) }
    var hasError by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    val pulse = rememberInfiniteTransition(label = "pulse")
    val scale by pulse.animateFloat(
        initialValue = 0.9f, targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse), label = "scale"
    )

    LaunchedEffect(Unit) {
        scope.launch {
            status = "Loading on-device model..."; progress = 0.2f
            val ok = GemmaAIService.initialize(context)
            if (ok) {
                status = "Gemma AI ready!"; progress = 1f
                kotlinx.coroutines.delay(500)
                onReady()
            } else {
                hasError = true
                errorMsg = GemmaAIService.getInitError() ?: "Unknown error"
                onError(errorMsg)
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.radialGradient(listOf(Color(0xFF161B22), GemmaDark))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(100.dp).scale(scale).clip(CircleShape)
                    .background(Brush.radialGradient(listOf(GemmaBlue, GemmaPurple))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.SmartToy, null, tint = Color.White, modifier = Modifier.size(52.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text("Gemma AI", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text("Offline • Private • On-Device", fontSize = 14.sp, color = Color(0xFF8B949E))
            Spacer(Modifier.height(40.dp))
            if (!hasError) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.width(240.dp).clip(RoundedCornerShape(8.dp)),
                    color = GemmaBlue,
                    trackColor = GemmaCard
                )
                Spacer(Modifier.height(12.dp))
                Text(status, fontSize = 13.sp, color = Color(0xFF8B949E))
            }
        }
    }
}
