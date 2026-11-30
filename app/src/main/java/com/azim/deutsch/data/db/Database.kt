package com.azim.deutsch.data.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Per-question learning state (used for accuracy, the Mistakes queue and spaced repetition). */
@Entity(tableName = "question_stats")
data class QuestionStat(
    @PrimaryKey val questionId: String,
    /** "topic:1" or "track:horen_01" */
    val sourceKey: String,
    val attempts: Int = 0,
    val correct: Int = 0,
    /** Leitner box 0..6, higher = better known. */
    val box: Int = 0,
    val dueEpochDay: Long = 0,
    val inMistakes: Boolean = false,
    val lastAnswered: Long = 0,
)

/** Per-topic / per-track summary. */
@Entity(tableName = "progress")
data class ProgressEntry(
    @PrimaryKey val progressKey: String,
    val sessions: Int = 0,
    val bestAccuracy: Int = 0,
    val lastAccuracy: Int = 0,
    val completed: Boolean = false,
    val theoryRead: Boolean = false,
    val lastStudied: Long = 0,
)

@Entity(tableName = "bookmarks", primaryKeys = ["topicId", "blockIndex"])
data class Bookmark(
    val topicId: Int,
    val blockIndex: Int,
    val heading: String,
    val createdAt: Long,
)

@Entity(tableName = "notes")
data class TopicNote(
    @PrimaryKey val topicId: Int,
    val text: String,
    val updatedAt: Long,
)

@Entity(tableName = "study_days")
data class StudyDay(
    @PrimaryKey val epochDay: Long,
    val answered: Int = 0,
)

@Dao
interface ProgressDao {
    // progress
    @Query("SELECT * FROM progress")
    fun observeProgress(): Flow<List<ProgressEntry>>

    @Query("SELECT * FROM progress WHERE progressKey = :key")
    suspend fun getProgress(key: String): ProgressEntry?

    @Upsert
    suspend fun upsertProgress(entry: ProgressEntry)

    // question stats
    @Query("SELECT * FROM question_stats")
    fun observeStats(): Flow<List<QuestionStat>>

    @Query("SELECT * FROM question_stats")
    suspend fun allStats(): List<QuestionStat>

    @Query("SELECT * FROM question_stats WHERE questionId = :id")
    suspend fun getStat(id: String): QuestionStat?

    @Upsert
    suspend fun upsertStat(stat: QuestionStat)

    // bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<Bookmark>>

    @Upsert
    suspend fun upsertBookmark(bookmark: Bookmark)

    @Query("DELETE FROM bookmarks WHERE topicId = :topicId AND blockIndex = :blockIndex")
    suspend fun deleteBookmark(topicId: Int, blockIndex: Int)

    // notes
    @Query("SELECT * FROM notes WHERE topicId = :topicId")
    fun observeNote(topicId: Int): Flow<TopicNote?>

    @Upsert
    suspend fun upsertNote(note: TopicNote)

    // study days (streak)
    @Query("SELECT * FROM study_days")
    fun observeStudyDays(): Flow<List<StudyDay>>

    @Query("SELECT * FROM study_days WHERE epochDay = :day")
    suspend fun getStudyDay(day: Long): StudyDay?

    @Upsert
    suspend fun upsertStudyDay(day: StudyDay)

    // reset (bookmarks and notes are kept on purpose)
    @Query("DELETE FROM progress")
    suspend fun clearProgress()

    @Query("DELETE FROM question_stats")
    suspend fun clearStats()

    @Query("DELETE FROM study_days")
    suspend fun clearStudyDays()
}

@Database(
    entities = [QuestionStat::class, ProgressEntry::class, Bookmark::class, TopicNote::class, StudyDay::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): ProgressDao
}
