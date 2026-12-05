package com.example.puffinai.ui.viewmodels

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.puffinai.data.SettingsRepository
import com.example.puffinai.data.local.AutomationLogEntity
import com.example.puffinai.features.background.smartreply.NotificationLogRepository
import com.example.puffinai.tier.DeviceTier
import com.example.puffinai.tier.TierPreferences
import com.example.puffinai.tier.TierResolver
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class NotificationLogViewModel @Inject constructor(
    private val repository: NotificationLogRepository,
    private val settingsRepository: SettingsRepository,
    private val tierPreferences: TierPreferences,
    private val tierResolver: TierResolver,
    @ApplicationContext private val context: Context
): ViewModel() {

    val currentTier: StateFlow<DeviceTier> = tierResolver.currentTierFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DeviceTier.TIER_0)

    private val _showExplainer = MutableStateFlow(false)
    val showExplainer: StateFlow<Boolean> = _showExplainer.asStateFlow()

    val logs: StateFlow<List<AutomationLogEntity>> = repository.getRecentLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val retentionDays: StateFlow<Int> = settingsRepository.retentionDays
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 7)

    private val _isAccessEnabled = MutableStateFlow(false)
    val isAccessEnabled: StateFlow<Boolean> = _isAccessEnabled.asStateFlow()

    init {
        viewModelScope.launch {
            _showExplainer.value = !tierPreferences.hasSeenActivityExplainer()
        }
    }

    init {
        checkAccessStatus()
        viewModelScope.launch {
            retentionDays.collectLatest { days ->
                repository.cleanupOldLogs(days)
            }
        }
    }

    fun dismissExplainer() {
        viewModelScope.launch {
            tierPreferences.markActivityExplainerSeen()
            _showExplainer.value = false
        }
    }

    fun checkAccessStatus() {
        val enabledPackages = NotificationManagerCompat.getEnabledListenerPackages(context)
        _isAccessEnabled.value = enabledPackages.contains(context.packageName)
    }

    fun updateRetentionDays(days: Int) {
        viewModelScope.launch {
            settingsRepository.updateRetentionDays(days)
        }
    }

    fun deleteLog(log: AutomationLogEntity) {
        viewModelScope.launch {
            repository.deleteLog(log)
        }
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            repository.clearAllLogs()
        }
    }
}