package com.example.puffinai.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.Mic
import com.example.puffinai.features.full.agent.AudioRecorder
import com.example.puffinai.ui.components.ThinkingIndicator
import com.example.puffinai.ui.viewmodels.VoiceNoteState
import com.example.puffinai.ui.viewmodels.VoiceNoteViewModel
import java.io.File

@Composable
fun VoiceNoteScreen(
    viewModel: VoiceNoteViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val recorder = remember { AudioRecorder(context) }
    var audioFile by remember { mutableStateOf<File?>(null) }

    val mic = Mic

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val file = File(context.cacheDir, "voice_note.pcm")
            audioFile = file
            recorder.startRecording(file)
            viewModel.startRecording()
        }
    }

    fun beginRecording() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED
        ) {
            val file = File(context.cacheDir, "voice_note.pcm")
            audioFile = file
            recorder.startRecording(file)
            viewModel.startRecording()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun finishRecording() {
        recorder.stopRecording()
        audioFile?.let { viewModel.processRecording(it.absolutePath) }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0B0D0E)).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text("Voice Note", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }
        Spacer(Modifier.height(40.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (val current = state) {
                is VoiceNoteState.Idle -> {
                    Text("Tap to record a quick note", color = Color.Gray, fontSize = 14.sp)
                    Spacer(Modifier.height(24.dp))
                    IconButton(
                        onClick = { beginRecording() },
                        modifier = Modifier.size(72.dp).background(Color(0xFF28638A), CircleShape)
                    ) {
                        Icon(mic, contentDescription = "Record", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
                is VoiceNoteState.Recording -> {
                    Text("Recording...", color = Color(0xFFE07A5F), fontSize = 14.sp)
                    Spacer(Modifier.height(24.dp))
                    IconButton(
                        onClick = { finishRecording() },
                        modifier = Modifier.size(72.dp).background(Color(0xFFE07A5F), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Stop", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
                is VoiceNoteState.Transcribing -> {
                    ThinkingIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text("Transcribing...", color = Color.Gray, fontSize = 13.sp)
                }
                is VoiceNoteState.Summarizing -> {
                    ThinkingIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text("Summarizing...", color = Color.Gray, fontSize = 13.sp)
                }
                is VoiceNoteState.Ready -> {
                    val clipboardManager = LocalClipboardManager.current
                    Text("Summary", color = Color.Gray, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(current.bullets, color = Color.White, fontSize = 14.sp)
                    Spacer(Modifier.height(20.dp))
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(current.bullets))
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28638A)),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Copy")
                        }
                        Spacer(Modifier.width(8.dp))
                        TextButton(
                            onClick = { viewModel.reset() },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Record Another")
                        }
                    }
                }
                is VoiceNoteState.Error -> {
                    Text("Error: ${current.message}", color = Color(0xFFE07A5F), fontSize = 13.sp)
                    Spacer(Modifier.height(16.dp))
                    TextButton(
                        onClick = { viewModel.reset() },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Try Again")
                    }
                }
            }
        }
    }
}

@Composable
fun VoiceNoteScreenTest() {
    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0B0D0E)).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {}) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                "Voice Note",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
        }
        Spacer(Modifier.height(40.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text("Summary", color = Color.Gray, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Text("• First key point\n• Second key point", color = Color.White, fontSize = 14.sp)
            Spacer(Modifier.height(20.dp))
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { clipboardManager.setText(AnnotatedString("• First key point\n• Second key point")) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28638A)),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("Copy")
                }
                Spacer(Modifier.width(8.dp))
                TextButton(
                    onClick = {},
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("Record Another")
                }
            }
        }
    }
}