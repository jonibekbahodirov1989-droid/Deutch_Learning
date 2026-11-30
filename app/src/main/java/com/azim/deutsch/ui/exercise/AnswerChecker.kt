package com.azim.deutsch.ui.exercise

import com.azim.deutsch.data.model.Exercise

data class CheckResult(val correct: Boolean, val correctAnswer: String)

enum class ExerciseKind(val label: String) {
    MULTIPLE_CHOICE("Multiple choice"),
    FILL_BLANK("Fill in the blank"),
    SENTENCE_BUILDER("Sentence builder"),
    MATCHING("Matching"),
    UNKNOWN("Unknown"),
}

val Exercise.kind: ExerciseKind
    get() = when (type.trim().lowercase().replace('-', '_').replace(' ', '_')) {
        "multiple_choice", "mc", "choice" -> ExerciseKind.MULTIPLE_CHOICE
        "fill_blank", "fill_in_blank", "fill_in_the_blank", "gap" -> ExerciseKind.FILL_BLANK
        "sentence_builder", "word_order", "builder" -> ExerciseKind.SENTENCE_BUILDER
        "matching", "comparison", "match" -> ExerciseKind.MATCHING
        else -> ExerciseKind.UNKNOWN
    }

/** Lenient answer comparison: ignores case, extra spaces and final punctuation. */
object AnswerChecker {
    private val spaces = Regex("""\s+""")

    fun normalize(s: String): String = s
        .replace('’', '\'').replace('‘', '\'')
        .trim()
        .replace(spaces, " ")
        .trimEnd('.', '!', '?', ',', ';', ':')
        .trim()
        .lowercase()

    /** "deshalb|deswegen" -> [deshalb, deswegen] */
    fun alternatives(expected: String): List<String> =
        expected.split('|').map { it.trim() }.filter { it.isNotEmpty() }

    fun display(expected: String) = alternatives(expected).joinToString(" / ")

    fun matches(input: String, expected: String, extra: List<String> = emptyList()): Boolean {
        val n = normalize(input)
        return (alternatives(expected) + extra).any { normalize(it) == n }
    }

    fun blanks(ex: Exercise): List<String> = ex.answers.ifEmpty { listOf(ex.answer) }

    fun checkFill(ex: Exercise, inputs: List<String>): CheckResult {
        val expected = blanks(ex)
        val ok = inputs.size == expected.size && expected.indices.all { i ->
            matches(inputs[i], expected[i], if (expected.size == 1) ex.acceptedAnswers else emptyList())
        }
        return CheckResult(ok, expected.joinToString("  …  ") { display(it) })
    }

    fun blankCorrect(ex: Exercise, index: Int, input: String): Boolean {
        val expected = blanks(ex)
        if (index !in expected.indices) return false
        return matches(input, expected[index], if (expected.size == 1) ex.acceptedAnswers else emptyList())
    }

    fun checkChoice(ex: Exercise, chosen: String) =
        CheckResult(matches(chosen, ex.answer, ex.acceptedAnswers), display(ex.answer))

    fun checkSentence(ex: Exercise, built: String) =
        CheckResult(matches(built, ex.answer, ex.acceptedAnswers), ex.answer)
}

/** Deterministic shuffle that never returns the original order (when possible). */
fun shuffledIndices(size: Int, seed: Int): List<Int> {
    val original = (0 until size).toList()
    if (size < 2) return original
    val rnd = kotlin.random.Random(seed)
    var result = original.shuffled(rnd)
    var tries = 0
    while (result == original && tries++ < 10) result = original.shuffled(rnd)
    return result
}
