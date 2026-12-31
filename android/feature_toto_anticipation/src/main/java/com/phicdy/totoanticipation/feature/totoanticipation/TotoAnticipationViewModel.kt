package com.phicdy.totoanticipation.feature.totoanticipation

import android.util.Log
import androidx.lifecycle.ViewModel
import com.phicdy.totoanticipation.domain.Game
import com.phicdy.totoanticipation.storage.GameListStorage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject

sealed interface TotoAnticipationEvent {
    data class LoadPage(val url: String) : TotoAnticipationEvent
    data class RunScript(val script: String) : TotoAnticipationEvent
}

class TotoAnticipationViewModel @Inject constructor(
    private val storage: GameListStorage
) : ViewModel() {

    private val eventChannel = Channel<TotoAnticipationEvent>(Channel.BUFFERED)
    val events: Flow<TotoAnticipationEvent> = eventChannel.receiveAsFlow()

    fun loadTopPage(totoNum: String) {
        eventChannel.trySend(TotoAnticipationEvent.LoadPage(TOP_PAGE_URL + totoNum))
    }

    /**
     * Opens the buy page if the loaded page is the top page of the toto.
     * Otherwise checks the stored anticipations in the page.
     */
    fun fillInLoadedPage(url: String, totoNum: String) {
        Log.d(TAG, "URL: $url")
        if (url == TOP_PAGE_URL + totoNum) {
            runScript(CLICK_BUY_NOW_SCRIPT)
        } else {
            storage.list(totoNum).forEachIndexed { index, game ->
                runScript(createCheckScript(index + 1, game.anticipation))
            }
        }
    }

    /**
     * Name of each checkbox is like "chkbox_1_0".
     * First number is the index that starts from 1, second number is home, draw or away.
     */
    private fun createCheckScript(number: Int, anticipation: Game.Anticipation): String {
        val option = when (anticipation) {
            Game.Anticipation.HOME -> 0
            Game.Anticipation.DRAW -> 1
            Game.Anticipation.AWAY -> 2
        }
        return "var nodeList$number = document.getElementsByName('chkbox_${number}_$option');" +
            "nodeList$number[0].checked = true;"
    }

    private fun runScript(script: String) {
        Log.d(TAG, "script: $script")
        eventChannel.trySend(TotoAnticipationEvent.RunScript(script))
    }

    private companion object {
        const val TAG = "TotoAnticipate"
        const val TOP_PAGE_URL =
            "https://sp.toto-dream.com/dcs/subos/screen/si01/ssin026/PGSSIN02601InittotoSP.form?holdCntId="

        // Buy page URL is dynamic in toto top page, click buy now <a> tag
        const val CLICK_BUY_NOW_SCRIPT = "var aTags = document.getElementsByTagName('a');\n" +
            "var searchText = '今すぐ購入する';\n" +
            "for (var i = 0; i < aTags.length; i++) {\n" +
            "  if (aTags[i].textContent == searchText) {\n" +
            "    aTags[i].click();\n" +
            "    break;\n" +
            "  }\n" +
            "}"
    }
}
