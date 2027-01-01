package com.phicdy.totoanticipation.feature.gamelist

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phicdy.totoanticipation.domain.AutoAnticipation
import com.phicdy.totoanticipation.domain.Deadline
import com.phicdy.totoanticipation.domain.Game
import com.phicdy.totoanticipation.domain.TeamInfoMapper
import com.phicdy.totoanticipation.domain.Toto
import com.phicdy.totoanticipation.domain.TotoNumber
import com.phicdy.totoanticipation.repository.JLeagueRepository
import com.phicdy.totoanticipation.repository.RakutenTotoRepository
import com.phicdy.totoanticipation.scheduler.DeadlineAlarm
import com.phicdy.totoanticipation.storage.GameListStorage
import com.phicdy.totoanticipation.storage.SettingStorage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

class GameListViewModel @Inject constructor(
    private val jLeagueRepository: JLeagueRepository,
    private val rakutenTotoRepository: RakutenTotoRepository,
    private val storage: GameListStorage,
    private val alarm: DeadlineAlarm,
    private val settingStorage: SettingStorage
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(GameListUiState())
    val uiState: StateFlow<GameListUiState> = mutableUiState.asStateFlow()

    private val eventChannel = Channel<GameListEvent>(Channel.BUFFERED)
    val events: Flow<GameListEvent> = eventChannel.receiveAsFlow()

    private var toto = Toto(Toto.DEFAULT_NUMBER, Date())
    private var games: List<Game> = emptyList()

    private var isLoadStarted = false

    /**
     * Loads the games only once, so it is safe to call this again when the screen is shown again.
     * If the last load failed, this loads them again.
     */
    fun loadGames() {
        if (isLoadStarted) return
        isLoadStarted = true
        viewModelScope.launch {
            try {
                loadTotoAndGames()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Not only network errors, the parsers also fail if the layout of the sites changes
                Log.w(TAG, "Failed to load games", e)
                isLoadStarted = false
                mutableUiState.update {
                    it.copy(isLoading = false, isErrorVisible = true, isAnticipationMenuVisible = false)
                }
            }
        }
    }

    fun startAutoAnticipation() {
        if (games.any { !hasRanking(it.homeRanking, it.awayRanking) }) {
            showMessage(GameListMessage.ANTICIPATION_NOT_SUPPORTED)
            return
        }
        showMessage(GameListMessage.ANTICIPATION_STARTED)
        mutableUiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            delay(AUTO_ANTICIPATION_MILLIS)
            AutoAnticipation().exec(games)
            storage.store(toto, games)
            mutableUiState.update { it.copy(isLoading = false, games = createGameItems()) }
            showMessage(GameListMessage.ANTICIPATION_FINISHED)
        }
    }

    fun openSetting() {
        eventChannel.trySend(GameListEvent.OpenSetting)
    }

    fun selectAnticipation(position: Int, anticipation: Game.Anticipation) {
        val game = games.getOrNull(position) ?: return
        game.anticipation = anticipation
        storage.store(toto, games)
        mutableUiState.update { it.copy(games = createGameItems()) }
    }

    fun openTeamInfo(game: GameItem) {
        if (hasRanking(game.homeRanking, game.awayRanking)) {
            eventChannel.trySend(GameListEvent.OpenTeamInfo(game.homeTeam, game.awayTeam))
        } else {
            showMessage(GameListMessage.FOREIGN_LEAGUE_NOT_SUPPORTED)
        }
    }

    fun acceptPrivacyPolicy() {
        settingStorage.isPrivacyPolicyAccepted = true
        mutableUiState.update { it.copy(isPrivacyPolicyDialogVisible = false) }
    }

    private suspend fun loadTotoAndGames() {
        mutableUiState.update {
            it.copy(isLoading = true, isErrorVisible = false, isAnticipationMenuVisible = true)
        }
        toto = rakutenTotoRepository.fetchLatestToto()
        if (toto.number == Toto.DEFAULT_NUMBER) {
            mutableUiState.update {
                it.copy(isLoading = false, isEmptyVisible = true, isAnticipationMenuVisible = false)
            }
            return
        }
        if (settingStorage.isDeadlineNotify) alarm.setAtNoonOf(toto.deadline)
        games = storage.list(toto.number)
        if (games.isEmpty() && !fetchGames()) {
            mutableUiState.update { it.copy(isLoading = false, isEmptyVisible = true) }
            return
        }
        mutableUiState.update {
            it.copy(
                title = createTitle(storage.deadlineTime(toto.number)),
                isLoading = false,
                isListVisible = true,
                isPrivacyPolicyDialogVisible = !settingStorage.isPrivacyPolicyAccepted,
                games = createGameItems()
            )
        }
    }

    /** Returns false if there is no information of the toto */
    private suspend fun fetchGames(): Boolean {
        val rankings = listOf(
            jLeagueRepository.fetchJ1Ranking(),
            jLeagueRepository.fetchJ2Ranking(),
            jLeagueRepository.fetchJ3Ranking()
        ).flatten()
        val totoInfo = rakutenTotoRepository.fetchTotoInfo(TotoNumber(toto.number)) ?: return false

        val teamInfoMapper = TeamInfoMapper()
        fun rankingOf(team: String): Int? {
            val fullName = teamInfoMapper.fullNameForJLeagueRanking(team)
            return rankings.firstOrNull { it.name == fullName }?.ranking
        }
        games = totoInfo.games
        for (game in games) {
            val homeRanking = rankingOf(game.homeTeam) ?: continue
            val awayRanking = rankingOf(game.awayTeam) ?: continue
            game.homeRanking = homeRanking
            game.awayRanking = awayRanking
        }
        storage.store(toto, games)
        storage.storeDeadlineTime(toto.number, totoInfo.deadline)
        return true
    }

    /** Games stored by version 0.15 or older have no deadline time, so only the date is shown */
    private fun createTitle(deadlineTime: Deadline?): GameListUiState.Title {
        val date = SimpleDateFormat("MM/dd", Locale.JAPAN).format(toto.deadline)
        return GameListUiState.Title(toto.number, listOfNotNull(date, deadlineTime).joinToString(" "))
    }

    private fun hasRanking(homeRanking: Int, awayRanking: Int) =
        homeRanking != Game.defaultRank && awayRanking != Game.defaultRank

    private fun showMessage(message: GameListMessage) {
        eventChannel.trySend(GameListEvent.ShowMessage(message))
    }

    private fun createGameItems() = games.map {
        GameItem(it.homeTeam, it.awayTeam, it.homeRanking, it.awayRanking, it.anticipation)
    }

    private companion object {
        const val TAG = "GameList"
        const val AUTO_ANTICIPATION_MILLIS = 4000L
    }
}
