package com.azim.deutsch.ui.exercise

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.azim.deutsch.data.model.Exercise
import com.azim.deutsch.ui.common.Pill
import com.azim.deutsch.ui.common.rich
import com.azim.deutsch.ui.theme.AppColors

private enum class Mark { NEUTRAL, SELECTED, RIGHT, WRONG, DIM }

private data class MarkColors(val container: Color, val content: Color, val border: Color)

@Composable
private fun markColors(mark: Mark): MarkColors {
    val c = MaterialTheme.colorScheme
    val x = AppColors.extra
    return when (mark) {
        Mark.NEUTRAL -> MarkColors(c.surfaceContainerLowest, c.onSurface, c.outlineVariant)
        Mark.SELECTED -> MarkColors(c.primaryContainer, c.onPrimaryContainer, c.primary)
        Mark.RIGHT -> MarkColors(x.successContainer, x.onSuccessContainer, x.success)
        Mark.WRONG -> MarkColors(x.wrongContainer, x.onWrongContainer, x.wrong)
        Mark.DIM -> MarkColors(c.surfaceContainerLow, c.onSurface.copy(alpha = 0.55f), c.outlineVariant)
    }
}

/** Renders any exercise from JSON. [result] is non-null once the learner has checked the answer. */
@Composable
fun ExerciseView(
    exercise: Exercise,
    result: CheckResult?,
    onCheck: (CheckResult) -> Unit,
    modifier: Modifier = Modifier,
) {
    key(exercise.id) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Pill(exercise.kind.label)
            when (exercise.kind) {
                ExerciseKind.MULTIPLE_CHOICE -> MultipleChoice(exercise, result, onCheck)
                ExerciseKind.FILL_BLANK -> FillBlank(exercise, result, onCheck)
                ExerciseKind.SENTENCE_BUILDER -> SentenceBuilder(exercise, result, onCheck)
                ExerciseKind.MATCHING -> Matching(exercise, result, onCheck)
                ExerciseKind.UNKNOWN -> Text(
                    "Unsupported exercise type \"${exercise.type}\" (id ${exercise.id}). " +
                        "Use multiple_choice, fill_blank, sentence_builder or matching.",
                    color = MaterialTheme.colorScheme.error,
                )
            }
            if (exercise.hint.isNotBlank() && result == null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lightbulb, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(rich(exercise.hint), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/* ------------------------------ Multiple choice ------------------------------ */

@Composable
private fun MultipleChoice(ex: Exercise, result: CheckResult?, onCheck: (CheckResult) -> Unit) {
    var chosen by remember(ex.id) { mutableStateOf<Int?>(null) }
    if (ex.prompt.isNotBlank()) Text(rich(ex.prompt), style = MaterialTheme.typography.titleLarge)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ex.options.forEachIndexed { i, option ->
            val isAnswer = AnswerChecker.matches(option, ex.answer, ex.acceptedAnswers)
            val mark = when {
                result == null -> if (chosen == i) Mark.SELECTED else Mark.NEUTRAL
                isAnswer -> Mark.RIGHT
                chosen == i -> Mark.WRONG
                else -> Mark.DIM
            }
            val col = markColors(mark)
            Surface(
                onClick = {
                    if (result == null) {
                        chosen = i
                        onCheck(AnswerChecker.checkChoice(ex, option))
                    }
                },
                shape = RoundedCornerShape(16.dp),
                color = col.container,
                contentColor = col.content,
                border = BorderStroke(if (mark == Mark.NEUTRAL || mark == Mark.DIM) 1.dp else 2.dp, col.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(32.dp).clip(CircleShape).background(col.border.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) { Text(('A' + i).toString(), fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.width(14.dp))
                    Text(rich(option), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    when (mark) {
                        Mark.RIGHT -> Icon(Icons.Rounded.CheckCircle, null, tint = AppColors.extra.success)
                        Mark.WRONG -> Icon(Icons.Rounded.Cancel, null, tint = AppColors.extra.wrong)
                        else -> {}
                    }
                }
            }
        }
    }
}

/* ------------------------------ Fill in the blank ------------------------------ */

private val blankRegex = Regex("_{3,}")

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FillBlank(ex: Exercise, result: CheckResult?, onCheck: (CheckResult) -> Unit) {
    val parts = remember(ex.id) { ex.prompt.split(blankRegex) }
    val inline = parts.size > 1
    val blankCount = if (inline) parts.size - 1 else 1
    val values = remember(ex.id) { List(blankCount) { mutableStateOf(TextFieldValue("")) } }
    val requesters = remember(ex.id) { List(blankCount) { FocusRequester() } }
    var focused by remember(ex.id) { mutableIntStateOf(0) }
    val enabled = result == null
    val allFilled = values.all { it.value.text.isNotBlank() }

    fun check() {
        if (enabled && allFilled) onCheck(AnswerChecker.checkFill(ex, values.map { it.value.text }))
    }

    fun insert(s: String) {
        val state = values[focused]
        val v = state.value
        val start = v.selection.min.coerceIn(0, v.text.length)
        val end = v.selection.max.coerceIn(0, v.text.length)
        state.value = TextFieldValue(v.text.replaceRange(start, end, s), TextRange(start + s.length))
        runCatching { requesters[focused].requestFocus() }
    }

    fun putWord(word: String) {
        val target = if (values[focused].value.text.isBlank()) focused
        else values.indexOfFirst { it.value.text.isBlank() }.takeIf { it >= 0 } ?: focused
        values[target].value = TextFieldValue(word, TextRange(word.length))
        focused = target
    }

    fun markFor(i: Int): Mark = when {
        result == null -> if (focused == i) Mark.SELECTED else Mark.NEUTRAL
        AnswerChecker.blankCorrect(ex, i, values[i].value.text) -> Mark.RIGHT
        else -> Mark.WRONG
    }

    // The ä ö ü ß bar sits directly above the input.
    GermanCharBar(enabled = enabled, onChar = ::insert)

    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (inline) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    parts.forEachIndexed { i, part ->
                        part.split(' ').filter { it.isNotEmpty() }.forEach { word ->
                            Text(word, style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.align(Alignment.CenterVertically))
                        }
                        if (i < parts.lastIndex) {
                            BlankField(values[i], markFor(i), enabled, requesters[i], wide = false,
                                onFocus = { focused = i }, onDone = ::check,
                                modifier = Modifier.align(Alignment.CenterVertically))
                        }
                    }
                }
            } else {
                if (ex.prompt.isNotBlank()) Text(rich(ex.prompt), style = MaterialTheme.typography.titleLarge)
                BlankField(values[0], markFor(0), enabled, requesters[0], wide = true,
                    onFocus = { focused = 0 }, onDone = ::check)
            }
        }
    }

    if (ex.wordBank.isNotEmpty()) {
        Text("Word bank", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ex.wordBank.forEach { w -> WordChip(w, filled = false, enabled = enabled) { putWord(w) } }
        }
    }

    if (enabled) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = ::check, enabled = allFilled) { Text("Check") }
        }
    }
}

@Composable
private fun BlankField(
    state: MutableState<TextFieldValue>,
    mark: Mark,
    enabled: Boolean,
    focusRequester: FocusRequester,
    wide: Boolean,
    onFocus: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val col = markColors(mark)
    BasicTextField(
        value = state.value,
        onValueChange = { state.value = it },
        enabled = enabled,
        singleLine = true,
        textStyle = MaterialTheme.typography.titleLarge.copy(
            color = col.content, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold,
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = modifier
            .then(if (wide) Modifier.fillMaxWidth(0.7f) else Modifier.width(170.dp))
            .focusRequester(focusRequester)
            .onFocusChanged { if (it.isFocused) onFocus() },
        decorationBox = { inner ->
            Column(
                Modifier.clip(RoundedCornerShape(10.dp)).background(col.container)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { inner() }
                Spacer(Modifier.height(4.dp))
                Box(Modifier.fillMaxWidth().height(2.dp).background(col.border))
            }
        },
    )
}

/** Built-in German character bar: ä ö ü ß, with a shift key for Ä Ö Ü. Never steals focus from the field. */
@Composable
fun GermanCharBar(enabled: Boolean, onChar: (String) -> Unit, modifier: Modifier = Modifier) {
    var upper by remember { mutableStateOf(false) }
    Row(
        modifier.clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Keyboard, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        listOf("ä", "ö", "ü", "ß").forEach { base ->
            val ch = if (upper && base != "ß") base.uppercase() else base
            CharKey(ch, enabled) {
                onChar(ch)
                upper = false
            }
        }
        CharKey("⇧", enabled, highlighted = upper) { upper = !upper }
    }
}

@Composable
private fun CharKey(label: String, enabled: Boolean, highlighted: Boolean = false, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        color = if (highlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 1.dp,
        modifier = Modifier.focusProperties { canFocus = false }.size(width = 54.dp, height = 46.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium)
        }
    }
}

/* ------------------------------ Sentence builder ------------------------------ */

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceBuilder(ex: Exercise, result: CheckResult?, onCheck: (CheckResult) -> Unit) {
    val order = remember(ex.id) { shuffledIndices(ex.words.size, ex.id.hashCode()) }
    val chosen = remember(ex.id) { mutableStateListOf<Int>() }
    val enabled = result == null

    Text(rich(ex.prompt.ifBlank { "Build the sentence:" }), style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant)

    val zone = markColors(
        when {
            result == null -> Mark.NEUTRAL
            result.correct -> Mark.RIGHT
            else -> Mark.WRONG
        }
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = zone.container,
        border = BorderStroke(2.dp, zone.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        FlowRow(
            Modifier.fillMaxWidth().heightIn(min = 84.dp).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (chosen.isEmpty()) {
                Text("Tap the words below in the right order…", style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.CenterVertically))
            }
            chosen.toList().forEach { idx ->
                WordChip(ex.words[idx], filled = true, enabled = enabled) { chosen.remove(idx) }
            }
        }
    }

    FlowRow(
        Modifier.fillMaxWidth().heightIn(min = 56.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        order.filter { it !in chosen }.forEach { idx ->
            WordChip(ex.words[idx], filled = false, enabled = enabled) { chosen.add(idx) }
        }
    }

    if (enabled) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { chosen.clear() }, enabled = chosen.isNotEmpty()) {
                Icon(Icons.Rounded.RestartAlt, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Reset")
            }
            Button(
                onClick = { onCheck(AnswerChecker.checkSentence(ex, chosen.joinToString(" ") { ex.words[it] })) },
                enabled = chosen.size == ex.words.size,
            ) { Text("Check") }
        }
    }
}

@Composable
private fun WordChip(text: String, filled: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = if (filled) c.primaryContainer else c.surfaceContainerLowest,
        contentColor = if (filled) c.onPrimaryContainer else c.onSurface,
        border = BorderStroke(1.dp, if (filled) c.primary.copy(alpha = 0.4f) else c.outlineVariant),
        shadowElevation = if (filled) 0.dp else 1.dp,
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
    }
}

/* ------------------------------ Matching ------------------------------ */

private val pairColors = listOf(
    Color(0xFF2A9D8F), Color(0xFFE09F3E), Color(0xFFE76F51), Color(0xFF457B9D),
    Color(0xFF8E6CB8), Color(0xFF6A994E), Color(0xFFD16BA5), Color(0xFF8D6E63),
)

@Composable
private fun Matching(ex: Exercise, result: CheckResult?, onCheck: (CheckResult) -> Unit) {
    val n = ex.pairs.size
    val rightOrder = remember(ex.id) { shuffledIndices(n, ex.id.hashCode() * 31 + 7) }
    val assignment = remember(ex.id) { mutableStateMapOf<Int, Int>() } // left index -> right (original) index
    var selectedLeft by remember(ex.id) { mutableStateOf<Int?>(0) }
    val enabled = result == null

    if (ex.prompt.isNotBlank()) Text(rich(ex.prompt), style = MaterialTheme.typography.titleLarge)

    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("1 · Tap an item", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            ex.pairs.forEachIndexed { i, pair ->
                val assigned = assignment[i]
                val mark = when {
                    result != null -> if (assigned == i) Mark.RIGHT else Mark.WRONG
                    selectedLeft == i -> Mark.SELECTED
                    else -> Mark.NEUTRAL
                }
                MatchCell(pair.left, tag = if (assigned != null) i else null, mark = mark, enabled = enabled) {
                    selectedLeft = i
                }
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("2 · …then its partner", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            rightOrder.forEach { r ->
                val owner = assignment.entries.firstOrNull { it.value == r }?.key
                val mark = when {
                    result != null && owner != null -> if (owner == r) Mark.RIGHT else Mark.WRONG
                    else -> Mark.NEUTRAL
                }
                MatchCell(ex.pairs[r].right, tag = owner, mark = mark, enabled = enabled) {
                    val left = selectedLeft
                    if (left != null) {
                        owner?.let { assignment.remove(it) }
                        assignment[left] = r
                        selectedLeft = (0 until n).firstOrNull { it !in assignment.keys }
                    } else if (owner != null) {
                        assignment.remove(owner)
                        selectedLeft = owner
                    }
                }
            }
        }
    }

    if (enabled) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { assignment.clear(); selectedLeft = 0 }, enabled = assignment.isNotEmpty()) {
                Icon(Icons.Rounded.RestartAlt, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Reset")
            }
            Button(
                onClick = {
                    val ok = (0 until n).all { assignment[it] == it }
                    onCheck(CheckResult(ok, ex.pairs.joinToString("\n") { "${it.left}  →  ${it.right}" }))
                },
                enabled = assignment.size == n,
            ) { Text("Check") }
        }
    }
}

@Composable
private fun MatchCell(text: String, tag: Int?, mark: Mark, enabled: Boolean, onClick: () -> Unit) {
    val col = markColors(mark)
    val tagColor = tag?.let { pairColors[it % pairColors.size] }
    val container = if (mark == Mark.NEUTRAL && tagColor != null) tagColor.copy(alpha = 0.16f) else col.container
    val border = if (mark == Mark.NEUTRAL && tagColor != null) tagColor else col.border
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = container,
        contentColor = col.content,
        border = BorderStroke(if (mark == Mark.NEUTRAL && tagColor == null) 1.dp else 2.dp, border),
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (tagColor != null) {
                Box(Modifier.size(24.dp).clip(CircleShape).background(tagColor), contentAlignment = Alignment.Center) {
                    Text("${tag + 1}", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
            }
            Text(rich(text), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        }
    }
}

/* ------------------------------ Feedback ------------------------------ */

@Composable
fun FeedbackPanel(
    result: CheckResult,
    explanation: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val x = AppColors.extra
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = if (result.correct) x.successContainer else x.wrongContainer,
        contentColor = if (result.correct) x.onSuccessContainer else x.onWrongContainer,
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (result.correct) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel, null,
                tint = if (result.correct) x.success else x.wrong, modifier = Modifier.size(36.dp),
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f).widthIn(max = 900.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (result.correct) "Richtig!" else "Nicht ganz…", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold)
                if (!result.correct && result.correctAnswer.isNotBlank()) {
                    Text(buildAnnotatedString {
                        append("Correct answer: ")
                        withStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold)) { append(result.correctAnswer) }
                    }, style = MaterialTheme.typography.bodyLarge)
                }
                if (explanation.isNotBlank()) Text(rich(explanation), style = MaterialTheme.typography.bodyLarge)
            }
            if (action != null) {
                Spacer(Modifier.width(16.dp))
                action()
            }
        }
    }
}
