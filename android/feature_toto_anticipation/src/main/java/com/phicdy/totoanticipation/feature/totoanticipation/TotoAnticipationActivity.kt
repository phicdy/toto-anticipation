package com.phicdy.totoanticipation.feature.totoanticipation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.phicdy.totoanticipation.storage.GameListStorage
import com.phicdy.totoanticipation.ui_common.TotoAnticipationTheme
import dagger.android.AndroidInjection
import javax.inject.Inject

class TotoAnticipationActivity : ComponentActivity() {

    @Inject
    lateinit var storage: GameListStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        AndroidInjection.inject(this)
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val totoNum = intent.getStringExtra(KEY_TOTO_NUM)
                ?: throw IllegalArgumentException("toto number is null")
        setContent {
            TotoAnticipationTheme {
                TotoAnticipationScreen(
                    title = title.toString(),
                    totoNum = totoNum,
                    games = { storage.list(totoNum) }
                )
            }
        }
    }

    companion object {
        const val KEY_TOTO_NUM = "keyTotoNum"
    }
}
