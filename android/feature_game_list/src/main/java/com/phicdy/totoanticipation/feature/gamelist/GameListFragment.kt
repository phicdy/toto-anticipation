package com.phicdy.totoanticipation.feature.gamelist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.phicdy.totoanticipation.advertisement.AdProvider
import com.phicdy.totoanticipation.domain.Game
import com.phicdy.totoanticipation.intentprovider.IntentProvider
import com.phicdy.totoanticipation.ui_common.TotoAnticipationTheme
import dagger.android.support.DaggerFragment
import javax.inject.Inject
import javax.inject.Provider

class GameListFragment : DaggerFragment() {

    @Inject
    lateinit var viewModelProvider: Provider<GameListViewModel>

    @Inject
    lateinit var adProvider: AdProvider

    @Inject
    lateinit var intentProvider: IntentProvider

    private val viewModel: GameListViewModel by viewModels {
        viewModelFactory { initializer { viewModelProvider.get() } }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            TotoAnticipationTheme {
                GameListScreen(
                    viewModel = viewModel,
                    adProvider = adProvider,
                    onOpenSetting = { intentProvider.setting(this@GameListFragment) },
                    onOpenTeamInfo = { homeTeam, awayTeam ->
                        intentProvider.teamInfo(this@GameListFragment, Game(homeTeam, awayTeam))
                    },
                    onPrivacyPolicyDeclined = { activity?.finish() }
                )
            }
        }
    }
}
