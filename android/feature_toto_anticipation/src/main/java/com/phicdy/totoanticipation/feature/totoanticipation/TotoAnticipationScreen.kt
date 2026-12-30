package com.phicdy.totoanticipation.feature.totoanticipation

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.phicdy.totoanticipation.domain.Game
import com.phicdy.totoanticipation.ui_common.AppTopBar

@Composable
fun TotoAnticipationScreen(title: String, totoNum: String, games: () -> List<Game>) {
    val context = LocalContext.current
    val webView = remember(context) { WebView(context) }
    val presenter = remember(webView, totoNum) {
        TotoAnticipationPresenter(totoNum).apply {
            view = TotoAnticipationWebView(webView) { url -> onPageFinished(url, games()) }
            onCreate()
        }
    }
    LifecycleResumeEffect(presenter) {
        presenter.onResume()
        onPauseOrDispose {}
    }

    Scaffold(topBar = { AppTopBar(title) }) { innerPadding ->
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            factory = { webView },
            onRelease = { it.destroy() }
        )
    }
}

private class TotoAnticipationWebView(
    private val webView: WebView,
    private val onPageFinished: (url: String) -> Unit
) : TotoAnticipationView {

    @SuppressLint("SetJavaScriptEnabled")
    override fun initListener() {
        if (BuildConfig.DEBUG) {
            WebView.setWebContentsDebuggingEnabled(true)
        }
        webView.settings.javaScriptEnabled = true
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) = onPageFinished.invoke(url)
        }
    }

    override fun loadUrl(url: String) {
        webView.loadUrl(url)
    }

    override fun exec(javaScript: String) {
        webView.evaluateJavascript(javaScript, null)
    }
}
