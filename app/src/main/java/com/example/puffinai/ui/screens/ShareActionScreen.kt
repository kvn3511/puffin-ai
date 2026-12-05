package com.example.puffinai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puffinai.ui.viewmodels.ShareAction
import com.example.puffinai.ui.viewmodels.ShareState
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import com.example.puffinai.tier.DeviceTier
import com.example.puffinai.ui.components.FadeInText
import com.example.puffinai.ui.components.ThinkingIndicator

enum class PuffinShareTab(val feature: String, val defaultDescription: String) {

    FIX_GRAMMAR("Fix Grammar", "Rewrites with correct grammar"),
    IDENTIFY_LANGUAGE("Identify Language", "Detects language (English, Arabic, Chinese, French, German, Japanese, Korean, Portuguese, Spanish)"),
    REWRITE("Rewrite", "Clearer phrasing, same meaning"),
    SUMMARIZE("Summarize", "Key points in a few lines"),
    SHORTEN("Shorten", "Tightens to the essentials");

    fun getDescription(tier: DeviceTier): String {
        return when (this) {
            IDENTIFY_LANGUAGE -> if (tier == DeviceTier.TIER_1) {
                "Detects language from 140+ languages"
            } else {
                "Detects language (English, Arabic, Chinese, French, German, Japanese, Korean, Portuguese, Spanish)"
            }
            else -> defaultDescription
        }
    }
}

@Composable
fun ShareActionScreen(
    modifier: Modifier = Modifier,
    state: ShareState,
    currentTier: DeviceTier,
    onActionSelected: (ShareAction) -> Unit,
    onDismiss: () -> Unit
) {
    val scrollState = rememberScrollState()

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(48.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = "Send to Puffin AI",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontSize = 20.sp
                )
            }
            Spacer(Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            ) {
                when (state) {
                    is ShareState.Idle -> {
                        Column(modifier = Modifier.align(Alignment.TopCenter)) {
                            Text("What would you like to do?")
                            Spacer(Modifier.height(12.dp))
                            ShareActionButton(shareTab = PuffinShareTab.IDENTIFY_LANGUAGE, currentTier = currentTier, onActionSelected = onActionSelected)

                            if (currentTier != DeviceTier.TIER_0) {
                                Spacer(Modifier.height(12.dp))
                                ShareActionButton(shareTab = PuffinShareTab.FIX_GRAMMAR, currentTier = currentTier, onActionSelected = onActionSelected)
                                Spacer(Modifier.height(12.dp))
                                ShareActionButton(shareTab = PuffinShareTab.REWRITE, currentTier = currentTier, onActionSelected = onActionSelected)
                                Spacer(Modifier.height(12.dp))
                                ShareActionButton(shareTab = PuffinShareTab.SUMMARIZE, currentTier = currentTier, onActionSelected = onActionSelected)
                                Spacer(Modifier.height(12.dp))
                                ShareActionButton(shareTab = PuffinShareTab.SHORTEN, currentTier = currentTier, onActionSelected = onActionSelected)
                            }
                        }
                    }
                    is ShareState.Streaming -> {
                        Box(
                            modifier = Modifier.align(Alignment.Center),
                            contentAlignment = Alignment.Center
                        ) {
                            if (state.partial.isBlank()) {
                                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                    ThinkingIndicator()
                                }
                            } else {
                                FadeInText(
                                    text = state.partial,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                        }
                    }
                    is ShareState.Result -> {
                        val clipboardManager = LocalClipboardManager.current
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            FadeInText(
                                text = state.output,
                                color = Color.White,
                                fontSize = 16.sp,
                                lineHeight = 22.sp,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Spacer(Modifier.height(16.dp))
                            Row {
                                TextButton(onClick = { clipboardManager.setText(AnnotatedString(state.output)) }) { Text("Copy") }
                                Spacer(Modifier.width(8.dp))
                                TextButton(onClick = onDismiss) { Text("Done") }
                            }
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 32.dp)) {
                Text(
                    "Puffin AI can make mistakes. Please verify the output before using it.",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Gray,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
fun ShareActionButton(
    modifier: Modifier = Modifier,
    shareTab: PuffinShareTab,
    currentTier: DeviceTier,
    onActionSelected: (ShareAction) -> Unit,
) {
    OutlinedButton(
        modifier = modifier.fillMaxWidth().height(80.dp),
        onClick = { onActionSelected(ShareAction.valueOf(shareTab.name)) },
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color(0xFF26292E)
        ),
        border = BorderStroke(0.5.dp, color = Color(0xFF28638A))
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = shareTab.feature,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = shareTab.getDescription(currentTier),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontSize = 12.sp
            )
        }
    }
}