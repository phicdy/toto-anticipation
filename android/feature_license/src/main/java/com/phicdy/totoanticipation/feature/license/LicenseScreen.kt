package com.phicdy.totoanticipation.feature.license

import android.webkit.WebView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.phicdy.totoanticipation.ui_common.AppTopBar

@Composable
fun LicenseScreen() {
    Scaffold(
        topBar = { AppTopBar(stringResource(R.string.setting_title_license_info)) }
    ) { innerPadding ->
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
            factory = { context ->
                WebView(context).apply { loadUrl("file:///android_asset/license.html") }
            },
            onRelease = { it.destroy() }
        )
    }
}
