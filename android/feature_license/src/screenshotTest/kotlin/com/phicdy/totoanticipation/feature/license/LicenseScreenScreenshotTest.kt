package com.phicdy.totoanticipation.feature.license

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.phicdy.totoanticipation.ui_common.TotoAnticipationTheme

/** WebView is drawn as a gray box by the preview renderer. */
@PreviewTest
@Preview(widthDp = 360, heightDp = 640, locale = "ja")
@Composable
fun LicenseScreenPreview() {
    TotoAnticipationTheme {
        LicenseScreen()
    }
}
