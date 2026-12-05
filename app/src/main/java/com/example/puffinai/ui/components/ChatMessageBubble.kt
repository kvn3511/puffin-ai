package com.example.puffinai.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puffinai.features.full.chat.ChatMessage
import com.example.puffinai.features.full.chat.ChatRole
import com.example.puffinai.ui.PuffinAITheme

@Composable
fun ChatMessageBubble(
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if(message.isFromUser) {
            Arrangement.End
        } else {
            Arrangement.Start
        }
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if(message.isFromUser) 16.dp else 4.dp,
                bottomEnd = if(message.isFromUser) 4.dp else 16.dp
            ),
            color = if(message.isFromUser) {
                Color(0xFF28638A)
            } else {
                Color(0xFF26292E)
            },
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            if (message.role == ChatRole.ASSISTANT) {
                FadeInText(
                    text = message.content,
                    color = Color.White,
                    modifier = Modifier.padding(12.dp)
                )
            } else {
                Text(
                    text = message.content,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(12.dp),
                    fontSize = 16.sp,
                    lineHeight = 24.sp
                )
            }
        }
    }
}

