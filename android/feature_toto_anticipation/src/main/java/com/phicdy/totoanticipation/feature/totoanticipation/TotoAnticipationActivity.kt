package com.phicdy.totoanticipation.feature.totoanticipation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.phicdy.totoanticipation.ui_common.TotoAnticipationTheme
import dagger.android.AndroidInjection
import javax.inject.Inject
import javax.inject.Provider

class TotoAnticipationActivity : ComponentActivity() {

    @Inject
    lateinit var viewModelProvider: Provider<TotoAnticipationViewModel>

    private val viewModel: TotoAnticipationViewModel by viewModels {
        viewModelFactory { initializer { viewModelProvider.get() } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        AndroidInjection.inject(this)
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val totoNum = intent.getStringExtra(KEY_TOTO_NUM)
                ?: throw IllegalArgumentException("toto number is null")
        setContent {
            TotoAnticipationTheme {
                TotoAnticipationScreen(
                    viewModel = viewModel,
                    title = title.toString(),
                    totoNum = totoNum
                )
            }
        }
    }

    companion object {
        const val KEY_TOTO_NUM = "keyTotoNum"
    }
}
