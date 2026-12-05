package com.example.puffinai.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puffinai.icons.PuffinActivity
import com.example.puffinai.icons.PuffinHome
import com.example.puffinai.icons.PuffinSettings
import com.example.puffinai.icons.Sparkle

enum class PuffinTab(val label: String, val icon: ImageVector) {
    HOME("Home", PuffinHome),
    AGENT("Agent", Sparkle),
    ACTIVITY("Activity", PuffinActivity),
    SETTINGS("Settings", PuffinSettings)
}

@Composable
fun PuffinBottomNav(
    currentTab: PuffinTab,
    hasAgentMode: Boolean,
    tierColor: Color,
    onTabSelected: (PuffinTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = remember(hasAgentMode) {
        buildList {
            add(PuffinTab.HOME)
            if (hasAgentMode) add(PuffinTab.AGENT)
            add(PuffinTab.ACTIVITY)
            add(PuffinTab.SETTINGS)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0B0D0E))
            .navigationBarsPadding()
            .height(78.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.1f))
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                NavItem(
                    tab = tab,
                    selected = tab == currentTab,
                    tierColor = tierColor,
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun NavItem(
    tab: PuffinTab,
    selected: Boolean,
    tierColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconColor by animateColorAsState(
        targetValue = if (selected) tierColor else Color.Gray,
        label = "navIconColor"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else Color.Gray,
        label = "navTextColor"
    )

    Column(
        modifier = modifier
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = tab.icon,
            contentDescription = tab.label,
            tint = iconColor,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = tab.label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}
