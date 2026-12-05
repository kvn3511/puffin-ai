package com.example.puffinai.ui.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

sealed interface OnboardingStage {
    object Welcome : OnboardingStage
    object QuickChecking : OnboardingStage
    data class QuickCheckResult(val eligible: Boolean) : OnboardingStage
    object DownloadingAndBenchmarking : OnboardingStage
    data class BenchmarkComplete(val gotTier1: Boolean) : OnboardingStage
}

@Composable 
fun OnboardingFiveScreen(
    modifier: Modifier = Modifier,
    onFinished: () -> Unit,
    onRunQuickCheck: suspend () -> Boolean,
    onRunFullBenchmark: suspend (onProgress: (Float) -> Unit) -> Boolean,
    onSkip: suspend (onProgress: (Float) -> Unit) -> Unit
) {
    var stage by remember { mutableStateOf<OnboardingStage>(OnboardingStage.Welcome) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.fillMaxSize().padding(24.dp)
    ) {
        when (val current = stage) {
            is OnboardingStage.Welcome -> {
                Text("Almost ready", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Puffin AI runs entirely on your device. Let's see what it's capable of.",
                    fontSize = 16.sp, textAlign = TextAlign.Center, color = Color.White
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        stage = OnboardingStage.QuickChecking
                        scope.launch {
                            val eligible = onRunQuickCheck()
                            stage = OnboardingStage.QuickCheckResult(eligible)
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28638A))
                ) { Text("Get Started") }
            }

            is OnboardingStage.QuickChecking -> {
                CheckingSequence()
            }

            is OnboardingStage.QuickCheckResult -> {
                if (current.eligible) {
                    Text("Good news", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Your device may support a more capable model. Testing takes about a minute and downloads a 1.2GB model, which is deleted if the test is failed.",
                        fontSize = 15.sp, textAlign = TextAlign.Center, color = Color.Gray
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = {
                            stage = OnboardingStage.DownloadingAndBenchmarking
                            scope.launch {
                                val gotTier1 = onRunFullBenchmark { progress ->
                                    downloadProgress = progress
                                }
                                stage = OnboardingStage.BenchmarkComplete(gotTier1)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28638A)),
                        shape = RoundedCornerShape(12.dp),
                    ) { Text("Test my device") }
                    Spacer(Modifier.height(8.dp))
                    TextButton(
                        onClick = {
                            stage = OnboardingStage.DownloadingAndBenchmarking
                            downloadProgress = 0f
                            scope.launch {
                                onSkip { downloadProgress = it }
                                onFinished()
                            }
                        }
                    ) {
                        Text("Use the lightweight model instead", color = Color.Gray)
                    }
                } else {
                    Text("You're all set", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Puffin AI will use its lightweight model — fast, private, and built for your device.",
                        fontSize = 15.sp, textAlign = TextAlign.Center, color = Color.Gray
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = {
                            stage = OnboardingStage.DownloadingAndBenchmarking
                            downloadProgress = 0f
                            scope.launch {
                                onSkip { downloadProgress = it }
                                onFinished()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28638A)),
                        shape = RoundedCornerShape(12.dp),) {
                        Text("Continue")
                    }
                }
            }

            is OnboardingStage.DownloadingAndBenchmarking -> {
                if (downloadProgress in 0.001f..0.999f) {
                    LinearProgressIndicator(
                        progress = downloadProgress,
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(8.dp),
                        color = Color(0xFF28638A),
                        trackColor = Color.DarkGray
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Downloading model (${(downloadProgress * 100).toInt()}%)...",
                        fontSize = 15.sp,
                        color = Color.Gray
                    )
                } else if (downloadProgress >= 1.0f) {
                    CircularProgressIndicator(color = Color(0xFF28638A))
                    Spacer(Modifier.height(16.dp))
                    Text("Testing performance…", fontSize = 15.sp, color = Color.Gray)
                } else {
                    CircularProgressIndicator(color = Color(0xFF28638A))
                    Spacer(Modifier.height(16.dp))
                    Text("Downloading model…", fontSize = 15.sp, color = Color.Gray)
                }
            }

            is OnboardingStage.BenchmarkComplete -> {
                Text(
                    if (current.gotTier1) "Great — you've got the advanced model" else "Using the lightweight model",
                    fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Color.White, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                if (!current.gotTier1) {
                    Text(
                        "Your device ran a bit slower than expected, so Puffin switched to the faster, lightweight model automatically.",
                        fontSize = 14.sp, textAlign = TextAlign.Center, color = Color.Gray
                    )
                }
                Spacer(Modifier.height(24.dp))
                Button(onClick = onFinished, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28638A)), shape = RoundedCornerShape(12.dp),) {
                    Text("Continue")
                }
            }
        }
    }
}

@Composable
private fun CheckingSequence() {
    val checks = listOf("Checking memory", "Checking processor", "Finalizing setup")
    var completedCount by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        for (i in checks.indices) {
            delay(400.milliseconds)
            completedCount = i + 1
        }
    }

    Column(horizontalAlignment = Alignment.Start) {
        checks.forEachIndexed { index, label ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                if (index < completedCount) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(18.dp))
                } else {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF28638A))
                }
                Spacer(Modifier.width(10.dp))
                Text(label, color = Color.White, fontSize = 14.sp)
            }
        }
    }
}


