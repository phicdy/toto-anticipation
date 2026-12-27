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
) : ViewModel(), SettingView {

    private val _isDeadlineNotify = MutableStateFlow(false)
    val isDeadlineNotify: StateFlow<Boolean> = _isDeadlineNotify.asStateFlow()

    private val _events = Channel<SettingEvent>(Channel.BUFFERED)
    val events: Flow<SettingEvent> = _events.receiveAsFlow()

    private val presenter = SettingPresenter(alarm, storage.totoDeadline(), settingStorage)

    init {
        presenter.setView(this)
        presenter.activityCreate()
    }

    fun onDeadlineNotificationChanged(checked: Boolean) {
        presenter.onDeadlineNotificationSettingClicked(checked)
        _isDeadlineNotify.value = checked
    }

    fun onLicenseClicked() = presenter.onLicenseClicked()

    fun onPrivacyPolicyClicked() = presenter.onPrivacyPolicyClicked()

    override fun initView(isDeadlineNotify: Boolean) {
        _isDeadlineNotify.value = isDeadlineNotify
    }

    override fun goToLicenseActivity() {
        _events.trySend(SettingEvent.OPEN_LICENSE)
    }

    override fun openPrivacyPolicy() {
        _events.trySend(SettingEvent.OPEN_PRIVACY_POLICY)
    }
}
