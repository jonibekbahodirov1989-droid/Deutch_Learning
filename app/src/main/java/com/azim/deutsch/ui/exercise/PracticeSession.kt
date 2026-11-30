package com.azim.deutsch.ui.exercise

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.azim.deutsch.SessionItem
import com.azim.deutsch.ui.common.EmptyState
import com.azim.deutsch.ui.common.Pill
import com.azim.deutsch.ui.common.SectionCard
import com.azim.deutsch.ui.common.rich
import com.azim.deutsch.ui.theme.AppColors

/**
 * A run through a list of exercises with instant feedback, progress bar and a summary at the end.
 * Used by topic practice, the Daily Mix and the Mistakes review.
 */
@Composable
fun PracticeSession(
    title: String,
    subtitle: String?,
    items: List<SessionItem>,
    sessionId: Long,
    showSource: Boolean,
    emptyMessage: String,
    onAnswer: (SessionItem, Boolean) -> Unit,
    onFinish: (correct: Int, total: Int) -> Unit,
    onClose: (() -> Unit)?,
    onRestart: () -> Unit,
) = key(sessionId) {
    var index by remember { mutableIntStateOf(0) }
    val results = remember { mutableStateMapOf<Int, CheckResult>() }
    var finished by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()

    LaunchedEffect(index) { scroll.scrollTo(0) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 24.dp, top = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onClose != null) {
                IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, contentDescription = "Close") }
            } else Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(rich(title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (items.isNotEmpty() && !finished) {
                Text("${index + 1} / ${items.size}", style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        if (items.isEmpty()) {
            EmptyState(Icons.Rounded.TaskAlt, "Nothing to practise yet", emptyMessage)
            return@Column
        }

        val answeredCount = index + if (results[index] != null || finished) 1 else 0
        LinearProgressIndicator(
            progress = { answeredCount.toFloat() / items.size },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(6.dp),
            strokeCap = StrokeCap.Round,
            drawStopIndicator = {},
        )

        if (finished) {
            SessionSummary(items, results, onRestart, onClose)
            return@Column
        }

        val item = items[index]
        val result = results[index]

        Box(Modifier.weight(1f).fillMaxWidth()) {
            Column(
                Modifier.fillMaxSize().verticalScroll(scroll),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(Modifier.widthIn(max = 960.dp).fillMaxWidth().padding(24.dp)) {
                    if (showSource) {
                        Pill(item.sourceTitle.replace("`", ""), container = MaterialTheme.colorScheme.surfaceContainerHigh,
                            content = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                    }
                    ExerciseView(
                        exercise = item.exercise,
                        result = result,
                        onCheck = { r ->
                            if (results[index] == null) {
                                results[index] = r
                                onAnswer(item, r.correct)
                            }
                        },
                    )
                }
            }
        }

        if (result != null) {
            val last = index == items.lastIndex
            FeedbackPanel(
                result = result,
                explanation = item.exercise.explanation,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            ) {
                Button(onClick = {
                    if (last) {
                        finished = true
                        onFinish(results.values.count { it.correct }, items.size)
                    } else index++
                }) { Text(if (last) "See results" else "Next") }
            }
        }
    }
}

@Composable
private fun SessionSummary(
    items: List<SessionItem>,
    results: Map<Int, CheckResult>,
    onRestart: () -> Unit,
    onClose: (() -> Unit)?,
) {
    val correct = results.values.count { it.correct }
    val pct = correct * 100 / items.size
    val missed = items.indices.filter { results[it]?.correct == false }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.widthIn(max = 760.dp).fillMaxWidth().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("$pct%", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold,
                color = if (pct >= 80) AppColors.extra.success else MaterialTheme.colorScheme.primary)
            Text("$correct of ${items.size} correct", style = MaterialTheme.typography.titleMedium)
            Text(
                when {
                    pct >= 80 -> "Ausgezeichnet! Topic marked as mastered."
                    pct >= 50 -> "Gut! A little more practice and you have it."
                    else -> "Keep going — every mistake is saved to your review queue."
                },
                style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                OutlinedButton(onClick = onRestart) { Text("Practise again") }
                if (onClose != null) Button(onClick = onClose) { Text("Done") }
            }
            if (missed.isNotEmpty()) {
                Text("To review", style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth())
                missed.forEach { i ->
                    val ex = items[i].exercise
                    SectionCard(Modifier.fillMaxWidth()) {
                        Text(rich(ex.prompt.ifBlank { ex.id }), style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(results[i]?.correctAnswer.orEmpty(), style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold, color = AppColors.extra.success)
                        if (ex.explanation.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(rich(ex.explanation), style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
