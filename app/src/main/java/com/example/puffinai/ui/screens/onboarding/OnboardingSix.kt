package com.example.puffinai.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OnboardingSixScreen(
    modifier: Modifier = Modifier,
    onNext: () -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize().padding(24.dp).navigationBarsPadding()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                "Use Puffin anywhere you type",
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Highlight any text, tap Share, then choose Puffin AI.",
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                color = Color.Gray
            )

            Spacer(Modifier.height(32.dp))

            MockFlowIllustration()
        }

        Button(
            onClick = onNext,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.align(Alignment.BottomEnd),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28638A))
        ) {
            Text("Got it")
        }
    }
}

@Composable
private fun MockFlowIllustration() {
    Column(
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF141618))
            .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(20.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Step 1 — Highlight text",
            fontSize = 11.sp,
            color = Color(0xFF6E6E73),
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF1C1F22))
                .padding(12.dp)
        ) {
            Text("i went to the ", fontSize = 13.sp, color = Color.White)
            Text(
                "store yesturday",
                fontSize = 13.sp,
                color = Color.White,
                modifier = Modifier
                    .background(Color(0xFF28638A).copy(alpha = 0.45f), RoundedCornerShape(3.dp))
                    .padding(horizontal = 2.dp)
            )
        }

        Spacer(Modifier.height(16.dp))
        Icon(
            imageVector = Icons.Default.Share,
            contentDescription = null,
            tint = Color(0xFF4FA0D8),
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(16.dp))

        Text(
            "Step 2 — Tap Puffin AI",
            fontSize = 11.sp,
            color = Color(0xFF6E6E73),
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF1C1F22))
                .padding(10.dp)
        ) {
            ShareRowMock(label = "Messages", highlighted = false)
            Spacer(Modifier.height(6.dp))
            ShareRowMock(label = "Puffin AI", highlighted = true)
            Spacer(Modifier.height(6.dp))
            ShareRowMock(label = "Copy", highlighted = false)
        }
    }
}

@Composable
private fun ShareRowMock(label: String, highlighted: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (highlighted) Color(0xFF28638A).copy(alpha = 0.25f) else Color.Transparent)
            .padding(vertical = 8.dp, horizontal = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (highlighted) Color(0xFF28638A) else Color(0xFF26292E))
        )
        Spacer(Modifier.width(10.dp))
        Text(
            label,
            fontSize = 12.5.sp,
            color = if (highlighted) Color.White else Color(0xFF909094),
            fontWeight = if (highlighted) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
