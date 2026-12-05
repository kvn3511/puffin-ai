package com.example.puffinai.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DismissDirection
import androidx.compose.material3.DismissValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SwipeToDismiss
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDismissState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puffinai.data.local.AutomationLogEntity
import com.example.puffinai.ui.components.NotificationLogCard
import com.example.puffinai.ui.viewmodels.NotificationLogViewModel

@Composable
fun NotificationLogScreen(
    viewModel: NotificationLogViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val logs by viewModel.logs.collectAsState()
    val retentionDays by viewModel.retentionDays.collectAsState()
    val isAccessEnabled by viewModel.isAccessEnabled.collectAsState()
    val showExplainer by viewModel.showExplainer.collectAsState()
    val context = LocalContext.current

    var showSettings by rememberSaveable { mutableStateOf(false) }

    val onLogClick: (AutomationLogEntity) -> Unit = remember(context) {
        { entry ->
            entry.packageName?.let { openApp(context, it) }
        }
    }

    val onDeleteLog = remember(viewModel) {
        { entry: AutomationLogEntity ->
            viewModel.deleteLog(entry)
        }
    }

    if (showExplainer) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissExplainer() },
            title = { Text("How Activity works") },
            text = {
                Text("Puffin quietly classifies your notifications as urgent, normal, or low. " +
                        "It's a small model, so it won't always get it right. Nothing here is a substitute for checking important messages yourself.")
            },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissExplainer() }) { Text("Got it") }
            }
        )
    }

    if (showSettings) {
        SettingsPopup(
            retentionDays = retentionDays,
            isAccessEnabled = isAccessEnabled,
            onRetentionChange = { viewModel.updateRetentionDays(it) },
            onEnableAccess = {
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            },
            onDismiss = { showSettings = false }
        )
    }

    NotificationLogContent(
        logs = logs,
        onLogClick = onLogClick,
        onDeleteLog = onDeleteLog,
        onClearAll = { viewModel.clearAllLogs() },
        onBack = onBack,
        onSettingsClick = {
            viewModel.checkAccessStatus()
            showSettings = true
        },
        modifier = modifier
    )
}

@Composable
fun SettingsPopup(
    retentionDays: Int,
    isAccessEnabled: Boolean,
    onRetentionChange: (Int) -> Unit,
    onEnableAccess: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF26292E),
        title = { Text("Notification Settings") },
        text = {
            Column {
                Text(
                    "Retention Period",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                val options = listOf(1, 3, 7)
                options.forEach { days ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = (days == retentionDays),
                                onClick = { onRetentionChange(days) }
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (days == retentionDays),
                            onClick = { onRetentionChange(days) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = Color(0xFF28638A),
                                unselectedColor = Color.Gray
                            )
                        )
                        Text(
                            text = "$days ${if (days == 1) "day" else "days"}",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Notification Access",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isAccessEnabled) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Enabled",
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Enabled", color = Color(0xFF4CAF50))
                    } else {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Disabled",
                            tint = Color.Red,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Not Enabled", color = Color.Red)
                    }
                }

                Button(
                    onClick = onEnableAccess,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF28638A)
                    )
                ) {
                    Text(
                        text = "Grant/Manage Access",
                        color = Color.Gray
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Close",
                    color = Color(0xFF28638A)
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun NotificationLogContent(
    logs: List<AutomationLogEntity>,
    onLogClick: (AutomationLogEntity) -> Unit,
    onDeleteLog: (AutomationLogEntity) -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D0E))
            .statusBarsPadding()
            .padding(8.dp)

    ) {
    Column(modifier = Modifier
        .padding(start = 16.dp, end = 16.dp)) {
        Row(
            modifier = Modifier.padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Activity",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Spacer(modifier = Modifier.weight(1F))
            IconButton(onClick = onClearAll) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Clear All",
                    modifier = Modifier.size(24.dp),
                    tint = Color.White
                )
            }
            IconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    modifier = Modifier.size(24.dp),
                    tint = Color.White
                )
            }
        }

        if (logs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No new notifications",
                    color = Color.Gray,
                    fontSize = 16.sp,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(logs, key = { it.id }) { entry ->
                    NotificationLogItem(
                        entry = entry,
                        onLogClick = onLogClick,
                        onDeleteLog = onDeleteLog
                    )
                }
            }
        }
    }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LazyItemScope.NotificationLogItem(
    entry: AutomationLogEntity,
    onLogClick: (AutomationLogEntity) -> Unit,
    onDeleteLog: (AutomationLogEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnDeleteLog by rememberUpdatedState(onDeleteLog)
    val dismissState = rememberDismissState(
        confirmValueChange = {
            if (it == DismissValue.DismissedToStart || it == DismissValue.DismissedToEnd) {
                currentOnDeleteLog(entry)
                true
            } else false
        }
    )
    SwipeToDismiss(
        state = dismissState,
        background = {
            val color = when (dismissState.dismissDirection) {
                DismissDirection.EndToStart -> Color.Red.copy(alpha = 0.8f)
                DismissDirection.StartToEnd -> Color.Red.copy(alpha = 0.8f)
                else -> Color.Transparent
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 4.dp)
                    .background(color, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.White,
                    modifier = Modifier.padding(end = 16.dp)
                )
            }
        },
        dismissContent = {
            val onClick = remember(entry, onLogClick) { { onLogClick(entry) } }
            val onDelete = remember(entry, onDeleteLog) { { onDeleteLog(entry) } }
            NotificationLogCard(
                entry = entry,
                onClick = onClick,
                onDelete = onDelete
            )
        },
        modifier = modifier
            .padding(vertical = 4.dp)
            .animateItem(
                placementSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
    )
}

fun openApp(context: Context, packageName: String) {
    context.packageManager.getLaunchIntentForPackage(packageName)?.let {
        context.startActivity(it)
    }
}



