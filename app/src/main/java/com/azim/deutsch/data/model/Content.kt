package com.azim.deutsch.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * Content schema. Everything lives in app/src/main/assets/content/ as JSON.
 * All fields except ids/titles are optional so that half-finished content still loads.
 * See CONTENT_GUIDE.md in the project root for the full reference.
 */

@Serializable
data class Topic(
    val id: Int,
    val title: String,
    val category: String = "",
    val level: String = "B1",
    val summary: String = "",
    @SerialName("theory_blocks") val theoryBlocks: List<TheoryBlock> = emptyList(),
    val exercises: List<Exercise> = emptyList(),
    /** true while the file only contains placeholder text. Shows a "content coming soon" banner. */
    val placeholder: Boolean = false,
)

@Serializable
data class TheoryBlock(
    val heading: String = "",
    /** Supports **bold**, *italic*, `german word` highlights, "- " bullet lines and blank-line paragraphs. */
    val body: String = "",
    val callout: Callout? = null,
    @SerialName("table_headers") val tableHeaders: List<String> = emptyList(),
    @SerialName("comparison_table") val comparisonTable: List<TableRow> = emptyList(),
    val examples: List<String> = emptyList(),
)

@Serializable
data class Callout(
    /** "tip", "info" or "warning" */
    val type: String = "info",
    val title: String = "",
    val text: String = "",
)

@Serializable
data class TableRow(val left: String = "", val right: String = "")

@Serializable
data class Exercise(
    val id: String,
    /** multiple_choice | fill_blank | sentence_builder | matching */
    val type: String,
    val prompt: String = "",
    /** Expected answer. Several accepted spellings can be separated with "|", e.g. "deshalb|deswegen". */
    val answer: String = "",
    /** fill_blank with several ___ gaps: one expected answer per gap (each may use "|"). */
    val answers: List<String> = emptyList(),
    @SerialName("accepted_answers") val acceptedAnswers: List<String> = emptyList(),
    /** multiple_choice */
    val options: List<String> = emptyList(),
    /** sentence_builder: the chips in correct order (the app shuffles them). */
    val words: List<String> = emptyList(),
    /** fill_blank: optional tappable word bank. */
    @SerialName("word_bank") val wordBank: List<String> = emptyList(),
    /** matching: correct pairs (the app shuffles the right column). */
    val pairs: List<MatchPair> = emptyList(),
    val explanation: String = "",
    val hint: String = "",
)

@Serializable
data class MatchPair(val left: String = "", val right: String = "")

@Serializable
data class ListeningContent(val tracks: List<Track> = emptyList())

@Serializable
data class Track(
    val id: String,
    val title: String,
    val level: String = "A2",
    val description: String = "",
    /** Path inside assets/, e.g. "audio/a2_01_cafe.mp3" */
    @SerialName("audio_file") val audioFile: String = "",
    val transcript: String = "",
    /** word or short phrase -> "uzbek / english" */
    val glossary: Map<String, String> = emptyMap(),
    val questions: List<Exercise> = emptyList(),
)

/** A topic file as loaded from assets: either parsed content or a readable error. */
data class TopicLoad(
    val fileName: String,
    val number: Int,
    val topic: Topic?,
    val error: String?,
) {
    val id: Int get() = topic?.id ?: number
    val title: String get() = topic?.title ?: "Topic $number (could not load)"
}

data class ListeningLoad(val tracks: List<Track>, val error: String?)
