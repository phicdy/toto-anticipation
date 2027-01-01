package com.phicdy.totoanticipation.feature.gamelist

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phicdy.totoanticipation.advertisement.AdProvider
import com.phicdy.totoanticipation.domain.Game
import com.phicdy.totoanticipation.ui_common.AppTopBar
import kotlinx.coroutines.launch

@Composable
fun GameListScreen(
    viewModel: GameListViewModel,
    adProvider: AdProvider,
    onOpenSetting: () -> Unit,
    onOpenTeamInfo: (homeTeam: String, awayTeam: String) -> Unit,
    onPrivacyPolicyDeclined: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources by rememberUpdatedState(LocalResources.current)
    val currentOnOpenSetting by rememberUpdatedState(onOpenSetting)
    val currentOnOpenTeamInfo by rememberUpdatedState(onOpenTeamInfo)

    LaunchedEffect(viewModel) { viewModel.loadGames() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is GameListEvent.ShowMessage -> {
                    // Show only the latest message
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val message = resources.getString(event.message.stringRes())
                    launch { snackbarHostState.showSnackbar(message) }
                }

                is GameListEvent.OpenTeamInfo ->
                    currentOnOpenTeamInfo(event.homeTeam, event.awayTeam)

                GameListEvent.OpenSetting -> currentOnOpenSetting()
            }
        }
    }

    GameListContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onRetryClick = viewModel::loadGames,
        onAutoAnticipationClick = viewModel::startAutoAnticipation,
        onSettingClick = viewModel::openSetting,
        onGameClick = viewModel::openTeamInfo,
        onAnticipationSelect = viewModel::selectAnticipation,
        ad = { modifier -> adProvider.GameListBanner(modifier) }
    )

    if (uiState.isPrivacyPolicyDialogVisible) {
        PrivacyPolicyDialog(
            onAccept = viewModel::acceptPrivacyPolicy,
            onDecline = onPrivacyPolicyDeclined
        )
    }
}

@Composable
internal fun GameListContent(
    uiState: GameListUiState,
    snackbarHostState: SnackbarHostState,
    onRetryClick: () -> Unit,
    onAutoAnticipationClick: () -> Unit,
    onSettingClick: () -> Unit,
    onGameClick: (GameItem) -> Unit,
    onAnticipationSelect: (position: Int, Game.Anticipation) -> Unit,
    ad: @Composable (Modifier) -> Unit
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = uiState.title?.let { stringResource(R.string.top_title, it.xxTh, it.deadline) }
                    ?: stringResource(R.string.app_name)
            ) {
                if (uiState.isAnticipationMenuVisible) {
                    ActionButton(
                        R.drawable.ic_input_black_24dp,
                        R.string.auto_anticipation,
                        onAutoAnticipationClick
                    )
                }
                ActionButton(R.drawable.ic_settings_black_24dp, R.string.setting, onSettingClick)
            }
        },
        bottomBar = {
            // No ad on a screen without content
            if (uiState.isListVisible) AdArea(ad)
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isListVisible) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(uiState.games) { position, game ->
                        GameCard(
                            game = game,
                            onClick = { onGameClick(game) },
                            onAnticipationSelect = { onAnticipationSelect(position, it) }
                        )
                    }
                }
            }
            if (uiState.isEmptyVisible) {
                Text(
                    text = stringResource(R.string.toto_not_for_sale),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            if (uiState.isErrorVisible) {
                LoadError(onRetryClick, Modifier.align(Alignment.Center))
            }
            if (uiState.isLoading) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        }
    }
}

/**
 * Keeps the ad out of the scrolling list and apart from the tappable game cards, so that it is not
 * mistaken for a list item. AdMob can stop serving ads for such a placement.
 */
@Composable
private fun AdArea(ad: @Composable (Modifier) -> Unit) {
    Surface(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalDivider()
            Text(
                text = stringResource(R.string.ad_label),
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                style = MaterialTheme.typography.labelSmall
            )
            // Reserve the banner height so that the layout does not move when the ad is loaded
            Box(Modifier.padding(bottom = 8.dp).heightIn(min = 50.dp)) {
                ad(Modifier)
            }
        }
    }
}

@Composable
private fun LoadError(onRetryClick: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.load_error))
        Button(onClick = onRetryClick) { Text(stringResource(R.string.retry)) }
    }
}

@Composable
private fun ActionButton(@DrawableRes icon: Int, @StringRes label: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(painter = painterResource(icon), contentDescription = stringResource(label))
    }
}

@Composable
private fun GameCard(
    game: GameItem,
    onClick: () -> Unit,
    onAnticipationSelect: (Game.Anticipation) -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.background_card)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TeamLabel(game.homeRanking, game.homeTeam)
                Text(stringResource(R.string.vs), style = MaterialTheme.typography.bodyLarge)
                TeamLabel(game.awayRanking, game.awayTeam)
            }
            Icon(
                painter = painterResource(R.drawable.ic_info_outline_black_24dp),
                contentDescription = stringResource(R.string.team_info)
            )
        }
        FlowRow(
            modifier = Modifier
                .padding(start = 16.dp, end = 8.dp, bottom = 4.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnticipationOption(R.string.home_win, Game.Anticipation.HOME, game, onAnticipationSelect)
            AnticipationOption(R.string.draw, Game.Anticipation.DRAW, game, onAnticipationSelect)
            AnticipationOption(R.string.away_win, Game.Anticipation.AWAY, game, onAnticipationSelect)
        }
    }
}

@Composable
private fun TeamLabel(ranking: Int, team: String) {
    val rank = if (ranking == Game.defaultRank) "- " else ranking.toString()
    Text(
        text = stringResource(R.string.team_label, rank, team),
        style = MaterialTheme.typography.bodyLarge
    )
}

@Composable
private fun AnticipationOption(
    @StringRes label: Int,
    anticipation: Game.Anticipation,
    game: GameItem,
    onSelect: (Game.Anticipation) -> Unit
) {
    val selected = game.anticipation == anticipation
    Row(
        modifier = Modifier
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = { onSelect(anticipation) }
            )
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(text = stringResource(label), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun PrivacyPolicyDialog(onAccept: () -> Unit, onDecline: () -> Unit) {
    val html = stringResource(R.string.privacy_policy_message)
    val linkColor = MaterialTheme.colorScheme.primary
    val message = remember(html, linkColor) {
        AnnotatedString.fromHtml(
            html,
            linkStyles = TextLinkStyles(
                SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline)
            )
        )
    }
    AlertDialog(
        // Users have to choose accept or not
        onDismissRequest = {},
        modifier = Modifier.padding(horizontal = 24.dp),
        // With the platform default width, the window is measured with two widths and a text
        // with links is laid out again endlessly
        properties = DialogProperties(usePlatformDefaultWidth = false),
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onAccept) { Text(stringResource(R.string.accept)) } },
        dismissButton = { TextButton(onClick = onDecline) { Text(stringResource(R.string.not_accept)) } }
    )
}

@StringRes
private fun GameListMessage.stringRes(): Int = when (this) {
    GameListMessage.ANTICIPATION_STARTED -> R.string.start_auto_anticipation
    GameListMessage.ANTICIPATION_FINISHED -> R.string.finish_auto_anticipation
    GameListMessage.ANTICIPATION_NOT_SUPPORTED -> R.string.anticipation_not_support
    GameListMessage.FOREIGN_LEAGUE_NOT_SUPPORTED -> R.string.not_support_foreign_league
}
