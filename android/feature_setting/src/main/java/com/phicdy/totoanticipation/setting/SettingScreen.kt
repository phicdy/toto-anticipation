package com.phicdy.totoanticipation.setting

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phicdy.totoanticipation.ui_common.AppTopBar
import kotlinx.coroutines.launch

private const val PRIVACY_POLICY_URL = "https://toto-anticipation.netlify.com/privacy-policy.html"

@Composable
fun SettingScreen(viewModel: SettingViewModel, onOpenLicense: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context by rememberUpdatedState(LocalContext.current)
    val noBrowserMessage by rememberUpdatedState(stringResource(R.string.error_no_browser))
    val currentOnOpenLicense by rememberUpdatedState(onOpenLicense)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                SettingEvent.OPEN_LICENSE -> currentOnOpenLicense()
                SettingEvent.OPEN_PRIVACY_POLICY -> try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL)))
                } catch (_: ActivityNotFoundException) {
                    launch { snackbarHostState.showSnackbar(noBrowserMessage) }
                }
            }
        }
    }

    SettingContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onDeadlineNotificationChange = viewModel::updateDeadlineNotification,
        onLicenseClick = viewModel::openLicense,
        onPrivacyPolicyClick = viewModel::openPrivacyPolicy
    )
}

@Composable
internal fun SettingContent(
    uiState: SettingUiState,
    snackbarHostState: SnackbarHostState,
    onDeadlineNotificationChange: (Boolean) -> Unit,
    onLicenseClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit
) {
    Scaffold(
        topBar = { AppTopBar(stringResource(R.string.setting)) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Category(R.string.setting_notification)
            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_title_deadline_notification)) },
                trailingContent = { Switch(checked = uiState.isDeadlineNotify, onCheckedChange = null) },
                modifier = Modifier.toggleable(
                    value = uiState.isDeadlineNotify,
                    role = Role.Switch,
                    onValueChange = onDeadlineNotificationChange
                )
            )
            Category(R.string.setting_other)
            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_title_license_info)) },
                modifier = Modifier.clickable(onClick = onLicenseClick)
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.setting_title_privacy_policy)) },
                modifier = Modifier.clickable(onClick = onPrivacyPolicyClick)
            )
        }
    }
}

@Composable
private fun Category(@StringRes title: Int) {
    Text(
        text = stringResource(title),
        modifier = Modifier
            .padding(start = 16.dp, top = 24.dp, end = 16.dp, bottom = 8.dp)
            .semantics { heading() },
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleSmall
    )
}
