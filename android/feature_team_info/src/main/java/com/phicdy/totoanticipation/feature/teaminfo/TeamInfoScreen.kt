package com.phicdy.totoanticipation.feature.teaminfo

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import com.phicdy.totoanticipation.domain.TeamInfoMapper
import com.phicdy.totoanticipation.ui_common.AppTopBar

private enum class Tab(@param:DrawableRes val icon: Int, @param:StringRes val label: Int) {
    HOME(R.drawable.ic_home_black_24dp, R.string.title_home),
    AWAY(R.drawable.ic_directions_bus_black_24dp, R.string.title_away)
}

@Composable
fun TeamInfoScreen(homeTeam: String, awayTeam: String) {
    TeamInfoContent(homeTeam = homeTeam, awayTeam = awayTeam) { team, modifier ->
        TeamNews(team = team, modifier = modifier)
    }
}

@Composable
internal fun TeamInfoContent(
    homeTeam: String,
    awayTeam: String,
    news: @Composable (team: String, modifier: Modifier) -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(Tab.HOME) }
    Scaffold(
        topBar = { AppTopBar("$homeTeam vs $awayTeam") },
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == selectedTab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(stringResource(tab.label)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        // Use a WebView per team not to share the browsing history
        key(selectedTab) {
            news(
                if (selectedTab == Tab.HOME) homeTeam else awayTeam,
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun TeamNews(team: String, modifier: Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                webViewClient = WebViewClient()
                loadUrl(TeamInfoMapper().yahooNewsUrl(team))
            }
        },
        onRelease = { it.destroy() }
    )
}
