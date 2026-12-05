package com.example.puffinai.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puffinai.data.local.AutomationLogEntity
import com.example.puffinai.ui.components.ChatCard
import com.example.puffinai.ui.components.FeatureGrid
import com.example.puffinai.ui.components.ModelCard
import com.example.puffinai.ui.components.NotificationLogCard
import com.example.puffinai.ui.components.PuffinFeatureTab
import com.example.puffinai.ui.viewmodels.NotificationLogViewModel
import com.example.puffinai.R
import com.example.puffinai.tier.DeviceTier
import com.example.puffinai.ui.components.PuffinModel

@Composable
fun HomeScreen(
    viewModel: NotificationLogViewModel,
    modifier: Modifier = Modifier,
    onChatClick: () -> Unit
) {
    val logs by viewModel.logs.collectAsState()
    val currentTier by viewModel.currentTier.collectAsState()

    HomeScreenContent(
        recentLogs = logs.take(3),
        currentTier = currentTier,
        onDeleteLog = { viewModel.deleteLog(it) },
        modifier = modifier,
        onChatClick = onChatClick
    )
}

@Composable
fun HomeScreenContent(
    recentLogs: List<AutomationLogEntity>,
    currentTier: DeviceTier,
    onDeleteLog: (AutomationLogEntity) -> Unit,
    modifier: Modifier = Modifier,
    onChatClick: () -> Unit
) {

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp, end = 32.dp, bottom = 32.dp, top = 44.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.puffin_ai),
                contentDescription = null,
                modifier = Modifier.size(52.dp)
            )
            val greeting = when (java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) {
                in 4..11 -> "Good morning,"
                in 12..16 -> "Good afternoon,"
                in 17..20 -> "Good evening,"
                else -> "Good night,"
            }
            Text(
                text = greeting,
                color = Color.Gray,
                style = MaterialTheme.typography.titleMedium,
                fontSize = 20.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Here's what's new",
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            fontSize = 28.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        ModelCard(puffinModelTab = PuffinModel.fromTier(currentTier))

        if(currentTier != DeviceTier.TIER_0) {
            Spacer(modifier = Modifier.height(16.dp))
            ChatCard(onClick = onChatClick)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "WHAT PUFFIN CAN DO RIGHT NOW",
            color = Color.Gray,
            style = MaterialTheme.typography.titleMedium,
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        val tabsForTier = if (currentTier == DeviceTier.TIER_0) {
            listOf(PuffinFeatureTab.IDENTIFY_LANGUAGE, PuffinFeatureTab.MESSAGE_TRIAGE)
        } else {
            PuffinFeatureTab.entries
        }

        FeatureGrid(tabs = tabsForTier)
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "RECENT ACTIVITY",
            color = Color.Gray,
            style = MaterialTheme.typography.titleMedium,
            fontSize = 16.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (recentLogs.isEmpty()) {
            Text(
                text = "No new notifications",
                color = Color.Gray,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        } else {
            recentLogs.forEach { log ->
                NotificationLogCard(
                    entry = log,
                    onClick = {},
                    onDelete = { onDeleteLog(log) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

