package com.azim.deutsch.data

import androidx.room.withTransaction
import com.azim.deutsch.data.db.AppDatabase
import com.azim.deutsch.data.db.Bookmark
import com.azim.deutsch.data.db.ProgressEntry
import com.azim.deutsch.data.db.QuestionStat
import com.azim.deutsch.data.db.StudyDay
import com.azim.deutsch.data.db.TopicNote
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.roundToInt

class ProgressRepository(private val db: AppDatabase) {
    private val dao = db.dao()

    val progress = dao.observeProgress()
    val stats = dao.observeStats()
    val bookmarks = dao.observeBookmarks()
    val studyDays = dao.observeStudyDays()
    fun note(topicId: Int) = dao.observeNote(topicId)

    suspend fun allStats() = dao.allStats()

    /**
     * Records one answer and updates its spaced-repetition box.
     * Wrong -> box 0, due today, added to the Mistakes queue.
     * Right -> box+1, due after an increasing interval, removed from the Mistakes queue.
     */
    suspend fun recordAnswer(questionId: String, sourceKey: String, correct: Boolean) {
        val today = today()
        db.withTransaction {
            val old = dao.getStat(questionId) ?: QuestionStat(questionId, sourceKey)
            val box = if (correct) minOf(old.box + 1, INTERVALS.lastIndex) else 0
            dao.upsertStat(
                old.copy(
                    sourceKey = sourceKey,
                    attempts = old.attempts + 1,
                    correct = old.correct + if (correct) 1 else 0,
                    box = box,
                    dueEpochDay = today + if (correct) INTERVALS[box] else 0,
                    inMistakes = !correct,
                    lastAnswered = System.currentTimeMillis(),
                )
            )
            val day = dao.getStudyDay(today) ?: StudyDay(today)
            dao.upsertStudyDay(day.copy(answered = day.answered + 1))
            touch(sourceKey)
        }
    }

    suspend fun finishSession(sourceKey: String, correct: Int, total: Int) {
        if (total <= 0) return
        val pct = (correct * 100f / total).roundToInt()
        db.withTransaction {
            val old = dao.getProgress(sourceKey) ?: ProgressEntry(sourceKey)
            dao.upsertProgress(
                old.copy(
                    sessions = old.sessions + 1,
                    bestAccuracy = max(old.bestAccuracy, pct),
                    lastAccuracy = pct,
                    completed = old.completed || pct >= COMPLETE_THRESHOLD,
                    lastStudied = System.currentTimeMillis(),
                )
            )
        }
    }

    suspend fun markTheoryRead(sourceKey: String) {
        val old = dao.getProgress(sourceKey) ?: ProgressEntry(sourceKey)
        dao.upsertProgress(old.copy(theoryRead = true, lastStudied = System.currentTimeMillis()))
    }

    private suspend fun touch(sourceKey: String) {
        val old = dao.getProgress(sourceKey) ?: ProgressEntry(sourceKey)
        dao.upsertProgress(old.copy(lastStudied = System.currentTimeMillis()))
    }

    suspend fun toggleBookmark(topicId: Int, blockIndex: Int, heading: String, bookmarked: Boolean) {
        if (bookmarked) dao.deleteBookmark(topicId, blockIndex)
        else dao.upsertBookmark(Bookmark(topicId, blockIndex, heading, System.currentTimeMillis()))
    }

    suspend fun saveNote(topicId: Int, text: String) =
        dao.upsertNote(TopicNote(topicId, text, System.currentTimeMillis()))

    suspend fun resetProgress() = db.withTransaction {
        dao.clearProgress()
        dao.clearStats()
        dao.clearStudyDays()
    }

    companion object {
        /** Days until a question is due again, by Leitner box. */
        val INTERVALS = longArrayOf(0, 1, 2, 4, 7, 14, 30)
        const val COMPLETE_THRESHOLD = 80
        fun today(): Long = LocalDate.now().toEpochDay()
        fun topicKey(id: Int) = "topic:$id"
        fun trackKey(id: String) = "track:$id"
    }
}
