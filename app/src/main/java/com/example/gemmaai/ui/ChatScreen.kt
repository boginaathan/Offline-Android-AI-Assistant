package com.example.gemmaai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.gemmaai.GemmaPurple
import com.example.gemmaai.GemmaSurface
import kotlinx.coroutines.launch

data class ChatMessage(val role: String, val content: String)

@Composable
fun ChatScreen() {
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var input by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    var streamingText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, streamingText) {
        val total = messages.size + if (streamingText.isNotEmpty()) 1 else 0
        if (total > 0) listState.animateScrollToItem(total - 1)
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0D1117))) {
        // Header
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Color(0xFF1A1F2E), Color(0xFF0D1117))))
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape)
                        .background(Brush.radialGradient(listOf(GemmaBlue, GemmaPurple))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.SmartToy, null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Gemma Chat", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(CircleShape)
                            .background(if (isGenerating) GemmaBlue else Color(0xFF4CAF50)))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isGenerating) "Generating..." else "On-Device AI", fontSize = 12.sp, color = Color(0xFF8B949E))
                    }
                }
            }
        }

        // Messages
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            if (messages.isEmpty() && streamingText.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(80.dp).clip(CircleShape)
                                .background(Brush.radialGradient(listOf(GemmaBlue.copy(0.3f), GemmaPurple.copy(0.1f)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.SmartToy, null, tint = GemmaBlue, modifier = Modifier.size(40.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("Gemma AI — On Device", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(Modifier.height(8.dp))
                        Text("100% offline · Runs on your phone", fontSize = 14.sp, color = Color(0xFF8B949E))
                    }
                }
            }
            items(messages) { msg -> MessageBubble(msg) }
            if (streamingText.isNotEmpty()) {
                item { MessageBubble(ChatMessage("assistant", streamingText + "▌")) }
            }
        }

        // Input bar
        Surface(color = GemmaSurface, tonalElevation = 8.dp) {
            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Message Gemma...", color = Color(0xFF8B949E)) },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GemmaBlue, unfocusedBorderColor = GemmaBorder,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        cursorColor = GemmaBlue, focusedContainerColor = GemmaCard, unfocusedContainerColor = GemmaCard
                    ),
                    shape = RoundedCornerShape(24.dp), maxLines = 4
                )
                Spacer(Modifier.width(8.dp))
                FloatingActionButton(
                    onClick = {
                        val userText = input.trim()
                        if (userText.isEmpty() || isGenerating) return@FloatingActionButton
                        messages.add(ChatMessage("user", userText))
                        input = ""
                        isGenerating = true
                        streamingText = ""
                        // Build conversation context (last 6 turns)
                        val history = messages.takeLast(6).joinToString("\n") {
                            if (it.role == "user") "User: ${it.content}" else "Assistant: ${it.content}"
                        }
                        GemmaAIService.generateStreaming(
                            systemPrompt = "You are Gemma AI, a helpful and friendly assistant. Be concise and clear.",
                            userMessage = history
                        ) { token, done ->
                            scope.launch {
                                if (done) {
                                    val full = streamingText
                                    streamingText = ""
                                    if (full.isNotEmpty()) messages.add(ChatMessage("assistant", full))
                                    isGenerating = false
                                } else {
                                    streamingText += token
                                }
                            }
                        }
                    },
                    containerColor = if (isGenerating) GemmaPurple else GemmaBlue,
                    modifier = Modifier.size(52.dp), shape = CircleShape
                ) {
                    Icon(if (isGenerating) Icons.Default.Stop else Icons.Default.Send, "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun MessageBubble(msg: ChatMessage) {
    val isUser = msg.role == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isUser) {
            Box(modifier = Modifier.size(32.dp).clip(CircleShape)
                .background(Brush.radialGradient(listOf(GemmaBlue, GemmaPurple))),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.SmartToy, null, tint = Color.White, modifier = Modifier.size(18.dp)) }
            Spacer(Modifier.width(8.dp))
        }
        Surface(
            shape = RoundedCornerShape(
                topStart = 20.dp, topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 20.dp
            ),
            color = if (isUser) GemmaBlue else GemmaCard,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Text(msg.content, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                color = Color.White, fontSize = 15.sp, lineHeight = 22.sp)
        }
        if (isUser) {
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(GemmaPurple),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(18.dp)) }
        }
    }
}
