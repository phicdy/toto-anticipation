package com.phicdy.totoanticipation.setting

import com.phicdy.totoanticipation.scheduler.DeadlineAlarm
import com.phicdy.totoanticipation.storage.GameListStorage
import com.phicdy.totoanticipation.storage.SettingStorage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.`when`
import java.util.Date

class SettingViewModelTest {

    private val alarm = mock(DeadlineAlarm::class.java)
    private val gameListStorage = mock(GameListStorage::class.java)
    private val settingStorage = FakeSettingStorage()

    private fun createViewModel() = SettingViewModel(alarm, gameListStorage, settingStorage)

    @Test
    fun `when deadline notification is stored as enabled then it is on`() {
        settingStorage.isDeadlineNotify = true
        assertTrue(createViewModel().uiState.value.isDeadlineNotify)
    }

    @Test
    fun `when deadline notification is stored as disabled then it is off`() {
        settingStorage.isDeadlineNotify = false
        assertFalse(createViewModel().uiState.value.isDeadlineNotify)
    }

    @Test
    fun `when deadline notification is enabled then store it and set alarm`() {
        val deadline = Date(1)
        `when`(gameListStorage.totoDeadline()).thenReturn(deadline)
        val viewModel = createViewModel()
        viewModel.updateDeadlineNotification(true)
        assertTrue(settingStorage.isDeadlineNotify)
        assertTrue(viewModel.uiState.value.isDeadlineNotify)
        verify(alarm).setAtNoonOf(deadline)
    }

    @Test
    fun `when there is no deadline then do not set alarm`() {
        `when`(gameListStorage.totoDeadline()).thenReturn(Date(0))
        createViewModel().updateDeadlineNotification(true)
        assertTrue(settingStorage.isDeadlineNotify)
        verifyNoInteractions(alarm)
    }

    @Test
    fun `when deadline notification is disabled then store it and cancel alarm`() {
        settingStorage.isDeadlineNotify = true
        val viewModel = createViewModel()
        viewModel.updateDeadlineNotification(false)
        assertFalse(settingStorage.isDeadlineNotify)
        assertFalse(viewModel.uiState.value.isDeadlineNotify)
        verify(alarm).cancel()
    }

    @Test
    fun `when license is opened then send the event`() = runBlocking {
        val viewModel = createViewModel()
        viewModel.openLicense()
        assertEquals(SettingEvent.OPEN_LICENSE, viewModel.events.first())
    }

    @Test
    fun `when privacy policy is opened then send the event`() = runBlocking {
        val viewModel = createViewModel()
        viewModel.openPrivacyPolicy()
        assertEquals(SettingEvent.OPEN_PRIVACY_POLICY, viewModel.events.first())
    }

    private class FakeSettingStorage : SettingStorage {
        override var isDeadlineNotify = false
        override var isPrivacyPolicyAccepted = false
    }
}
