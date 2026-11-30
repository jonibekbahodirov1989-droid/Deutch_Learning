package com.azim.deutsch.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.azim.deutsch.MainViewModel
import com.azim.deutsch.data.FontSize
import com.azim.deutsch.data.ProgressRepository.Companion.topicKey
import com.azim.deutsch.data.ProgressRepository.Companion.trackKey
import com.azim.deutsch.data.ThemeMode
import com.azim.deutsch.ui.common.PaneHeader
import com.azim.deutsch.ui.common.SectionCard
import com.azim.deutsch.ui.common.rich
import com.azim.deutsch.ui.theme.AppColors
import com.azim.deutsch.ui.theme.schemeFor
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(vm: MainViewModel, onOpenTopic: (Int) -> Unit, onMistakes: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxWidth > 900.dp) {
            Row(Modifier.fillMaxSize()) {
                Column(Modifier.weight(0.42f).fillMaxSize().verticalScroll(rememberScrollState())) {
                    PaneHeader("Settings")
                    SettingsColumn(vm)
                }
                Column(Modifier.weight(0.58f).fillMaxSize().verticalScroll(rememberScrollState())) {
                    PaneHeader("Progress")
                    ProgressColumn(vm, onOpenTopic, onMistakes)
                }
            }
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                PaneHeader("Settings & Progress")
                SettingsColumn(vm)
                ProgressColumn(vm, onOpenTopic, onMistakes)
            }
        }
    }
}

@Composable
private fun SettingsColumn(vm: MainViewModel) {
    val loaded by vm.settings.collectAsStateWithLifecycle()
    val settings = loaded ?: com.azim.deutsch.data.AppSettings()
    var confirmReset by remember { mutableStateOf(false) }

    Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionCard(Modifier.fillMaxWidth()) {
            Text("Theme", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ThemeMode.entries.forEach { mode ->
                    ThemeOption(mode, selected = settings.themeMode == mode, modifier = Modifier.weight(1f)) { vm.setTheme(mode) }
                }
            }
        }

        SectionCard(Modifier.fillMaxWidth()) {
            Text("Font size", style = MaterialTheme.typography.titleMedium)
            val sizes = FontSize.entries
            Slider(
                value = sizes.indexOf(settings.fontSize).toFloat(),
                onValueChange = { vm.setFontSize(sizes[it.roundToInt().coerceIn(0, sizes.lastIndex)]) },
                valueRange = 0f..sizes.lastIndex.toFloat(),
                steps = sizes.size - 2,
            )
            Row {
                sizes.forEach {
                    Text(it.label, style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (it == settings.fontSize) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(rich("Als ich klein war, **wohnte** ich in `Taschkent`."), style = MaterialTheme.typography.bodyLarge)
        }

        SectionCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Folder, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Content", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Lessons are read from app/src/main/assets/content (topic_01.json … topic_24.json, horen_a2.json) and " +
                    "audio from assets/audio. Replace the files and rebuild – no code changes needed.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            Text("100% offline · progress stored on this tablet only", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        SectionCard(Modifier.fillMaxWidth()) {
            Text("Reset learning progress", style = MaterialTheme.typography.titleMedium)
            Text("Clears scores, streak and the mistakes queue. Notes and bookmarks are kept.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = { confirmReset = true }) {
                Icon(Icons.Rounded.DeleteForever, null); Spacer(Modifier.width(6.dp)); Text("Reset progress…")
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset all progress?") },
            text = { Text("Scores, streak and the mistakes queue will be deleted. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { vm.resetProgress(); confirmReset = false }) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun ThemeOption(mode: ThemeMode, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val preview = schemeFor(if (mode == ThemeMode.SYSTEM) ThemeMode.LIGHT else mode, systemDark = false)
    val dark = schemeFor(ThemeMode.DARK, true)
    val c = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = c.surfaceContainerLowest,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) c.primary else c.outlineVariant),
        modifier = modifier,
    ) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(10.dp))) {
                Box(Modifier.weight(1f).fillMaxSize().background(preview.background), contentAlignment = Alignment.Center) {
                    Text("Aa", color = preview.onBackground, fontWeight = FontWeight.Bold)
                }
                if (mode == ThemeMode.SYSTEM) {
                    Box(Modifier.weight(1f).fillMaxSize().background(dark.background), contentAlignment = Alignment.Center) {
                        Text("Aa", color = dark.onBackground, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (selected) {
                    Icon(Icons.Rounded.CheckCircle, null, Modifier.size(16.dp), tint = c.primary)
                    Spacer(Modifier.width(4.dp))
                }
                Text(mode.label, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ProgressColumn(vm: MainViewModel, onOpenTopic: (Int) -> Unit, onMistakes: () -> Unit) {
    val summary by vm.summary.collectAsStateWithLifecycle()
    val topics by vm.topics.collectAsStateWithLifecycle()
    val listening by vm.listening.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    val bookmarks by vm.bookmarks.collectAsStateWithLifecycle()
    val topicList = topics.orEmpty()

    Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionCard(Modifier.fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Metric("${summary.streak}", "day streak")
                Metric("${summary.totalAnswered}", "answers")
                Metric(summary.accuracy?.let { "$it%" } ?: "–", "accuracy")
                Metric("${summary.mistakes}", "mistakes")
            }
            Spacer(Modifier.height(14.dp))
            Button(onClick = onMistakes, enabled = summary.mistakes > 0) { Text("Review mistakes") }
        }

        SectionCard(Modifier.fillMaxWidth()) {
            Text("Grammar topics", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            topicList.forEachIndexed { i, t ->
                val key = topicKey(t.id)
                val p = progress[key]
                val s = stats.filter { it.sourceKey == key }
                val attempts = s.sumOf { it.attempts }
                val acc = if (attempts > 0) s.sumOf { it.correct } * 100 / attempts else null
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onOpenTopic(t.id) }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("${t.id}", modifier = Modifier.width(32.dp), style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(rich(t.title), modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyLarge)
                    LinearProgressIndicator(
                        progress = { (acc ?: 0) / 100f },
                        modifier = Modifier.width(100.dp).height(6.dp),
                        strokeCap = StrokeCap.Round,
                        drawStopIndicator = {},
                    )
                    Text(acc?.let { "$it%" } ?: "–", modifier = Modifier.width(56.dp).padding(start = 10.dp),
                        style = MaterialTheme.typography.labelLarge)
                    Box(Modifier.width(24.dp)) {
                        if (p?.completed == true) Icon(Icons.Rounded.CheckCircle, "Mastered", Modifier.size(18.dp), tint = AppColors.extra.success)
                    }
                }
                if (i < topicList.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
        }

        val tracks = listening?.tracks.orEmpty()
        if (tracks.isNotEmpty()) {
            SectionCard(Modifier.fillMaxWidth()) {
                Text("Listening", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                tracks.forEach { t ->
                    val p = progress[trackKey(t.id)]
                    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(t.title, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        Text(p?.let { "best ${it.bestAccuracy}%" } ?: "not started", style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        SectionCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Bookmark, null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(8.dp))
                Text("Bookmarked notes", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(8.dp))
            if (bookmarks.isEmpty()) {
                Text("Tap the bookmark icon on any theory card to save it here.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            bookmarks.forEach { b ->
                val topicTitle = topicList.firstOrNull { it.id == b.topicId }?.title.orEmpty()
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onOpenTopic(b.topicId) }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(rich(b.heading.ifBlank { "Theory card ${b.blockIndex + 1}" }), style = MaterialTheme.typography.bodyLarge)
                        Text(rich("${b.topicId}. $topicTitle"), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Metric(value: String, label: String) {
    Column {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
