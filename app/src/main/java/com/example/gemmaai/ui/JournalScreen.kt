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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gemmaai.GemmaAIService
import com.example.gemmaai.GemmaBlue
import com.example.gemmaai.GemmaBorder
import com.example.gemmaai.GemmaCard
import com.example.gemmaai.GemmaDark
import com.example.gemmaai.GemmaPurple
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class Mood(val emoji: String, val label: String, val color: Color)

@Composable
fun JournalScreen() {
    val moods = listOf(
        Mood("😄", "Great",    Color(0xFF4CAF50)),
        Mood("😊", "Good",     Color(0xFF8BC34A)),
        Mood("😐", "Okay",     Color(0xFFFFB300)),
        Mood("😔", "Low",      Color(0xFFFF7043)),
        Mood("😢", "Sad",      Color(0xFFE91E63)),
        Mood("😤", "Stressed", Color(0xFFEF5350)),
    )
    var selectedMood by remember { mutableStateOf<Mood?>(null) }
    var journalText by remember { mutableStateOf("") }
    var aiInsight by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()
    val today = remember { SimpleDateFormat("EEEE, MMM d yyyy", Locale.getDefault()).format(Date()) }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0D1117)).verticalScroll(scroll).padding(bottom = 24.dp)) {
        Box(modifier = Modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color(0xFF1A1F2E), Color(0xFF0D1117)))).padding(20.dp)) {
            Column {
                Text("📔 Daily Journal", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(today, fontSize = 13.sp, color = Color(0xFF8B949E))
            }
        }

        Spacer(Modifier.height(8.dp))
        Text("  How are you feeling today?", fontSize = 14.sp, color = Color(0xFFE6EDF3), fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            moods.forEach { mood ->
                val selected = selectedMood == mood
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { selectedMood = mood }) {
                    Box(modifier = Modifier.size(if (selected) 58.dp else 50.dp).clip(CircleShape)
                        .background(if (selected) mood.color.copy(0.25f) else GemmaCard),
                        contentAlignment = Alignment.Center) { Text(mood.emoji, fontSize = if (selected) 26.sp else 22.sp) }
                    Spacer(Modifier.height(4.dp))
                    Text(mood.label, fontSize = 10.sp, color = if (selected) mood.color else Color(0xFF8B949E),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text("Write your thoughts", fontSize = 13.sp, color = Color(0xFF8B949E))
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = journalText, onValueChange = { journalText = it },
                placeholder = { Text("What happened today? How do you feel?", color = Color(0xFF8B949E), fontSize = 13.sp) },
                modifier = Modifier.fillMaxWidth(), minLines = 6, maxLines = 12,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = selectedMood?.color ?: GemmaBlue, unfocusedBorderColor = GemmaBorder,
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    cursorColor = selectedMood?.color ?: GemmaBlue, focusedContainerColor = GemmaCard, unfocusedContainerColor = GemmaCard
                ), shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text("${journalText.length} characters", fontSize = 11.sp, color = Color(0xFF8B949E), modifier = Modifier.align(Alignment.End))
        }

        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    if (journalText.isBlank() || isGenerating) return@Button
                    isGenerating = true; aiInsight = ""
                    val moodCtx = selectedMood?.let { "Mood: ${it.label} ${it.emoji}. " } ?: ""
                    scope.launch {
                        aiInsight = GemmaAIService.generate(
                            systemPrompt = "You are a compassionate AI wellness coach. Provide warm, empathetic insights and gentle, actionable suggestions.",
                            userMessage = "${moodCtx}Journal entry: \"$journalText\"\n\nGive a warm reflection and 2-3 suggestions."
                        )
                        isGenerating = false
                    }
                },
                modifier = Modifier.weight(1f).height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = selectedMood?.color ?: GemmaPurple),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.Psychology, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp)); Text("AI Insight", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            OutlinedButton(
                onClick = {
                    if (journalText.isBlank() || isGenerating) return@OutlinedButton
                    isGenerating = true; aiInsight = ""
                    scope.launch {
                        aiInsight = GemmaAIService.generate(
                            systemPrompt = "You are a journaling assistant.",
                            userMessage = "Summarize this journal entry in 3 bullet points:\n\"$journalText\""
                        )
                        isGenerating = false
                    }
                },
                modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF8B949E))
            ) {
                Icon(Icons.Default.Summarize, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp)); Text("Summarize", fontSize = 14.sp)
            }
        }

        if (aiInsight.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Surface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), color = GemmaCard, shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(36.dp).clip(CircleShape)
                            .background(Brush.radialGradient(listOf(GemmaPurple.copy(0.5f), GemmaBlue.copy(0.2f)))),
                            contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Psychology, null, tint = GemmaPurple, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("AI Wellness Insight", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                            Text("Personalized for you", fontSize = 11.sp, color = Color(0xFF8B949E))
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = GemmaBorder)
                    Text(aiInsight, color = Color(0xFFE6EDF3), fontSize = 14.sp, lineHeight = 22.sp)
                }
            }
        }
    }
}
