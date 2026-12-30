package com.phicdy.totoanticipation.setting

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.phicdy.totoanticipation.ui_common.TotoAnticipationTheme

@PreviewTest
@Preview(widthDp = 360, heightDp = 640, locale = "ja")
@Composable
fun SettingScreenNotificationOnPreview() {
    SettingScreenPreview(SettingUiState(isDeadlineNotify = true))
}

@PreviewTest
@Preview(widthDp = 360, heightDp = 640, locale = "ja")
@Composable
fun SettingScreenNotificationOffPreview() {
    SettingScreenPreview(SettingUiState(isDeadlineNotify = false))
}

@Composable
private fun SettingScreenPreview(uiState: SettingUiState) {
    TotoAnticipationTheme {
        SettingContent(
            uiState = uiState,
            snackbarHostState = remember { SnackbarHostState() },
            onDeadlineNotificationChange = {},
            onLicenseClick = {},
            onPrivacyPolicyClick = {}
        )
    }
}
