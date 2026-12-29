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

/**
 * Converts calls from [SettingPresenter] to the state and the events for Compose
 */
class SettingViewModel @Inject constructor(
    alarm: DeadlineAlarm,
    storage: GameListStorage,
    settingStorage: SettingStorage
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(SettingUiState())
    val uiState: StateFlow<SettingUiState> = mutableUiState.asStateFlow()

    private val eventChannel = Channel<SettingEvent>(Channel.BUFFERED)
    val events: Flow<SettingEvent> = eventChannel.receiveAsFlow()

    private val presenter = SettingPresenter(alarm, storage.totoDeadline(), settingStorage)

    private val view = object : SettingView {
        override fun initView(isDeadlineNotify: Boolean) {
            mutableUiState.update { it.copy(isDeadlineNotify = isDeadlineNotify) }
        }

        override fun goToLicenseActivity() {
            eventChannel.trySend(SettingEvent.OPEN_LICENSE)
        }

        override fun openPrivacyPolicy() {
            eventChannel.trySend(SettingEvent.OPEN_PRIVACY_POLICY)
        }
    }

    init {
        presenter.setView(view)
        presenter.activityCreate()
    }

    fun updateDeadlineNotification(enabled: Boolean) {
        presenter.onDeadlineNotificationSettingClicked(enabled)
        mutableUiState.update { it.copy(isDeadlineNotify = enabled) }
    }

    fun openLicense() = presenter.onLicenseClicked()

    fun openPrivacyPolicy() = presenter.onPrivacyPolicyClicked()
}
