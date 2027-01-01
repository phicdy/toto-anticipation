package com.phicdy.totoanticipation.storage

import com.phicdy.totoanticipation.domain.Deadline
import com.phicdy.totoanticipation.domain.Game
import com.phicdy.totoanticipation.domain.Toto
import java.util.Date

interface GameListStorage {
    fun totoNum(): String
    fun totoDeadline(): Date
    fun list(totoNum: String): List<Game>
    fun store(toto: Toto, list: List<Game>)

    /** Returns null if the deadline time of the toto is not stored */
    fun deadlineTime(totoNum: String): Deadline?
    fun storeDeadlineTime(totoNum: String, deadlineTime: Deadline)
}
