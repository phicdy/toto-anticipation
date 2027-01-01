package com.phicdy.totoanticipation.feature.totoanticipation

import com.phicdy.totoanticipation.domain.Game
import com.phicdy.totoanticipation.storage.GameListStorage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

class TotoAnticipationViewModelTest {

    private val storage = mock(GameListStorage::class.java)
    private val viewModel = TotoAnticipationViewModel(storage)

    @Test
    fun `when top page is loaded then send the url of the toto`() = runBlocking {
        viewModel.loadTopPage(TOTO_NUM)
        assertEquals(TotoAnticipationEvent.LoadPage(TOP_PAGE_URL), viewModel.events.first())
    }

    @Test
    fun `when top page is filled in then click the buy now link`() = runBlocking {
        val script = "var aTags = document.getElementsByTagName('a');\n" +
            "var searchText = '今すぐ購入する';\n" +
            "for (var i = 0; i < aTags.length; i++) {\n" +
            "  if (aTags[i].textContent == searchText) {\n" +
            "    aTags[i].click();\n" +
            "    break;\n" +
            "  }\n" +
            "}"
        viewModel.fillInLoadedPage(TOP_PAGE_URL, TOTO_NUM)
        assertEquals(TotoAnticipationEvent.RunScript(script), viewModel.events.first())
    }

    @Test
    fun `when other page is filled in then check the stored anticipations`() = runBlocking {
        val games = listOf(Game.Anticipation.HOME, Game.Anticipation.DRAW, Game.Anticipation.AWAY)
            .map { Game("home", "away").apply { anticipation = it } }
        `when`(storage.list(TOTO_NUM)).thenReturn(games)

        viewModel.fillInLoadedPage("https://sp.toto-dream.com/hogehoge", TOTO_NUM)
        assertEquals(
            listOf(
                "var nodeList1 = document.getElementsByName('chkbox_1_0');nodeList1[0].checked = true;",
                "var nodeList2 = document.getElementsByName('chkbox_2_1');nodeList2[0].checked = true;",
                "var nodeList3 = document.getElementsByName('chkbox_3_2');nodeList3[0].checked = true;"
            ).map { TotoAnticipationEvent.RunScript(it) },
            viewModel.events.take(3).toList()
        )
    }

    private companion object {
        const val TOTO_NUM = "0973"
        const val TOP_PAGE_URL =
            "https://sp.toto-dream.com/dcs/subos/screen/si01/ssin026/PGSSIN02601InittotoSP.form?holdCntId=0973"
    }
}
