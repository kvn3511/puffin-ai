package com.example.puffinai.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.Mic
import com.example.puffinai.BuildConfig
import com.example.puffinai.analytics.Analytics
import com.example.puffinai.icons.Speed
import com.example.puffinai.tier.DeviceTier
import com.example.puffinai.ui.components.ModelCard
import com.example.puffinai.ui.components.PuffinModel
import com.example.puffinai.ui.viewmodels.NotificationLogViewModel
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    notificationViewModel: NotificationLogViewModel,
    onRerunBenchmark: suspend () -> Unit,
    onShowShareExplainer: () -> Unit
) {
    val context = LocalContext.current
    val notificationAccessEnabled by notificationViewModel.isAccessEnabled.collectAsState()
    val currentTier by notificationViewModel.currentTier.collectAsState()

    val scope = rememberCoroutineScope()

    var analyticsEnabled by remember {mutableStateOf(Analytics.isEnabled())}

    LaunchedEffect(Unit) { notificationViewModel.checkAccessStatus() }

    val micGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED

    val tagIcon = com.example.puffinai.icons.sell

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D0E))
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("Settings", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 22.sp)
        Spacer(Modifier.height(24.dp))

        SectionLabel("Model")
        ModelCard(puffinModelTab = PuffinModel.fromTier(currentTier))
        Spacer(Modifier.height(8.dp))
        SettingsRow(
            icon = Speed,
            title = "Re-check device performance",
            subtitle = "Re-run the setup benchmark",
            onClick = {
                scope.launch {
                    onRerunBenchmark()
                }
            }
        )
        Spacer(Modifier.height(24.dp))
        SectionLabel("Analytics")
        SettingsSwitchRow(
            icon = Icons.Default.Info,
            title = "Share anonymous usage data",
            subtitle = "Which screens are used and for how long. Never your content.",
            checked = analyticsEnabled,
            onCheckedChange = {
                analyticsEnabled = it
                Analytics.setEnabled(it)
            }
        )
        Spacer(Modifier.height(24.dp))
        SectionLabel("Permissions")
        SettingsRow(
            icon = Icons.Default.Notifications,
            title = "Notification access",
            subtitle = if (notificationAccessEnabled) "Enabled" else "Not enabled",
            subtitleColor = if (notificationAccessEnabled) Color(0xFF34D399) else Color(0xFFE07A5F),
            onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        )
        if (currentTier != DeviceTier.TIER_0) {
            Spacer(modifier = Modifier.height(8.dp))
            SettingsRow(
                icon = Mic,
                title = "Microphone access",
                subtitle = if (micGranted) "Enabled" else "Not enabled",
                subtitleColor = if (micGranted) Color(0xFF34D399) else Color(0xFFE07A5F),
                onClick = {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = android.net.Uri.fromParts("package", context.packageName, null)
                    }
                    context.startActivity(intent)
                }
            )
        }
        Spacer(Modifier.height(24.dp))
        SectionLabel("About")
        SettingsRow(
            icon = Icons.Default.Info,
            title = "How sharing works",
            subtitle = "Highlight text \u2192 Share \u2192 Puffin AI",
            onClick = onShowShareExplainer
        )
        Spacer(modifier = Modifier.height(8.dp))
        SettingsRow(
            icon = tagIcon,
            title = "Version",
            subtitle = BuildConfig.VERSION_NAME,
            onClick = null
        )

        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        color = Color(0xFF6E6E73),
        fontSize = 11.5.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.5.sp,
        modifier = Modifier.padding(bottom = 10.dp)
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)?,
    subtitleColor: Color = Color(0xFF6E6E73),
    titleColor: Color = Color.White
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF181A1D), RoundedCornerShape(14.dp))
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(14.dp)
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(34.dp).background(Color(0xFF28638A), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = titleColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = subtitleColor, fontSize = 11.5.sp)
        }
        if (onClick != null) {
            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color(0xFF6E6E73))
        }
    }
    Spacer(Modifier.height(if (onClick != null) 0.dp else 8.dp))
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF181A1D), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(34.dp).background(Color(0xFF28638A), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = Color(0xFF6E6E73), fontSize = 11.5.sp, lineHeight = 14.5.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.scale(0.80f),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF28638A)
            )
        )
    }
    Spacer(Modifier.height(8.dp))
}




