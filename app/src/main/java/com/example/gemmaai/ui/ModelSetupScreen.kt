package com.example.gemmaai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gemmaai.GemmaAmber
import com.example.gemmaai.GemmaBlue
import com.example.gemmaai.GemmaBorder
import com.example.gemmaai.GemmaCard
import com.example.gemmaai.GemmaDark

/**
 * Shown when the model file is missing — guides user through one-time setup.
 */
@Composable
fun ModelSetupScreen(errorMessage: String, onRetry: () -> Unit) {
    val steps = listOf(
        Triple("1", "Create Kaggle Account", "Go to kaggle.com and sign up free (or login)"),
        Triple("2", "Visit Model Page", "Search: google/gemma/tfLite/gemma-2b-it-cpu-int4\nor use the URL in the app README"),
        Triple("3", "Accept License", "Click 'Access Model' and accept Google's terms"),
        Triple("4", "Download File", "Download: gemma-2b-it-cpu-int4.bin (~1.3 GB)"),
        Triple("5", "Add to Project", "Place the file in:\napp/src/main/assets/\nThen rebuild & install the app"),
    )

    Column(
        modifier = Modifier.fillMaxSize().background(GemmaDark)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF1A1F2E), GemmaDark)))
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.DownloadForOffline, null, tint = GemmaAmber, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(12.dp))
                Text("One-Time Setup Required", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text("Download the Gemma model to enable offline AI", fontSize = 13.sp, color = Color(0xFF8B949E))
            }
        }

        // Error box
        if (errorMessage.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                color = Color(0xFFFF453A).copy(0.12f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Error, null, tint = Color(0xFFFF453A), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(errorMessage, color = Color(0xFFFF6B6B), fontSize = 13.sp, lineHeight = 20.sp)
                }
            }
        }

        // Why offline card
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            color = GemmaBlue.copy(0.1f), shape = RoundedCornerShape(12.dp)
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WifiOff, null, tint = GemmaBlue, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("100% Offline & Private", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                    Text("Gemma 2B runs entirely on your phone. No internet, no API key, no data ever leaves your device.", color = Color(0xFF8B949E), fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("  Setup Steps", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF8B949E), modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(10.dp))

        steps.forEach { (num, title, desc) ->
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                color = GemmaCard, shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp))
                            .background(GemmaBlue.copy(0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(num, color = GemmaBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(title, fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 14.sp)
                        Text(desc, color = Color(0xFF8B949E), fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Requirements
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            color = GemmaAmber.copy(0.1f), shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, null, tint = GemmaAmber, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Device Requirements", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                }
                Spacer(Modifier.height(8.dp))
                listOf("Android 8.0+ (API 26+)", "~2 GB free RAM", "~1.5 GB storage", "First load: ~10 seconds").forEach {
                    Row(modifier = Modifier.padding(vertical = 2.dp)) {
                        Text("•  ", color = GemmaAmber, fontSize = 13.sp)
                        Text(it, color = Color(0xFF8B949E), fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GemmaBlue),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Refresh, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Retry Loading Model", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))
    }
}
