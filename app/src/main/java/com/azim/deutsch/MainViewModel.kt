package com.azim.deutsch

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.azim.deutsch.data.AppSettings
import com.azim.deutsch.data.FontSize
import com.azim.deutsch.data.ProgressRepository
import com.azim.deutsch.data.ProgressRepository.Companion.topicKey
import com.azim.deutsch.data.ThemeMode
import com.azim.deutsch.data.db.Bookmark
import com.azim.deutsch.data.db.ProgressEntry
import com.azim.deutsch.data.db.QuestionStat
import com.azim.deutsch.data.model.Exercise
import com.azim.deutsch.data.model.ListeningLoad
import com.azim.deutsch.data.model.TopicLoad
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** One question inside a practice session, remembering where it came from. */
data class SessionItem(
    val exercise: Exercise,
    val sourceKey: String,
    val sourceTitle: String,
)

data class Summary(
    val streak: Int = 0,
    val answeredToday: Int = 0,
    val totalAnswered: Int = 0,
    val accuracy: Int? = null,
    val mistakes: Int = 0,
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val container = (app as DeutschApp).container
    private val repo = container.progress

    /** null until DataStore has been read, so the first frame already uses the saved theme. */
    val settings: StateFlow<AppSettings?> =
        container.settings.settings.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _topics = MutableStateFlow<List<TopicLoad>?>(null)
    val topics: StateFlow<List<TopicLoad>?> = _topics.asStateFlow()

    private val _listening = MutableStateFlow<ListeningLoad?>(null)
    val listening: StateFlow<ListeningLoad?> = _listening.asStateFlow()

    val progress: StateFlow<Map<String, ProgressEntry>> = repo.progress
        .map { list -> list.associateBy { it.progressKey } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val stats: StateFlow<List<QuestionStat>> =
        repo.stats.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val bookmarks: StateFlow<List<Bookmark>> =
        repo.bookmarks.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val summary: StateFlow<Summary> = kotlinx.coroutines.flow.combine(repo.stats, repo.studyDays) { stats, days ->
        val today = ProgressRepository.today()
        val daySet = days.filter { it.answered > 0 }.map { it.epochDay }.toSet()
        var cursor = if (today in daySet) today else today - 1
        var streak = 0
        while (cursor in daySet) {
            streak++; cursor--
        }
        val attempts = stats.sumOf { it.attempts }
        Summary(
            streak = streak,
            answeredToday = days.firstOrNull { it.epochDay == today }?.answered ?: 0,
            totalAnswered = attempts,
            accuracy = if (attempts > 0) stats.sumOf { it.correct } * 100 / attempts else null,
            mistakes = stats.count { it.inMistakes && it.sourceKey.startsWith("topic:") },
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, Summary())

    init {
        viewModelScope.launch {
            _topics.value = container.content.loadTopics()
            _listening.value = container.content.loadListening()
        }
    }

    fun assetExists(path: String) = container.content.assetExists(path)

    fun recordAnswer(questionId: String, sourceKey: String, correct: Boolean) {
        viewModelScope.launch { repo.recordAnswer(questionId, sourceKey, correct) }
    }

    fun finishSession(sourceKey: String, correct: Int, total: Int) {
        viewModelScope.launch { repo.finishSession(sourceKey, correct, total) }
    }

    fun markTheoryRead(topicId: Int) {
        viewModelScope.launch { repo.markTheoryRead(topicKey(topicId)) }
    }

    fun toggleBookmark(topicId: Int, blockIndex: Int, heading: String, bookmarked: Boolean) {
        viewModelScope.launch { repo.toggleBookmark(topicId, blockIndex, heading, bookmarked) }
    }

    fun note(topicId: Int): Flow<String> = repo.note(topicId).map { it?.text.orEmpty() }

    fun saveNote(topicId: Int, text: String) {
        viewModelScope.launch { repo.saveNote(topicId, text) }
    }

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { container.settings.setTheme(mode) }
    }

    fun setFontSize(size: FontSize) {
        viewModelScope.launch { container.settings.setFontSize(size) }
    }

    fun resetProgress() {
        viewModelScope.launch { repo.resetProgress() }
    }

    /** All grammar exercises keyed by id, with their topic. */
    private fun grammarIndex(): Map<String, SessionItem> = buildMap {
        _topics.value.orEmpty().mapNotNull { it.topic }.forEach { topic ->
            topic.exercises.forEach { ex ->
                put(ex.id, SessionItem(ex, topicKey(topic.id), "${topic.id}. ${topic.title}"))
            }
        }
    }

    /**
     * Daily 5-Minute Mix: up to [size] questions from topics already practised.
     * Order of priority: questions in the Mistakes queue, then questions that are due
     * (lowest spaced-repetition box first), then unseen questions, then everything else.
     */
    suspend fun buildDailyMix(size: Int = 10): List<SessionItem> {
        val index = grammarIndex()
        val stats = repo.allStats().associateBy { it.questionId }
        val studiedKeys = stats.values.map { it.sourceKey }.toSet() +
            progress.value.filterValues { it.sessions > 0 }.keys
        val pool = index.values.filter { it.sourceKey in studiedKeys }
        if (pool.isEmpty()) return emptyList()
        val today = ProgressRepository.today()

        val mistakes = pool.filter { stats[it.exercise.id]?.inMistakes == true }.shuffled()
        val due = pool.filter {
            val s = stats[it.exercise.id]
            s != null && !s.inMistakes && s.dueEpochDay <= today
        }.shuffled().sortedBy { stats[it.exercise.id]?.box ?: 0 }
        val unseen = pool.filter { stats[it.exercise.id] == null }.shuffled()
        val rest = pool.shuffled()

        return (mistakes + due + unseen + rest).distinctBy { it.exercise.id }.take(size).shuffled()
    }

    suspend fun buildMistakeReview(): List<SessionItem> {
        val index = grammarIndex()
        return repo.allStats()
            .filter { it.inMistakes }
            .sortedByDescending { it.lastAnswered }
            .mapNotNull { index[it.questionId] }
    }
}
