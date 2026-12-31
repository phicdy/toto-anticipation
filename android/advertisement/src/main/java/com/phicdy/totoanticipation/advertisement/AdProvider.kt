package com.phicdy.totoanticipation.advertisement

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

interface AdProvider {
    fun init(context: Context)

    @Composable
    fun GameListBanner(modifier: Modifier)
}
