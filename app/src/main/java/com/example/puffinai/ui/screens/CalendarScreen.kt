package com.example.puffinai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puffinai.features.full.agent.openCalendarEvent
import com.example.puffinai.ui.components.PuffinTextField
import com.example.puffinai.ui.components.ThinkingIndicator
import com.example.puffinai.ui.viewmodels.CalendarState
import com.example.puffinai.ui.viewmodels.CalendarViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var instruction by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0B0D0E)).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text("Schedule an Event", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }
        Spacer(Modifier.height(20.dp))

            when (val current = state) {
                is CalendarState.Input -> {
                    Text("What do you want to schedule?", color = Color.Gray, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    PuffinTextField(
                        value = instruction,
                        onValueChange = { instruction = it },
                        placeholder = "e.g. Study physics Monday and Tuesday 5-6pm",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.generateEvent(instruction) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28638A)),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Generate Event") }
                }

                is CalendarState.Generating -> {
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        ThinkingIndicator()
                    }
                }

                is CalendarState.Ready -> {
                    val event = current.events[current.currentIndex]
                    val fmt =
                        remember { SimpleDateFormat("EEE, MMM d 'at' h:mm a", Locale.getDefault()) }

                    Text(
                        "Event ${current.currentIndex + 1} of ${current.events.size}",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        event.title,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(fmt.format(Date(event.startMillis)), color = Color.White, fontSize = 14.sp)

                    Spacer(Modifier.height(20.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = {
                                openCalendarEvent(context, event)
                                viewModel.advanceToNext()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28638A)),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Add & Next")
                        }
                        Spacer(Modifier.width(8.dp))
                        TextButton(
                            onClick = { viewModel.advanceToNext() },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Skip")
                        }
                    }
                }
            }
    }
}

@Composable
fun CalendarScreenTest() {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0B0D0E)).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {}) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                "Schedule an Event",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
        }
        Spacer(Modifier.height(20.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {}
        Text("Event 1 of 2", color = Color.Gray, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            "Study Physics",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text("4/3/26", color = Color.White, fontSize = 14.sp)

        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = {},
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28638A)),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) { Text("Add & Next") }
            Spacer(Modifier.width(8.dp))
            TextButton(
                onClick = {},
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) { Text("Skip") }
        }
    }
}