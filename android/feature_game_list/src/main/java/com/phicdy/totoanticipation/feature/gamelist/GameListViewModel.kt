package com.phicdy.totoanticipation.feature.gamelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phicdy.totoanticipation.domain.Game
import com.phicdy.totoanticipation.repository.JLeagueRepository
import com.phicdy.totoanticipation.repository.RakutenTotoRepository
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
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Converts calls from [GameListPresenter] to the state and the events for Compose
 */
class GameListViewModel @Inject constructor(
    jLeagueRepository: JLeagueRepository,
    rakutenTotoRepository: RakutenTotoRepository,
    storage: GameListStorage,
    alarm: DeadlineAlarm,
    settingStorage: SettingStorage
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameListUiState())
    val uiState: StateFlow<GameListUiState> = _uiState.asStateFlow()

    private val _events = Channel<GameListEvent>(Channel.BUFFERED)
    val events: Flow<GameListEvent> = _events.receiveAsFlow()

    private val view = object : GameListView {
        override fun initList() {
            updateGames()
            _uiState.update { it.copy(isListVisible = true) }
        }

        override fun hideList() = _uiState.update { it.copy(isListVisible = false) }

        override fun hideAnticipationMenu() =
            _uiState.update { it.copy(isAnticipationMenuVisible = false) }

        override fun setTitleFrom(xxTh: String, deadline: String) =
            _uiState.update { it.copy(title = GameListUiState.Title(xxTh, deadline)) }

        override fun startProgress() = _uiState.update { it.copy(isLoading = true) }

        override fun stopProgress() = _uiState.update { it.copy(isLoading = false) }

        override fun showEmptyView() = _uiState.update { it.copy(isEmptyVisible = true) }

        override fun goToSetting() {
            _events.trySend(GameListEvent.OpenSetting)
        }

        override fun showAnticipationStart() = showMessage(R.string.start_auto_anticipation)

        override fun showAnticipationFinish() = showMessage(R.string.finish_auto_anticipation)

        override fun showAnticipationNotSupport() = showMessage(R.string.anticipation_not_support)

        override fun notifyDataSetChanged() = updateGames()

        override fun showPrivacyPolicyDialog() =
            _uiState.update { it.copy(isPrivacyPolicyDialogVisible = true) }
    }

    private val presenter = GameListPresenter(
        view, jLeagueRepository, rakutenTotoRepository, storage, alarm, settingStorage
    )

    init {
        viewModelScope.launch { presenter.onCreate() }
    }

    fun startAutoAnticipation() = presenter.onOptionsAutoAnticipationSelected()

    fun openSetting() = presenter.onOptionsSettingSelected()

    fun selectAnticipation(position: Int, anticipation: Game.Anticipation) {
        when (anticipation) {
            Game.Anticipation.HOME -> presenter.onHomeRadioButtonClicked(position, true)
            Game.Anticipation.AWAY -> presenter.onAwayRadioButtonClicked(position, true)
            Game.Anticipation.DRAW -> presenter.onDrawRadioButtonClicked(position, true)
        }
        updateGames()
    }

    fun openTeamInfo(game: GameItem) {
        if (game.homeRanking == Game.defaultRank || game.awayRanking == Game.defaultRank) {
            showMessage(R.string.not_support_foreign_league)
        } else {
            _events.trySend(GameListEvent.OpenTeamInfo(game.homeTeam, game.awayTeam))
        }
    }

    fun acceptPrivacyPolicy() {
        presenter.onPrivacyPolicyAccepted()
        _uiState.update { it.copy(isPrivacyPolicyDialogVisible = false) }
    }

    private fun showMessage(messageRes: Int) {
        _events.trySend(GameListEvent.ShowMessage(messageRes))
    }

    private fun updateGames() {
        val games = List(presenter.gameSize()) { position ->
            with(presenter.gameAt(position)) {
                GameItem(homeTeam, awayTeam, homeRanking, awayRanking, anticipation)
            }
        }
        _uiState.update { it.copy(games = games) }
    }
}
