package com.example.puffinai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.Mic
import com.example.puffinai.R

enum class AgentFeature(val feature: String, val desc: String) {
    CALENDAR_SCHEDULER("Schedule my week", "Reads your calendar, finds gaps"),
    EMAIL_CREATOR("Draft an email", "From a few bullet points"),
    VOICE_ASSISTANT("Voice note to summary", "Record, transcribe, bullet points")
}

@Composable
fun AgentScreen(
    modifier: Modifier = Modifier,
    onEmailDraftClick: () -> Unit,
    onScheduleClick: () -> Unit,
    onVoiceNoteClick: () -> Unit,
) {

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Image(
            painter = painterResource(R.drawable.puffin_ai_with_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .size(60.dp)
        )
        Text(
            text = "What do you need done?",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier.padding(top = 40.dp),
            fontSize = 24.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Describe it in your own words — Puffin will plan the steps and ask before acting.",
            style = MaterialTheme.typography.titleMedium,
            color = Color.Gray,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(32.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AgentFeature.entries.forEach { tab ->
                AgentCard(
                    agentFeature = tab,
                    onClick = when (tab) {
                        AgentFeature.EMAIL_CREATOR -> onEmailDraftClick
                        AgentFeature.VOICE_ASSISTANT -> onVoiceNoteClick
                        AgentFeature.CALENDAR_SCHEDULER -> onScheduleClick
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentCard(
    modifier: Modifier = Modifier,
    agentFeature: AgentFeature,
    onClick: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp),
        border = BorderStroke(0.05.dp, color = Color.Gray))
    {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF26292E))
                .padding(start = 20.dp, end = 24.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.Icon(
                imageVector = when(agentFeature) {
                    AgentFeature.CALENDAR_SCHEDULER -> Icons.Default.DateRange
                    AgentFeature.EMAIL_CREATOR -> Icons.Default.Email
                    AgentFeature.VOICE_ASSISTANT -> Mic
                },
                contentDescription = "Schedule week icon",
                tint = Color(0xFF28638A)
            )
            Spacer(modifier = Modifier.padding(end = 16.dp))
            Column() {
                Text(
                    text = agentFeature.feature,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = agentFeature.desc,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.weight(1F))
            androidx.compose.material3.Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "Proceed",
                tint = Color.Gray
            )
        }
    }
}
