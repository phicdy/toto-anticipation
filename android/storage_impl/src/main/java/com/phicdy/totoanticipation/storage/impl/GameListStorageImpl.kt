package com.phicdy.totoanticipation.storage.impl

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.phicdy.totoanticipation.domain.Deadline
import com.phicdy.totoanticipation.domain.Game
import com.phicdy.totoanticipation.domain.Toto
import com.phicdy.totoanticipation.storage.GameListStorage
import java.util.Date

class GameListStorageImpl(context: Context) : GameListStorage {

    private val preferences: SharedPreferences = context.getSharedPreferences(KEY_PREF, Context.MODE_PRIVATE)

    override fun totoNum(): String {
        return preferences.getString(KEY_TOTO_NUM, "") ?: ""
    }

    override fun totoDeadline(): Date {
        return Date(preferences.getLong(KEY_TOTO_DEADLINE, 0))
    }

    override fun list(totoNum: String): List<Game> {
        val storedNum = preferences.getString(KEY_TOTO_NUM, "")
        return if (storedNum != totoNum) arrayListOf() else {
            Gson().fromJson(
                    preferences.getString(KEY_LIST, ""),
                    object : TypeToken<List<Game>>() {}.type
            )
        }
    }

    override fun store(toto: Toto, list: List<Game>) {
        preferences.edit().apply {
            putString(KEY_TOTO_NUM, toto.number).apply()
            putLong(KEY_TOTO_DEADLINE, toto.deadline.time).apply()
            putString(KEY_LIST, Gson().toJson(list)).apply()
        }
    }

    override fun deadlineTime(totoNum: String): Deadline? {
        if (preferences.getString(KEY_DEADLINE_TIME_TOTO_NUM, "") != totoNum) return null
        return preferences.getString(KEY_DEADLINE_TIME, null)?.let { Deadline(it) }
    }

    override fun storeDeadlineTime(totoNum: String, deadlineTime: Deadline) {
        preferences.edit()
            .putString(KEY_DEADLINE_TIME_TOTO_NUM, totoNum)
            .putString(KEY_DEADLINE_TIME, deadlineTime.toString())
            .apply()
    }

    companion object {
        private const val KEY_PREF = "keyPref"
        private const val KEY_TOTO_NUM = "keyTotoNum"
        private const val KEY_TOTO_DEADLINE = "keyTotoDeadline"
        private const val KEY_LIST = "keyList"
        private const val KEY_DEADLINE_TIME = "keyDeadlineTime"
        private const val KEY_DEADLINE_TIME_TOTO_NUM = "keyDeadlineTimeTotoNum"
    }
}
