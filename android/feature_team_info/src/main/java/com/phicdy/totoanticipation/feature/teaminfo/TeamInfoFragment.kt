package com.phicdy.totoanticipation.feature.teaminfo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import com.phicdy.totoanticipation.ui_common.TotoAnticipationTheme

class TeamInfoFragment : Fragment() {

    private val args: TeamInfoFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            TotoAnticipationTheme {
                TeamInfoScreen(homeTeam = args.homeTeam, awayTeam = args.awayTeam)
            }
        }
    }
}
