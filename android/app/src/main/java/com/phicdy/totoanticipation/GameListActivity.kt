package com.phicdy.totoanticipation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.phicdy.totoanticipation.advertisement.AdProvider
import com.phicdy.totoanticipation.feature.gamelist.GameListViewModel
import com.phicdy.totoanticipation.setting.SettingViewModel
import com.phicdy.totoanticipation.ui_common.TotoAnticipationTheme
import dagger.android.AndroidInjection
import javax.inject.Inject
import javax.inject.Provider

class GameListActivity : ComponentActivity() {

    @Inject
    lateinit var adProvider: AdProvider

    @Inject
    lateinit var gameListViewModel: Provider<GameListViewModel>

    @Inject
    lateinit var settingViewModel: Provider<SettingViewModel>

    override fun onCreate(savedInstanceState: Bundle?) {
        AndroidInjection.inject(this)
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            TotoAnticipationTheme {
                TotoAnticipationNavHost(
                    adProvider = adProvider,
                    gameListViewModel = gameListViewModel,
                    settingViewModel = settingViewModel,
                    onFinish = ::finish
                )
            }
        }
    }
}
