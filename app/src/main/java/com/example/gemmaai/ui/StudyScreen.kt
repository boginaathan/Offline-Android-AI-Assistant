package com.example.gemmaai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.gemmaai.GemmaBlue
import com.example.gemmaai.GemmaBorder
import com.example.gemmaai.GemmaCard
import com.example.gemmaai.GemmaDark
import com.example.gemmaai.GemmaPurple
import com.example.gemmaai.GemmaTeal
import kotlinx.coroutines.launch

data class StudyTool(val label: String, val icon: ImageVector, val color: Color, val prompt: String)

@Composable
fun StudyScreen() {
    val tools = listOf(
        StudyTool("Explain",    Icons.Default.Lightbulb,  GemmaBlue,           "Explain this clearly with simple examples: "),
        StudyTool("Summarize",  Icons.Default.Summarize,  GemmaPurple,         "Give a concise summary with key bullet points of: "),
        StudyTool("Quiz Me",    Icons.Default.Quiz,       Color(0xFF4CAF50),   "Create 5 multiple-choice quiz questions about: "),
        StudyTool("Mind Map",   Icons.Default.AccountTree,GemmaTeal,           "Create a structured mind map outline for: "),
        StudyTool("Flashcards", Icons.Default.Style,      Color(0xFFFFB300),   "Generate 5 Q&A flashcards for studying: "),
        StudyTool("Homework",   Icons.Default.Assignment, Color(0xFFE91E63),   "Solve this step by step and explain each step: "),
    )

    var selectedTool by remember { mutableStateOf(tools[0]) }
    var topic by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0D1117)).verticalScroll(scroll).padding(bottom = 24.dp)) {
        Box(modifier = Modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color(0xFF1A1F2E), Color(0xFF0D1117))))
            .padding(20.dp)) {
            Column {
                Text("🎓 Study AI", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Your personal AI tutor — fully offline", fontSize = 13.sp, color = Color(0xFF8B949E))
            }
        }

        Spacer(Modifier.height(8.dp))
        Text("  Study Tools", fontSize = 13.sp, color = Color(0xFF8B949E), modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(10.dp))

        Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            tools.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { tool ->
                        val selected = selectedTool == tool
                        Surface(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable { selectedTool = tool },
                            color = if (selected) tool.color.copy(0.2f) else GemmaCard, shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(tool.icon, null, tint = tool.color, modifier = Modifier.size(26.dp))
                                Spacer(Modifier.height(6.dp))
                                Text(tool.label, fontSize = 12.sp, color = if (selected) tool.color else Color.White,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text("Enter Topic or Question", fontSize = 13.sp, color = Color(0xFF8B949E))
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = topic, onValueChange = { topic = it },
                placeholder = { Text("e.g. Photosynthesis, Newton's laws...", color = Color(0xFF8B949E), fontSize = 13.sp) },
                modifier = Modifier.fillMaxWidth(), minLines = 3, maxLines = 6,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = selectedTool.color, unfocusedBorderColor = GemmaBorder,
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    cursorColor = selectedTool.color, focusedContainerColor = GemmaCard, unfocusedContainerColor = GemmaCard
                ), shape = RoundedCornerShape(12.dp)
            )
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                if (topic.isBlank() || isGenerating) return@Button
                isGenerating = true; output = ""
                scope.launch {
                    output = GemmaAIService.generate(
                        systemPrompt = "You are an expert AI tutor. Provide clear, well-structured, student-friendly answers.",
                        userMessage = "${selectedTool.prompt}$topic"
                    )
                    isGenerating = false
                }
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = selectedTool.color), shape = RoundedCornerShape(12.dp)
        ) {
            if (isGenerating) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp)); Text("Thinking...", fontWeight = FontWeight.Bold)
            } else {
                Icon(selectedTool.icon, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp)); Text(selectedTool.label, fontWeight = FontWeight.Bold)
            }
        }

        if (output.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Surface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), color = GemmaCard, shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(selectedTool.icon, null, tint = selectedTool.color, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(selectedTool.label + " Result", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = GemmaBorder)
                    Text(output, color = Color(0xFFE6EDF3), fontSize = 14.sp, lineHeight = 22.sp)
                }
            }
        }
    }
}
