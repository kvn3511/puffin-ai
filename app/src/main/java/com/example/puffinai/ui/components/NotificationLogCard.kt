package com.example.puffinai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.puffinai.data.local.AutomationLogEntity
import com.example.puffinai.utils.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationLogCard(
    entry: AutomationLogEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = remember(entry.resultLabel) {
        Color(0xFF26292E)
    }
    val labelColor = remember(entry.resultLabel) {
        when (entry.resultLabel) {
            "urgent" -> Color(0xFFE07A5F)
            "low" -> Color.Gray
            else -> Color.Gray
        }
    }

    val relativeTime = remember(entry.timestamp) {
        TimeUtils.getRelativeTimeSpan(entry.timestamp)
    }

    OutlinedCard(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(88.dp),
        border = BorderStroke(0.1.dp, color = Color.Gray),
        colors = CardDefaults.outlinedCardColors(
            containerColor = containerColor,
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        entry.resultLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = labelColor
                    )
                    Text(
                        text = " • $relativeTime",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
                Text(
                    entry.textSnippet,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete, colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Delete Log"
                )
            }
        }
    }
}

