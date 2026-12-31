package com.phicdy.totoanticipation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.phicdy.totoanticipation.advertisement.AdProvider
import com.phicdy.totoanticipation.feature.gamelist.GameListScreen
import com.phicdy.totoanticipation.feature.gamelist.GameListViewModel
import com.phicdy.totoanticipation.feature.license.LicenseScreen
import com.phicdy.totoanticipation.feature.teaminfo.TeamInfoScreen
import com.phicdy.totoanticipation.setting.SettingScreen
import com.phicdy.totoanticipation.setting.SettingViewModel
import kotlinx.serialization.Serializable
import javax.inject.Provider

@Serializable
internal data object GameListRoute

@Serializable
internal data object SettingRoute

@Serializable
internal data object LicenseRoute

@Serializable
internal data class TeamInfoRoute(val homeTeam: String, val awayTeam: String)

@Composable
fun TotoAnticipationNavHost(
    adProvider: AdProvider,
    gameListViewModel: Provider<GameListViewModel>,
    settingViewModel: Provider<SettingViewModel>,
    onFinish: () -> Unit
) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = GameListRoute) {
        composable<GameListRoute> {
            GameListScreen(
                viewModel = viewModel { gameListViewModel.get() },
                adProvider = adProvider,
                onOpenSetting = {
                    navController.navigate(SettingRoute) { launchSingleTop = true }
                },
                onOpenTeamInfo = { homeTeam, awayTeam ->
                    navController.navigate(TeamInfoRoute(homeTeam, awayTeam)) { launchSingleTop = true }
                },
                onPrivacyPolicyDeclined = onFinish
            )
        }
        composable<SettingRoute> {
            SettingScreen(
                viewModel = viewModel { settingViewModel.get() },
                onOpenLicense = {
                    navController.navigate(LicenseRoute) { launchSingleTop = true }
                }
            )
        }
        composable<LicenseRoute> {
            LicenseScreen()
        }
        composable<TeamInfoRoute> { entry ->
            val route = entry.toRoute<TeamInfoRoute>()
            TeamInfoScreen(homeTeam = route.homeTeam, awayTeam = route.awayTeam)
        }
    }
}
