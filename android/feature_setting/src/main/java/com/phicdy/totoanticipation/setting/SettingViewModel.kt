package com.phicdy.totoanticipation.setting

import androidx.lifecycle.ViewModel
import com.phicdy.totoanticipation.scheduler.DeadlineAlarm
import com.phicdy.totoanticipation.storage.GameListStorage
import com.phicdy.totoanticipation.storage.SettingStorage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

enum class SettingEvent {
    OPEN_LICENSE, OPEN_PRIVACY_POLICY
}

class SettingViewModel @Inject constructor(
    private val alarm: DeadlineAlarm,
    private val gameListStorage: GameListStorage,
    private val settingStorage: SettingStorage
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(SettingUiState(settingStorage.isDeadlineNotify))
    val uiState: StateFlow<SettingUiState> = mutableUiState.asStateFlow()

    private val eventChannel = Channel<SettingEvent>(Channel.BUFFERED)
    val events: Flow<SettingEvent> = eventChannel.receiveAsFlow()

    fun updateDeadlineNotification(enabled: Boolean) {
        settingStorage.isDeadlineNotify = enabled
        mutableUiState.update { it.copy(isDeadlineNotify = enabled) }
        if (enabled) {
            val deadline = gameListStorage.totoDeadline()
            if (deadline.time != 0L) alarm.setAtNoonOf(deadline)
        } else {
            alarm.cancel()
        }
    }

    fun openLicense() {
        eventChannel.trySend(SettingEvent.OPEN_LICENSE)
    }

    fun openPrivacyPolicy() {
        eventChannel.trySend(SettingEvent.OPEN_PRIVACY_POLICY)
    }
}
