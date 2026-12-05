package com.example.puffinai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.puffinai.tier.DeviceTier

enum class PuffinModel(val puffinModel: String, val model: String) {
    PUFFIN_1_1("Puffin 1.1", "LFM 2.5 350M"),
    PUFFIN_1_2("Puffin 1.2", "Gemma 3 1B");

    companion object {
        fun fromTier(tier: DeviceTier): PuffinModel = when (tier) {
            DeviceTier.TIER_0 -> PUFFIN_1_1
            DeviceTier.TIER_1 -> PUFFIN_1_2
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelCard(
    modifier: Modifier = Modifier,
    puffinModelTab: PuffinModel
) {
    OutlinedCard(
        onClick = {},
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.height(32.dp),
        border = BorderStroke(0.1.dp, color = Color.Gray),
        colors = CardDefaults.outlinedCardColors(
            containerColor = Color(0xFF26292E)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Running ",
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
            )
            Text(
                text = "${puffinModelTab.puffinModel} • ${puffinModelTab.model} ",
                color = Color(0xFF2C8FC4),
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}
