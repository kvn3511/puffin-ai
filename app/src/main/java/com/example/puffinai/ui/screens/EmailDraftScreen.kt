package com.example.puffinai.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puffinai.features.full.agent.EmailDraft
import com.example.puffinai.ui.components.FadeInText
import com.example.puffinai.ui.components.PuffinTextField
import com.example.puffinai.ui.components.ThinkingIndicator
import com.example.puffinai.ui.viewmodels.EmailDraftState
import com.example.puffinai.ui.viewmodels.EmailDraftViewModel

@Composable
fun EmailDraftScreen(
    viewModel: EmailDraftViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var instruction by remember { mutableStateOf("") }
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D0E))
            .verticalScroll(scrollState)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text("Draft an Email", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }
        Spacer(Modifier.height(20.dp))

        when (val current = state) {
            is EmailDraftState.Input -> {
                Text("What's the email about?", color = Color.Gray, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                PuffinTextField(
                    value = instruction,
                    onValueChange = { instruction = it },
                    placeholder = "e.g. Tell my landlord about a leaking faucet",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.generateDraft(instruction) },
                    modifier = Modifier.background(Color(0xFF28638A), RoundedCornerShape(14.dp)).fillMaxWidth())
                { Text("Generate Draft") }
            }
            is EmailDraftState.Generating -> {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    ThinkingIndicator()
                }
            }
            is EmailDraftState.Ready -> {
                Text("Subject", color = Color.Gray, fontSize = 12.sp)
                FadeInText(
                    text = current.draft.subject,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(12.dp))
                Text("Body", color = Color.Gray, fontSize = 12.sp)
                FadeInText(
                    text = current.draft.body,
                    color = Color.White,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(20.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { openEmailDraft(context, current.draft) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28638A)),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) { Text("Open in Email App") }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = { viewModel.reset() }) { Text("Try Again") }
                }
            }
        }
    }
}

@SuppressLint("QueryPermissionsNeeded")
fun openEmailDraft(context: Context, draft: EmailDraft) {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_SUBJECT, draft.subject)
        putExtra(Intent.EXTRA_TEXT, draft.body)
    }
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    }
}
