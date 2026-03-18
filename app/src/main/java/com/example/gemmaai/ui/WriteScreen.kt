package com.example.gemmaai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import com.example.gemmaai.GemmaAIService
import com.example.gemmaai.GemmaAmber
import com.example.gemmaai.GemmaBlue
import com.example.gemmaai.GemmaBorder
import com.example.gemmaai.GemmaCard
import com.example.gemmaai.GemmaDark
import com.example.gemmaai.GemmaPurple
import kotlinx.coroutines.launch

data class WriteMode(val label: String, val icon: ImageVector, val promptTemplate: String, val color: Color)

@Composable
fun WriteScreen() {
    val modes = listOf(
        WriteMode("Email",   Icons.Default.Email,       "Write a professional email about: ",       GemmaBlue),
        WriteMode("Blog",    Icons.Default.Article,     "Write an engaging blog post about: ",      GemmaPurple),
        WriteMode("Story",   Icons.Default.AutoStories, "Write a creative short story about: ",     Color(0xFF4CAF50)),
        WriteMode("Essay",   Icons.Default.School,      "Write a structured essay about: ",         GemmaAmber),
        WriteMode("Poem",    Icons.Default.Favorite,    "Write a beautiful poem about: ",           Color(0xFFE91E63)),
        WriteMode("Caption", Icons.Default.PhotoCamera, "Write a social media caption about: ",     Color(0xFF00BCD4)),
    )
    val tones = listOf("Professional", "Casual", "Funny", "Formal", "Creative", "Inspirational")

    var selectedMode by remember { mutableStateOf(modes[0]) }
    var topic by remember { mutableStateOf("") }
    var tone by remember { mutableStateOf("Professional") }
    var output by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0D1117))
            .verticalScroll(scroll).padding(bottom = 24.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color(0xFF1A1F2E), Color(0xFF0D1117))))
            .padding(20.dp)) {
            Column {
                Text("✍️ AI Writer", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Generate any content — fully offline", fontSize = 13.sp, color = Color(0xFF8B949E))
            }
        }

        Spacer(Modifier.height(8.dp))
        Text("  Choose Type", fontSize = 13.sp, color = Color(0xFF8B949E), modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(10.dp))

        Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            modes.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { mode ->
                        val selected = selectedMode == mode
                        Surface(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { selectedMode = mode },
                            color = if (selected) mode.color.copy(0.2f) else GemmaCard,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(mode.icon, null, tint = if (selected) mode.color else Color(0xFF8B949E), modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(mode.label, fontSize = 13.sp, color = if (selected) mode.color else Color.White,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text("Topic / Description", fontSize = 13.sp, color = Color(0xFF8B949E))
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = topic, onValueChange = { topic = it },
                placeholder = { Text("e.g. Deadline extension request to my manager...", color = Color(0xFF8B949E), fontSize = 13.sp) },
                modifier = Modifier.fillMaxWidth(), minLines = 3, maxLines = 5,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = selectedMode.color, unfocusedBorderColor = GemmaBorder,
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    cursorColor = selectedMode.color, focusedContainerColor = GemmaCard, unfocusedContainerColor = GemmaCard
                ), shape = RoundedCornerShape(12.dp)
            )
        }

        Spacer(Modifier.height(12.dp))
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text("Tone", fontSize = 13.sp, color = Color(0xFF8B949E))
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tones.forEach { t ->
                    FilterChip(selected = tone == t, onClick = { tone = t }, label = { Text(t, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = selectedMode.color.copy(0.25f), selectedLabelColor = selectedMode.color,
                            containerColor = GemmaCard, labelColor = Color(0xFF8B949E)
                        ))
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                if (topic.isBlank() || isGenerating) return@Button
                isGenerating = true; output = ""
                scope.launch {
                    val result = GemmaAIService.generate(
                        systemPrompt = "You are an expert writer. Write high-quality, complete content with a $tone tone.",
                        userMessage = "${selectedMode.promptTemplate}$topic"
                    )
                    output = result; isGenerating = false
                }
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = selectedMode.color),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (isGenerating) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp)); Text("Generating...", fontWeight = FontWeight.Bold)
            } else {
                Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp)); Text("Generate ${selectedMode.label}", fontWeight = FontWeight.Bold)
            }
        }

        if (output.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Surface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), color = GemmaCard, shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Generated ${selectedMode.label}", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = GemmaBorder)
                    Text(output, color = Color(0xFFE6EDF3), fontSize = 14.sp, lineHeight = 22.sp)
                }
            }
        }
    }
}
