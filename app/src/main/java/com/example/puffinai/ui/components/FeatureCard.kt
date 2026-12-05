package com.example.puffinai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puffinai.icons.Chat
import com.example.puffinai.icons.Language
import com.example.puffinai.icons.Scissors
import com.example.puffinai.icons.Summarize
import com.example.puffinai.icons.Wand_Shine

enum class PuffinFeatureTab(val feature: String, val icon: ImageVector) {
    IDENTIFY_LANGUAGE("Identify Language", Language),
    MESSAGE_TRIAGE("Message Triage", Icons.Default.Notifications),
    CHATBOT("Chatbot", Chat),
    FIX_GRAMMAR("Fix Grammar", Icons.Default.Edit),
    SUMMARIZE("Summarize", Summarize),
    SHORTEN("Shorten", Scissors),
    REWRITE("Re-write", Wand_Shine),
}

@Composable
fun FeatureGrid(
    tabs: List<PuffinFeatureTab>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        tabs.chunked(2).forEach { rowTabs ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowTabs.forEach { tab ->
                    FeatureTile(tab = tab, modifier = Modifier.weight(1f))
                }
                if (rowTabs.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun FeatureTile(
    tab: PuffinFeatureTab,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0xFF26292E), RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(Color(0xFF28638A), RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = tab.icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = tab.feature,
            color = Color.White,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 16.sp
        )
    }
}
