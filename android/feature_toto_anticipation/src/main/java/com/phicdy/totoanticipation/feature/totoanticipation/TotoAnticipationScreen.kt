package com.phicdy.totoanticipation.feature.totoanticipation

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.phicdy.totoanticipation.ui_common.AppTopBar

@Composable
fun TotoAnticipationScreen(viewModel: TotoAnticipationViewModel, title: String, totoNum: String) {
    val context = LocalContext.current
    val webView = remember(context, viewModel, totoNum) {
        createWebView(context) { url -> viewModel.fillInLoadedPage(url, totoNum) }
    }

    LaunchedEffect(viewModel, webView) {
        viewModel.events.collect { event ->
            when (event) {
                is TotoAnticipationEvent.LoadPage -> webView.loadUrl(event.url)
                is TotoAnticipationEvent.RunScript -> webView.evaluateJavascript(event.script, null)
            }
        }
    }
    LifecycleResumeEffect(viewModel, webView) {
        viewModel.loadTopPage(totoNum)
        onPauseOrDispose {}
    }

    TotoAnticipationContent(title = title, webView = webView)
}

@Composable
private fun TotoAnticipationContent(title: String, webView: WebView) {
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

@SuppressLint("SetJavaScriptEnabled")
private fun createWebView(context: Context, onPageFinish: (url: String) -> Unit): WebView {
    if (BuildConfig.DEBUG) {
        WebView.setWebContentsDebuggingEnabled(true)
    }
    return WebView(context).apply {
        settings.javaScriptEnabled = true
        webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) = onPageFinish(url)
        }
    }
}
