package com.phicdy.totoanticipation.feature.gamelist

import com.phicdy.totoanticipation.domain.Deadline
import com.phicdy.totoanticipation.domain.Game
import com.phicdy.totoanticipation.domain.League
import com.phicdy.totoanticipation.domain.Team
import com.phicdy.totoanticipation.domain.Toto
import com.phicdy.totoanticipation.domain.TotoInfo
import com.phicdy.totoanticipation.domain.TotoNumber
import com.phicdy.totoanticipation.repository.JLeagueRepository
import com.phicdy.totoanticipation.repository.RakutenTotoRepository
import com.phicdy.totoanticipation.scheduler.DeadlineAlarm
import com.phicdy.totoanticipation.storage.GameListStorage
import com.phicdy.totoanticipation.storage.SettingStorage
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.util.Calendar
import java.util.Date

@OptIn(ExperimentalCoroutinesApi::class)
class GameListViewModelTest {

    private val jLeagueRepository: JLeagueRepository = mockk()
    private val rakutenTotoRepository: RakutenTotoRepository = mockk()
    private val alarm: DeadlineAlarm = mockk()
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
        every { storage.deadlineTime(any()) } returns null
        every { storage.storeDeadlineTime(any(), any()) } just Runs
        every { settingStorage.isDeadlineNotify } returns false
        every { settingStorage.isPrivacyPolicyAccepted } returns true
        every { settingStorage.isPrivacyPolicyAccepted = any() } just Runs
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = GameListViewModel(
        jLeagueRepository, rakutenTotoRepository, storage, alarm, settingStorage
    )

    private fun createLoadedViewModel() = createViewModel().apply { loadGames() }

    @Test
    fun `when it is created then nothing is loaded yet`() {
        val viewModel = createViewModel()
        assertEquals(GameListUiState(), viewModel.uiState.value)
        coVerify(exactly = 0) { rakutenTotoRepository.fetchLatestToto() }
    }

    @Test
    fun `when load is called twice then fetch only once`() {
        val viewModel = createViewModel()
        viewModel.loadGames()
        viewModel.loadGames()
        coVerify(exactly = 1) { rakutenTotoRepository.fetchLatestToto() }
    }

    @Test
    fun `when games are loaded then the list is visible`() {
        val state = createLoadedViewModel().uiState.value
        assertTrue(state.isListVisible)
        assertFalse(state.isLoading)
        assertFalse(state.isEmptyVisible)
        assertEquals(GameItem("鹿島", "浦和", 1, 2, Game.Anticipation.HOME), state.games[0])
    }

    @Test
    fun `when toto is not for sale then empty view is visible without anticipation menu`() {
        coEvery { rakutenTotoRepository.fetchLatestToto() } returns Toto(Toto.DEFAULT_NUMBER, Date())
        val state = createLoadedViewModel().uiState.value
        assertTrue(state.isEmptyVisible)
        assertFalse(state.isListVisible)
        assertFalse(state.isAnticipationMenuVisible)
        assertFalse(state.isLoading)
    }

    @Test
    fun `when anticipation is selected then only the game is updated`() {
        val viewModel = createLoadedViewModel()
        viewModel.selectAnticipation(0, Game.Anticipation.DRAW)
        assertEquals(
            listOf(Game.Anticipation.DRAW, Game.Anticipation.HOME),
            viewModel.uiState.value.games.map { it.anticipation }
        )
        verify { storage.store(any(), any()) }
    }

    @Test
    fun `when game with ranking is clicked then open team info`() = runTest {
        val viewModel = createLoadedViewModel()
        viewModel.openTeamInfo(viewModel.uiState.value.games[0])
        assertEquals(GameListEvent.OpenTeamInfo("鹿島", "浦和"), viewModel.events.first())
    }

    @Test
    fun `when game without ranking is clicked then show not supported message`() = runTest {
        val viewModel = createLoadedViewModel()
        viewModel.openTeamInfo(viewModel.uiState.value.games[1])
        assertEquals(
            GameListEvent.ShowMessage(GameListMessage.FOREIGN_LEAGUE_NOT_SUPPORTED),
            viewModel.events.first()
        )
    }

    @Test
    fun `when privacy policy is accepted then close the dialog and store`() {
        every { settingStorage.isPrivacyPolicyAccepted } returns false
        val viewModel = createLoadedViewModel()
        assertTrue(viewModel.uiState.value.isPrivacyPolicyDialogVisible)
        viewModel.acceptPrivacyPolicy()
        assertFalse(viewModel.uiState.value.isPrivacyPolicyDialogVisible)
        verify { settingStorage.isPrivacyPolicyAccepted = true }
    }

    @Test
    fun `when position is out of range then do not store`() {
        val viewModel = createLoadedViewModel()
        viewModel.selectAnticipation(-1, Game.Anticipation.DRAW)
        viewModel.selectAnticipation(2, Game.Anticipation.DRAW)
        verify(exactly = 0) { storage.store(any(), any()) }
    }

    @Test
    fun `when setting is opened then send the event`() = runTest {
        val viewModel = createLoadedViewModel()
        viewModel.openSetting()
        assertEquals(GameListEvent.OpenSetting, viewModel.events.first())
    }

    @Test
    fun `when deadline notification is enabled then set alarm`() {
        val deadline = Date()
        coEvery { rakutenTotoRepository.fetchLatestToto() } returns Toto("1", deadline)
        every { settingStorage.isDeadlineNotify } returns true
        every { alarm.setAtNoonOf(deadline) } just Runs
        createLoadedViewModel()
        verify { alarm.setAtNoonOf(deadline) }
    }

    @Test
    fun `when toto info is not found then empty view is visible`() {
        mockFetch(totoInfo = null)
        val state = createLoadedViewModel().uiState.value
        assertTrue(state.isEmptyVisible)
        assertFalse(state.isListVisible)
        assertFalse(state.isLoading)
    }

    @Test
    fun `when games are not stored then fetch and store them with the title`() {
        val games = listOf(Game("home", "away"))
        val toto = mockFetch(TotoInfo(games, Deadline("12:34")))
        every { storage.deadlineTime("1") } returns Deadline("12:34")
        val state = createLoadedViewModel().uiState.value
        verify { storage.storeDeadlineTime("1", Deadline("12:34")) }
        assertEquals(GameListUiState.Title("1", "01/01 12:34"), state.title)
        assertTrue(state.isListVisible)
        assertFalse(state.isLoading)
        verify { storage.store(toto, games) }
    }

    @Test
    fun `when games are stored then show the title with the stored deadline time`() {
        mockStoredGames()
        every { storage.deadlineTime("1") } returns Deadline("12:34")
        assertEquals(
            GameListUiState.Title("1", "01/01 12:34"),
            createLoadedViewModel().uiState.value.title
        )
        coVerify(exactly = 0) { rakutenTotoRepository.fetchTotoInfo(any()) }
    }

    @Test
    fun `when deadline time is not stored then show the title only with the date`() {
        mockStoredGames()
        assertEquals(
            GameListUiState.Title("1", "01/01"),
            createLoadedViewModel().uiState.value.title
        )
    }

    @Test
    fun `when fetching toto fails then show the error without anticipation menu`() {
        coEvery { rakutenTotoRepository.fetchLatestToto() } throws IOException()
        assertError(createLoadedViewModel().uiState.value)
    }

    @Test
    fun `when fetching ranking fails then show the error and do not store`() {
        mockFetch(TotoInfo(listOf(Game("FC東京", "横浜FM")), Deadline("12:34")))
        coEvery { jLeagueRepository.fetchJ2Ranking() } throws IOException()
        assertError(createLoadedViewModel().uiState.value)
        verify(exactly = 0) { storage.store(any(), any()) }
    }

    @Test
    fun `when load is called again after an error then the list is visible`() {
        coEvery { rakutenTotoRepository.fetchLatestToto() } throws IOException() andThen Toto("1", Date())
        val viewModel = createLoadedViewModel()
        viewModel.loadGames()
        val state = viewModel.uiState.value
        assertTrue(state.isListVisible)
        assertTrue(state.isAnticipationMenuVisible)
        assertFalse(state.isErrorVisible)
        assertFalse(state.isLoading)
    }

    @Test
    fun `when teams are in J1 then set rankings`() {
        mockFetch(TotoInfo(listOf(Game("FC東京", "横浜FM")), Deadline("12:34")))
        coEvery { jLeagueRepository.fetchJ1Ranking() } returns rankings
        assertRankings()
    }

    @Test
    fun `when teams are in J2 then set rankings`() {
        mockFetch(TotoInfo(listOf(Game("FC東京", "横浜FM")), Deadline("12:34")))
        coEvery { jLeagueRepository.fetchJ2Ranking() } returns rankings
        assertRankings()
    }

    @Test
    fun `when teams are in J3 then set rankings`() {
        mockFetch(TotoInfo(listOf(Game("FC東京", "横浜FM")), Deadline("12:34")))
        coEvery { jLeagueRepository.fetchJ3Ranking() } returns rankings
        assertRankings()
    }

    @Test
    fun `when auto anticipation finishes then update and store the games`() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        every { storage.list("1") } returns listOf(
            Game("鹿島", "浦和").apply {
                homeRanking = 10
                awayRanking = 1
            }
        )
        val viewModel = createLoadedViewModel()
        viewModel.startAutoAnticipation()
        assertTrue(viewModel.uiState.value.isLoading)
        verify(exactly = 0) { storage.store(any(), any()) }

        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(Game.Anticipation.AWAY, state.games[0].anticipation)
        verify { storage.store(any(), any()) }
        assertEquals(
            listOf(
                GameListEvent.ShowMessage(GameListMessage.ANTICIPATION_STARTED),
                GameListEvent.ShowMessage(GameListMessage.ANTICIPATION_FINISHED)
            ),
            viewModel.events.take(2).toList()
        )
    }

    @Test
    fun `when a game has no ranking then auto anticipation is not supported`() = runTest {
        val viewModel = createLoadedViewModel()
        viewModel.startAutoAnticipation()
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            GameListEvent.ShowMessage(GameListMessage.ANTICIPATION_NOT_SUPPORTED),
            viewModel.events.first()
        )
    }

    private val rankings = listOf(
        Team("ＦＣ東京", League.J1, 1),
        Team("横浜Ｆ・マリノス", League.J1, 2)
    )

    private fun assertRankings() {
        val game = createLoadedViewModel().uiState.value.games[0]
        assertEquals(1, game.homeRanking)
        assertEquals(2, game.awayRanking)
    }

    private fun assertError(state: GameListUiState) {
        assertTrue(state.isErrorVisible)
        assertFalse(state.isAnticipationMenuVisible)
        assertFalse(state.isListVisible)
        assertFalse(state.isEmptyVisible)
        assertFalse(state.isLoading)
    }

    private fun mockStoredGames() {
        mockFetch(totoInfo = null)
        every { storage.list("1") } returns listOf(Game("鹿島", "浦和"))
    }

    private fun mockFetch(totoInfo: TotoInfo?): Toto {
        val deadline = Calendar.getInstance().apply { set(2019, 0, 1, 12, 34) }.time
        val toto = Toto("1", deadline)
        coEvery { rakutenTotoRepository.fetchLatestToto() } returns toto
        every { storage.list("1") } returns emptyList()
        coEvery { jLeagueRepository.fetchJ1Ranking() } returns emptyList()
        coEvery { jLeagueRepository.fetchJ2Ranking() } returns emptyList()
        coEvery { jLeagueRepository.fetchJ3Ranking() } returns emptyList()
        coEvery { rakutenTotoRepository.fetchTotoInfo(TotoNumber("1")) } returns totoInfo
        return toto
    }
}
