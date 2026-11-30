package com.azim.deutsch.ui.listening

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay5
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.azim.deutsch.MainViewModel
import com.azim.deutsch.data.ProgressRepository.Companion.trackKey
import com.azim.deutsch.data.db.ProgressEntry
import com.azim.deutsch.data.model.Track
import com.azim.deutsch.ui.common.EmptyState
import com.azim.deutsch.ui.common.NumberBadge
import com.azim.deutsch.ui.common.PaneHeader
import com.azim.deutsch.ui.common.Pill
import com.azim.deutsch.ui.common.SectionCard
import com.azim.deutsch.ui.common.TwoPane
import com.azim.deutsch.ui.common.rich
import com.azim.deutsch.ui.exercise.CheckResult
import com.azim.deutsch.ui.exercise.ExerciseView
import com.azim.deutsch.ui.exercise.FeedbackPanel
import com.azim.deutsch.ui.theme.AppColors
import kotlinx.coroutines.delay

@Composable
fun ListeningScreen(vm: MainViewModel, selectedTrackId: String?, onSelectTrack: (String?) -> Unit) {
    val load by vm.listening.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()
    val listening = load ?: return
    val tracks = listening.tracks
    val selected = tracks.firstOrNull { it.id == selectedTrackId }

    TwoPane(
        hasSelection = selected != null,
        onBack = { onSelectTrack(null) },
        list = {
            Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLow)) {
                PaneHeader("A2 Hören", "Short clips · ${tracks.size} tracks")
                if (listening.error != null) {
                    Text(listening.error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(24.dp))
                }
                LazyColumn(contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp)) {
                    items(tracks, key = { it.id }) { t ->
                        TrackRow(t, tracks.indexOf(t) + 1, progress[trackKey(t.id)], t.id == selected?.id) { onSelectTrack(t.id) }
                    }
                }
            }
        },
        detail = { onBack ->
            if (selected == null) {
                EmptyState(Icons.Rounded.Headphones, "Pick a track",
                    "Each clip is 30–60 seconds. Listen, then answer the questions. The transcript is hidden until you need it.")
            } else {
                TrackDetail(vm, selected, onBack)
            }
        },
    )
}

@Composable
private fun TrackRow(track: Track, number: Int, p: ProgressEntry?, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp).clip(RoundedCornerShape(16.dp))
            .background(if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
            .clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NumberBadge(number, done = p?.completed == true, selected = selected)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(track.title, style = MaterialTheme.typography.titleMedium)
            Text("${track.level} · ${track.questions.size} questions", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (p != null && p.sessions > 0) Text("${p.bestAccuracy}%", style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun TrackDetail(vm: MainViewModel, track: Track, onBack: (() -> Unit)?) {
    val results = remember(track.id) { mutableStateMapOf<String, CheckResult>() }
    var attempt by remember(track.id) { mutableStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        PaneHeader(track.title, track.description.ifBlank { null }, onBack) { Pill(track.level) }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AudioPlayerCard(vm, track)
            TranscriptCard(track)

            Text("Fragen", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp))
            if (track.questions.isEmpty()) {
                Text("No questions for this track yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            track.questions.forEachIndexed { i, q ->
                val qKey = "${attempt}_${q.id}"
                SectionCard(Modifier.fillMaxWidth().widthIn(max = 960.dp)) {
                    Text("Frage ${i + 1}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.runtime.key(qKey) {
                        ExerciseView(q, results[q.id], onCheck = { r ->
                            if (results[q.id] == null) {
                                results[q.id] = r
                                vm.recordAnswer(q.id, trackKey(track.id), r.correct)
                                if (results.size == track.questions.size) {
                                    vm.finishSession(trackKey(track.id), results.values.count { it.correct }, track.questions.size)
                                }
                            }
                        })
                    }
                    results[q.id]?.let {
                        Spacer(Modifier.height(12.dp))
                        FeedbackPanel(it, q.explanation)
                    }
                }
            }
            if (track.questions.isNotEmpty() && results.size == track.questions.size) {
                val correct = results.values.count { it.correct }
                SectionCard(Modifier.fillMaxWidth(), color = AppColors.extra.successContainer) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = AppColors.extra.success)
                        Spacer(Modifier.width(10.dp))
                        Text("$correct of ${track.questions.size} correct", style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f), color = AppColors.extra.onSuccessContainer)
                        OutlinedButton(onClick = { results.clear(); attempt++ }) { Text("Try again") }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/* ------------------------------ Player ------------------------------ */

private val speeds = listOf(0.75f, 1.0f, 1.25f)

@Composable
private fun AudioPlayerCard(vm: MainViewModel, track: Track) {
    val context = LocalContext.current
    val hasAudio = remember(track.audioFile) { track.audioFile.isNotBlank() && vm.assetExists(track.audioFile) }

    SectionCard(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainer) {
        if (hasAudio) {
            val audio = remember { AudioController(context.applicationContext) }
            DisposableEffect(audio) { onDispose { audio.release() } }
            LaunchedEffect(track.audioFile) { audio.load(track.audioFile) }
            val ui by audio.state.collectAsStateWithLifecycle()
            LaunchedEffect(ui.isPlaying) {
                while (ui.isPlaying) {
                    audio.tick(); delay(200)
                }
            }
            PlayerControls(
                isPlaying = ui.isPlaying,
                positionMs = ui.positionMs,
                durationMs = ui.durationMs,
                speed = ui.speed,
                onToggle = audio::toggle,
                onRewind = { audio.rewind() },
                onSeek = { audio.seekTo(it) },
                onSpeed = audio::setSpeed,
            )
        } else {
            TtsFallback(track)
        }
    }
}

@Composable
private fun PlayerControls(
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    speed: Float,
    onToggle: () -> Unit,
    onRewind: () -> Unit,
    onSeek: (Long) -> Unit,
    onSpeed: (Float) -> Unit,
) {
    var dragging by remember { mutableStateOf(false) }
    var dragValue by remember { mutableFloatStateOf(0f) }
    val fraction = if (durationMs > 0) positionMs.toFloat() / durationMs else 0f

    Row(verticalAlignment = Alignment.CenterVertically) {
        FilledTonalIconButton(onClick = onRewind, modifier = Modifier.size(56.dp)) {
            Icon(Icons.Rounded.Replay5, contentDescription = "Back 5 seconds", modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.width(12.dp))
        FilledIconButton(
            onClick = onToggle, modifier = Modifier.size(72.dp),
            colors = IconButtonDefaults.filledIconButtonColors(),
        ) {
            Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play", modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.width(20.dp))
        Column(Modifier.weight(1f)) {
            Slider(
                value = if (dragging) dragValue else fraction,
                onValueChange = { dragging = true; dragValue = it },
                onValueChangeFinished = { onSeek((dragValue * durationMs).toLong()); dragging = false },
                enabled = durationMs > 0,
            )
            Row {
                Text(formatTime(if (dragging) (dragValue * durationMs).toLong() else positionMs),
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                Text(formatTime(durationMs), style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    SpeedSelector(speed, onSpeed)
}

@Composable
private fun SpeedSelector(speed: Float, onSpeed: (Float) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Speed", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        SingleChoiceSegmentedButtonRow {
            speeds.forEachIndexed { i, s ->
                SegmentedButton(
                    selected = speed == s,
                    onClick = { onSpeed(s) },
                    shape = SegmentedButtonDefaults.itemShape(i, speeds.size),
                ) { Text(if (s == 1f) "1.0x" else "${s}x") }
            }
        }
    }
}

@Composable
private fun TtsFallback(track: Track) {
    val context = LocalContext.current
    val tts = remember { TtsController(context.applicationContext) }
    DisposableEffect(tts) { onDispose { tts.shutdown() } }
    val ready by tts.ready.collectAsStateWithLifecycle()
    var speed by rememberSaveable { mutableFloatStateOf(1f) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.GraphicEq, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("Audio file not added yet", style = MaterialTheme.typography.titleMedium)
            Text("Expected: app/src/main/assets/${track.audioFile.ifBlank { "audio/<file>.mp3" }}",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    Spacer(Modifier.height(14.dp))
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FilledIconButton(onClick = { tts.speak(track.transcript, speed) }, enabled = ready == true && track.transcript.isNotBlank(),
            modifier = Modifier.size(56.dp)) {
            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = "Read aloud")
        }
        FilledTonalIconButton(onClick = { tts.stop() }, modifier = Modifier.size(56.dp)) {
            Icon(Icons.Rounded.Stop, contentDescription = "Stop")
        }
        Text(
            when (ready) {
                null -> "Preparing device voice…"
                true -> "Meanwhile, listen with the tablet's German voice."
                false -> "No German text-to-speech voice installed on this device."
            },
            style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f),
        )
    }
    Spacer(Modifier.height(12.dp))
    SpeedSelector(speed) { speed = it }
}

private fun formatTime(ms: Long): String {
    val s = (ms / 1000).toInt()
    return "%d:%02d".format(s / 60, s % 60)
}

/* ------------------------------ Transcript ------------------------------ */

private data class Token(val text: String, val gloss: String?, val key: String?)

private const val PUNCT = ".,!?;:„“\"()«»…–—'‚‘"

/** Splits the transcript into tokens and marks words/phrases (up to 3 words) found in the glossary. */
private fun tokenize(line: String, glossary: Map<String, String>): List<Token> {
    val lookup = glossary.mapKeys { it.key.trim().lowercase() }
    val words = line.split(' ').filter { it.isNotEmpty() }
    val out = mutableListOf<Token>()
    var i = 0
    while (i < words.size) {
        var matched = false
        for (n in 3 downTo 1) {
            if (i + n > words.size) continue
            val phrase = words.subList(i, i + n).joinToString(" ")
            val core = phrase.trim { it in PUNCT }.lowercase()
            val gloss = lookup[core]
            if (gloss != null) {
                out += Token(phrase, gloss, phrase.trim { it in PUNCT })
                i += n; matched = true; break
            }
        }
        if (!matched) {
            out += Token(words[i], null, null); i++
        }
    }
    return out
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TranscriptCard(track: Track) {
    var shown by rememberSaveable(track.id) { mutableStateOf(false) }
    SectionCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Transcript", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = { shown = !shown }) {
                Icon(if (shown) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (shown) "Hide" else "Reveal")
            }
        }
        if (!shown) {
            Text("Try listening first. Reveal the text when you are stuck – underlined words show a translation when tapped.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Spacer(Modifier.height(8.dp))
            track.transcript.lines().filter { it.isNotBlank() }.forEach { line ->
                FlowRow(
                    Modifier.padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    tokenize(line, track.glossary).forEach { t ->
                        if (t.gloss == null) Text(t.text, style = MaterialTheme.typography.bodyLarge)
                        else GlossWord(t)
                    }
                }
            }
            if (track.glossary.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Translate, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(6.dp))
                    Text("${track.glossary.size} words with translations (UZ / EN)", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun GlossWord(token: Token) {
    var open by remember { mutableStateOf(false) }
    Box {
        Text(
            token.text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                .clickable { open = true }
                .padding(horizontal = 3.dp),
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 10.dp).widthIn(min = 180.dp, max = 360.dp)) {
                Text(token.key.orEmpty(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                val parts = token.gloss.orEmpty().split('/').map { it.trim() }.filter { it.isNotEmpty() }
                if (parts.size == 2) {
                    GlossLine("UZ", parts[0]); GlossLine("EN", parts[1])
                } else {
                    Text(rich(token.gloss.orEmpty()), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun GlossLine(lang: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Box(
            Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) { Text(lang, style = MaterialTheme.typography.labelSmall) }
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}
