package com.example.gemmaai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gemmaai.GemmaBlue
import com.example.gemmaai.GemmaCard
import com.example.gemmaai.GemmaDark
import com.example.gemmaai.GemmaPurple
import com.example.gemmaai.GemmaSurface
import com.example.gemmaai.GemmaTeal

data class Feature(val icon: ImageVector, val title: String, val desc: String, val gradient: List<Color>, val route: String)

@Composable
fun HomeScreen(onNavigate: (String) -> Unit = {}) {
    val features = listOf(
        Feature(Icons.Default.ChatBubble,  "AI Chat",    "Ask anything, get instant answers", listOf(GemmaBlue, Color(0xFF1565C0)), "chat"),
        Feature(Icons.Default.Edit,        "AI Writer",  "Emails, blogs, stories & more",      listOf(GemmaPurple, Color(0xFF4A148C)), "write"),
        Feature(Icons.Default.School,      "Study AI",   "Explain, quiz & flashcards",          listOf(Color(0xFF4CAF50), Color(0xFF1B5E20)), "study"),
        Feature(Icons.Default.Book,        "Journal",    "Write & get AI wellness insights",    listOf(Color(0xFFE91E63), Color(0xFF880E4F)), "journal"),
    )

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0D1117)).verticalScroll(rememberScrollState())
    ) {
        // Hero banner
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF161B22), Color(0xFF0D1117))))
                .padding(20.dp)
        ) {
            Column {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(52.dp).clip(CircleShape)
                            .background(Brush.radialGradient(listOf(GemmaBlue, GemmaPurple))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.SmartToy, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Gemma AI", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("Your offline AI assistant", fontSize = 14.sp, color = Color(0xFF8B949E))
                    }
                }
                Spacer(Modifier.height(16.dp))
                Surface(
                    color = GemmaBlue.copy(0.1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF4CAF50)))
                        Spacer(Modifier.width(8.dp))
                        Text("AI Powered • Always Available • Private", fontSize = 12.sp, color = Color(0xFF8B949E))
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text("  What can I help with?", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF8B949E), modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(12.dp))

        // Feature cards
        Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            features.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { feature ->
                        Surface(
                            modifier = Modifier.weight(1f).height(140.dp).clip(RoundedCornerShape(20.dp))
                                .clickable { onNavigate(feature.route) },
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize()
                                    .background(Brush.linearGradient(
                                        listOf(feature.gradient[0].copy(0.25f), feature.gradient[1].copy(0.1f))
                                    ))
                                    .background(GemmaCard.copy(0.6f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Box(
                                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                                            .background(Brush.linearGradient(feature.gradient)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(feature.icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(feature.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(feature.desc, color = Color(0xFF8B949E), fontSize = 11.sp, lineHeight = 16.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Quick tips
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            color = GemmaCard, shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.TipsAndUpdates, null, tint = GemmaTeal, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Quick Tips", fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(Modifier.height(10.dp))
                listOf(
                    "💬 Chat — Ask any question in natural language",
                    "✍️ Write — Choose a format, describe your topic",
                    "🎓 Study — Paste text to explain or quiz yourself",
                    "📔 Journal — Log your mood and get AI insights"
                ).forEach { tip ->
                    Text(tip, fontSize = 13.sp, color = Color(0xFF8B949E), modifier = Modifier.padding(vertical = 3.dp))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
