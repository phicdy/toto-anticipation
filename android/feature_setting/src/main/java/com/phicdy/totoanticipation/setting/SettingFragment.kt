package com.phicdy.totoanticipation.setting

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.phicdy.totoanticipation.intentprovider.IntentProvider
import com.phicdy.totoanticipation.ui_common.TotoAnticipationTheme
import dagger.android.support.DaggerFragment
import javax.inject.Inject
import javax.inject.Provider

class SettingFragment : DaggerFragment() {

    @Inject
    lateinit var viewModelProvider: Provider<SettingViewModel>

    @Inject
    lateinit var intentProvider: IntentProvider

    private val viewModel: SettingViewModel by viewModels {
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
                SettingScreen(
                    viewModel = viewModel,
                    onOpenLicense = { intentProvider.license(this@SettingFragment) }
                )
            }
        }
    }
}
