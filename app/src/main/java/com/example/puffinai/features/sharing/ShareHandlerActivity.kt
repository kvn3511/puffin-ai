package com.example.puffinai.features.sharing

import android.os.Bundle
import android.os.PersistableBundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import com.example.puffinai.ui.viewmodels.ShareActionViewModel
import dagger.hilt.android.AndroidEntryPoint
import android.content.Intent
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import com.example.puffinai.analytics.Analytics
import com.example.puffinai.ui.PuffinAITheme
import com.example.puffinai.ui.screens.ShareActionScreen

@AndroidEntryPoint
class ShareHandlerActivity : ComponentActivity() {

    private val viewModel: ShareActionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        Analytics.screenEntered("share_sheet")

        val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()

        setContent {
            PuffinAITheme {

                val state = viewModel.state.collectAsState().value
                val currentTier = viewModel.currentTier.collectAsState().value

                ShareActionScreen(
                    state = state,
                    currentTier = currentTier,
                    onActionSelected = {action -> viewModel.process(sharedText, action)},
                    onDismiss = {finish()}
                )
            }
        }
    }
}