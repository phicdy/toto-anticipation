package com.phicdy.totoanticipation.feature.gamelist

import com.phicdy.totoanticipation.domain.Game
import com.phicdy.totoanticipation.domain.Toto
import com.phicdy.totoanticipation.repository.RakutenTotoRepository
import com.phicdy.totoanticipation.storage.GameListStorage
import com.phicdy.totoanticipation.storage.SettingStorage
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Date

@OptIn(ExperimentalCoroutinesApi::class)
class GameListViewModelTest {

    private val rakutenTotoRepository: RakutenTotoRepository = mockk()
    private val storage: GameListStorage = mockk()
    private val settingStorage: SettingStorage = mockk()

    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        coEvery { rakutenTotoRepository.fetchLatestToto() } returns Toto("1", Date())
        every { storage.list("1") } returns listOf(
            Game("鹿島", "浦和").apply {
                homeRanking = 1
                awayRanking = 2
            },
            Game("home", "away")
        )
        every { storage.store(any(), any()) } just Runs
        every { settingStorage.isDeadlineNotify } returns false
        every { settingStorage.isPrivacyPolicyAccepted } returns true
        every { settingStorage.isPrivacyPolicyAccepted = any() } just Runs
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = GameListViewModel(
        mockk(), rakutenTotoRepository, storage, mockk(), settingStorage
    )

    @Test
    fun `when games are loaded then the list is visible`() {
        val state = createViewModel().uiState.value
        assertTrue(state.isListVisible)
        assertFalse(state.isLoading)
        assertFalse(state.isEmptyVisible)
        assertEquals(GameItem("鹿島", "浦和", 1, 2, Game.Anticipation.HOME), state.games[0])
    }

    @Test
    fun `when toto is not for sale then empty view is visible without anticipation menu`() {
        coEvery { rakutenTotoRepository.fetchLatestToto() } returns Toto(Toto.DEFAULT_NUMBER, Date())
        val state = createViewModel().uiState.value
        assertTrue(state.isEmptyVisible)
        assertFalse(state.isListVisible)
        assertFalse(state.isAnticipationMenuVisible)
        assertFalse(state.isLoading)
    }

    @Test
    fun `when anticipation is selected then only the game is updated`() {
        val viewModel = createViewModel()
        viewModel.onAnticipationSelected(0, Game.Anticipation.DRAW)
        assertEquals(
            listOf(Game.Anticipation.DRAW, Game.Anticipation.HOME),
            viewModel.uiState.value.games.map { it.anticipation }
        )
        verify { storage.store(any(), any()) }
    }

    @Test
    fun `when game with ranking is clicked then open team info`() = runTest {
        val viewModel = createViewModel()
        viewModel.onGameClicked(viewModel.uiState.value.games[0])
        assertEquals(GameListEvent.OpenTeamInfo("鹿島", "浦和"), viewModel.events.first())
    }

    @Test
    fun `when game without ranking is clicked then show not supported message`() = runTest {
        val viewModel = createViewModel()
        viewModel.onGameClicked(viewModel.uiState.value.games[1])
        assertEquals(
            GameListEvent.ShowMessage(R.string.not_support_foreign_league),
            viewModel.events.first()
        )
    }

    @Test
    fun `when privacy policy is accepted then close the dialog and store`() {
        every { settingStorage.isPrivacyPolicyAccepted } returns false
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.isPrivacyPolicyDialogVisible)
        viewModel.onPrivacyPolicyAccepted()
        assertFalse(viewModel.uiState.value.isPrivacyPolicyDialogVisible)
        verify { settingStorage.isPrivacyPolicyAccepted = true }
    }
}
