package com.example.puffinai.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puffinai.features.full.chat.ChatRole
import com.example.puffinai.icons.crop_square
import com.example.puffinai.ui.components.ChatMessageBubble
import com.example.puffinai.ui.components.ThinkingIndicator
import com.example.puffinai.ui.viewmodels.ChatUiState
import com.example.puffinai.ui.viewmodels.ChatViewModel
import kotlinx.coroutines.launch
import com.example.puffinai.tier.DeviceTier
import com.example.puffinai.ui.components.PuffinModel

@Composable
fun ChatScreen(
    chatViewModel: ChatViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val messages by chatViewModel.messages.collectAsState()
    val uiState by chatViewModel.uiState.collectAsState()
    val currentTier by chatViewModel.currentTier.collectAsState()

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(messages.size, messages.lastOrNull()?.content) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D0E))
    ) {
        ChatHeader(
            currentTier = currentTier,
            onBack = onBack,
            onClear = { chatViewModel.clearConversation() }
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { message ->
                if (message.role == ChatRole.ASSISTANT && message.content.isBlank() &&
                    uiState == ChatUiState.Generating
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        ThinkingIndicator(modifier = Modifier.padding(start = 4.dp))
                    }
                } else {
                    ChatMessageBubble(message = message)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "Puffin runs fully on your device and can make mistakes — especially with specific facts.",
            fontSize = 11.sp,
            color = Color(0xFF6E6E73),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)
        )

        ChatInputBar(
            value = inputText,
            onValueChange = { inputText = it },
            onSend = {
                if (inputText.isNotBlank()) {
                    chatViewModel.sendMessage(inputText)
                    inputText = ""
                    scope.launch {
                        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
                    }
                }
            },
            onStop = {
                chatViewModel.stopGeneration()
            },
            enabled = uiState != ChatUiState.Generating
        )
    }
}

@Composable
private fun ChatHeader(
    currentTier: DeviceTier = DeviceTier.TIER_0,
    onBack: () -> Unit,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(Color(0xFF141618), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text("Puffin", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text("${PuffinModel.fromTier(currentTier).model} · On-device", color = Color(0xFF6E6E73), fontSize = 11.sp)
        }
        Spacer(Modifier.weight(1f))
        TextButton(onClick = onClear) {
            Text("Clear", color = Color(0xFF6E6E73), fontSize = 12.sp)
        }
    }
}

@Composable
private fun ChatInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit,
    enabled: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
                .background(Color(0xFF141618), RoundedCornerShape(20.dp)),
            placeholder = { Text("Message Puffin...", color = Color(0xFF6E6E73)) },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF141618),
                unfocusedContainerColor = Color(0xFF141618),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = Color(0xFF28638A),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(20.dp),
            singleLine = false,
            maxLines = 4
        )
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(Color(0xFF28638A), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = if(enabled) onSend else onStop,
                enabled = if (enabled) value.isNotBlank() else true,
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = if (enabled) Icons.Default.Send else crop_square,
                    contentDescription = if (enabled) "Send" else "Stop",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

