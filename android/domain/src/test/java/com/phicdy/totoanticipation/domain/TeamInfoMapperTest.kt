package com.phicdy.totoanticipation.domain

import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.junit.experimental.theories.DataPoints
import org.junit.experimental.theories.Theories
import org.junit.experimental.theories.Theory
import org.junit.runner.RunWith

@RunWith(Theories::class)
class TeamInfoMapperTest {

    companion object {
        @DataPoints
        @JvmField
        var gameAndResult = listOf(
            Pair("", ""),
            Pair("hoge", ""),
            Pair("鹿島", "鹿島アントラーズ"),
            Pair("浦和", "浦和レッズ"),
            Pair("甲府", "ヴァンフォーレ甲府"),
            Pair("横浜Ｍ", "横浜F・マリノス"),
            Pair("大宮", "ＲＢ大宮アルディージャ"),
            Pair("仙台", "ベガルタ仙台"),
            Pair("神戸", "ヴィッセル神戸"),
            Pair("鳥栖", "サガン鳥栖"),
            Pair("広島", "サンフレッチェ広島"),
            Pair("Ｃ大阪", "セレッソ大阪"),
            Pair("Ｇ大阪", "ガンバ大阪"),
            Pair("柏", "柏レイソル"),
            Pair("磐田", "ジュビロ磐田"),
            Pair("Ｆ東京", "FC東京"),
            Pair("川崎Ｆ", "川崎フロンターレ"),
            Pair("新潟", "アルビレックス新潟"),
            Pair("清水", "清水エスパルス"),
            Pair("札幌", "コンサドーレ札幌"),
            Pair("山形", "モンテディオ山形"),
            Pair("水戸", "水戸ホーリーホック"),
            Pair("大分", "大分トリニータ"),
            Pair("松本", "松本山雅FC"),
            Pair("湘南", "湘南ベルマーレ"),
            Pair("山口", "レノファ山口FC"),
            Pair("徳島", "徳島ヴォルティス"),
            Pair("福岡", "アビスパ福岡"),
            Pair("讃岐", "カマタマーレ讃岐"),
            Pair("千葉", "ジェフユナイテッド千葉"),
            Pair("東京Ｖ", "東京ヴェルディ1969"),
            Pair("金沢", "ツエーゲン金沢"),
            Pair("町田", "町田ゼルビア"),
            Pair("熊本", "ロアッソ熊本"),
            Pair("群馬", "ザスパクサツ群馬"),
            Pair("横浜FC", "横浜ＦＣ"),
            Pair("名古屋", "名古屋グランパス"),
            Pair("岐阜", "FC岐阜"),
            Pair("京都", "京都サンガF.C."),
            Pair("岡山", "ファジアーノ岡山"),
            Pair("愛媛", "愛媛FC"),
            Pair("長崎", "V・ファーレン長崎"),
            Pair("岩手", "グルージャ盛岡"),
            Pair("八戸", "ヴァンラーレ八戸"),
            Pair("琉球", "FC琉球"),
            Pair("栃木", "栃木SC"),
            Pair("鹿児島", "鹿児島ユナイテッドFC"),
            Pair("いわき", "")
        )

        @DataPoints
        @JvmField
        var teams = listOf(
            "鹿島",
            "浦和",
            "甲府",
            "横浜FM",
            "大宮",
            "仙台",
            "神戸",
            "鳥栖",
            "広島",
            "Ｃ大阪",
            "Ｇ大阪",
            "柏",
            "磐田",
            "FC東京",
            "川崎Ｆ",
            "新潟",
            "清水",
            "札幌",
            "山形",
            "水戸",
            "大分",
            "松本",
            "湘南",
            "山口",
            "徳島",
            "福岡",
            "讃岐",
            "千葉",
            "東京Ｖ",
            "金沢",
            "町田",
            "熊本",
            "群馬",
            "横浜FC",
            "名古屋",
            "岐阜",
            "京都",
            "岡山",
            "愛媛",
            "長崎",
            "岩手",
            "八戸",
            "琉球",
            "栃木",
            "鹿児島",
            "いわき"
        )

    }

    @Theory
    fun `when map team then return the yahoo news url`(team: String) {
        assertThat(TeamInfoMapper().yahooNewsUrl(team))
            .withFailMessage("Failed to map $team")
            .isNotBlank()
    }

    /** Short and full names in https://www.jleague.jp/standings/j1/, j2 and j3 of 2026/27 */
    @Test
    fun `when map team of 2026-27 then return the name in the J League ranking`() {
        val fullNames = mapOf(
            // J1
            "FC東京" to "ＦＣ東京",
            "広島" to "サンフレッチェ広島",
            "柏" to "柏レイソル",
            "町田" to "ＦＣ町田ゼルビア",
            "神戸" to "ヴィッセル神戸",
            "川崎Ｆ" to "川崎フロンターレ",
            "横浜FM" to "横浜Ｆ・マリノス",
            "鹿島" to "鹿島アントラーズ",
            "岡山" to "ファジアーノ岡山",
            "京都" to "京都サンガF.C.",
            "Ｇ大阪" to "ガンバ大阪",
            "千葉" to "ジェフユナイテッド千葉",
            "浦和" to "浦和レッズ",
            "名古屋" to "名古屋グランパス",
            "清水" to "清水エスパルス",
            "水戸" to "水戸ホーリーホック",
            "Ｃ大阪" to "セレッソ大阪",
            "東京Ｖ" to "東京ヴェルディ",
            "長崎" to "Ｖ・ファーレン長崎",
            "福岡" to "アビスパ福岡",
            // J2
            "新潟" to "アルビレックス新潟",
            "仙台" to "ベガルタ仙台",
            "富山" to "カターレ富山",
            "横浜FC" to "横浜ＦＣ",
            "大宮" to "ＲＢ大宮アルディージャ",
            "宮崎" to "テゲバジャーロ宮崎",
            "鳥栖" to "サガン鳥栖",
            "札幌" to "北海道コンサドーレ札幌",
            "湘南" to "湘南ベルマーレ",
            "磐田" to "ジュビロ磐田",
            "いわき" to "いわきＦＣ",
            "徳島" to "徳島ヴォルティス",
            "秋田" to "ブラウブリッツ秋田",
            "大分" to "大分トリニータ",
            "八戸" to "ヴァンラーレ八戸",
            "山形" to "モンテディオ山形",
            "藤枝" to "藤枝ＭＹＦＣ",
            "栃木Ｃ" to "栃木シティ",
            "今治" to "ＦＣ今治",
            "甲府" to "ヴァンフォーレ甲府",
            // J3
            "相模原" to "ＳＣ相模原",
            "山口" to "レノファ山口ＦＣ",
            "FC大阪" to "ＦＣ大阪",
            "鹿児島" to "鹿児島ユナイテッドＦＣ",
            "岐阜" to "ＦＣ岐阜",
            "奈良" to "奈良クラブ",
            "長野" to "ＡＣ長野パルセイロ",
            "琉球" to "ＦＣ琉球",
            "金沢" to "ツエーゲン金沢",
            "愛媛" to "愛媛ＦＣ",
            "熊本" to "ロアッソ熊本",
            "栃木SC" to "栃木ＳＣ",
            "福島" to "福島ユナイテッドＦＣ",
            "北九州" to "ギラヴァンツ北九州",
            "松本" to "松本山雅ＦＣ",
            "滋賀" to "レイラック滋賀ＦＣ",
            "鳥取" to "ガイナーレ鳥取",
            "群馬" to "ザスパ群馬",
            "讃岐" to "カマタマーレ讃岐",
            "高知" to "高知ユナイテッドＳＣ",
        )
        assertThat(fullNames.keys.associateWith { TeamInfoMapper().fullNameForJLeagueRanking(it) })
            .isEqualTo(fullNames)
    }

    @Test
    fun `when team has no theme page then return the search url of the full name`() {
        assertThat(TeamInfoMapper().yahooNewsUrl("今治"))
            .isEqualTo("https://news.yahoo.co.jp/search?p=%EF%BC%A6%EF%BC%A3%E4%BB%8A%E6%B2%BB")
    }
}
