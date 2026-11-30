package com.azim.deutsch.ui.grammar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.azim.deutsch.MainViewModel
import com.azim.deutsch.SessionItem
import com.azim.deutsch.data.ProgressRepository.Companion.topicKey
import com.azim.deutsch.data.db.ProgressEntry
import com.azim.deutsch.data.model.TheoryBlock
import com.azim.deutsch.data.model.Topic
import com.azim.deutsch.data.model.TopicLoad
import com.azim.deutsch.ui.common.EmptyState
import com.azim.deutsch.ui.common.NumberBadge
import com.azim.deutsch.ui.common.PaneHeader
import com.azim.deutsch.ui.common.Pill
import com.azim.deutsch.ui.common.RichBody
import com.azim.deutsch.ui.common.SectionCard
import com.azim.deutsch.ui.common.TwoPane
import com.azim.deutsch.ui.common.rich
import com.azim.deutsch.ui.exercise.PracticeSession
import com.azim.deutsch.ui.exercise.kind
import com.azim.deutsch.ui.theme.AppColors
import kotlinx.coroutines.delay

@Composable
fun GrammarScreen(vm: MainViewModel, selectedTopicId: Int?, onSelectTopic: (Int?) -> Unit) {
    val topics by vm.topics.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()
    val loaded = topics ?: return
    val selected = loaded.firstOrNull { it.id == selectedTopicId }

    TwoPane(
        hasSelection = selected != null,
        onBack = { onSelectTopic(null) },
        list = { TopicList(loaded, progress, selected?.id) { onSelectTopic(it) } },
        detail = { onBack ->
            if (selected == null) {
                EmptyState(Icons.AutoMirrored.Rounded.MenuBook, "Pick a topic",
                    "Choose one of the 24 B1 topics on the left to read the theory or start practising.")
            } else {
                TopicDetail(vm, selected, progress[topicKey(selected.id)], onBack)
            }
        },
    )
}

/* ------------------------------ Topic list (left pane) ------------------------------ */

@Composable
private fun TopicList(
    topics: List<TopicLoad>,
    progress: Map<String, ProgressEntry>,
    selectedId: Int?,
    onSelect: (Int) -> Unit,
) {
    val done = topics.count { progress[topicKey(it.id)]?.completed == true }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLow)) {
        PaneHeader("B1 Grammatik", "$done of ${topics.size} topics mastered")
        LazyColumn(contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp)) {
            itemsIndexed(topics, key = { _, t -> t.fileName }) { _, t ->
                val p = progress[topicKey(t.id)]
                val isSelected = t.id == selectedId
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
                        .clickable { onSelect(t.id) }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NumberBadge(t.id, done = p?.completed == true, selected = isSelected)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(rich(t.title), style = MaterialTheme.typography.titleMedium, maxLines = 2,
                            overflow = TextOverflow.Ellipsis)
                        val topic = t.topic
                        val meta = when {
                            topic == null -> "JSON error – tap for details"
                            topic.exercises.isEmpty() -> listOf(topic.category, "theory only").filter { it.isNotBlank() }.joinToString(" · ")
                            else -> listOf(topic.category, "${topic.exercises.size} exercises").filter { it.isNotBlank() }.joinToString(" · ")
                        }
                        Text(meta, style = MaterialTheme.typography.bodySmall,
                            color = if (topic == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                        if (p != null && p.sessions > 0) {
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { p.bestAccuracy / 100f },
                                modifier = Modifier.fillMaxWidth(0.7f).height(4.dp),
                                strokeCap = StrokeCap.Round,
                                drawStopIndicator = {},
                            )
                        }
                    }
                    if (p != null && p.sessions > 0) {
                        Spacer(Modifier.width(8.dp))
                        Text("${p.bestAccuracy}%", style = MaterialTheme.typography.labelLarge,
                            color = if (p.completed) AppColors.extra.success else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

/* ------------------------------ Topic detail (right pane) ------------------------------ */

@Composable
private fun TopicDetail(vm: MainViewModel, load: TopicLoad, progress: ProgressEntry?, onBack: (() -> Unit)?) {
    var tab by rememberSaveable(load.id) { mutableIntStateOf(0) }
    val topic = load.topic

    Column(Modifier.fillMaxSize()) {
        PaneHeader(
            title = "${load.id}. ${load.title}",
            subtitle = topic?.let { listOf(it.level, it.category).filter { s -> s.isNotBlank() }.joinToString(" · ") },
            onBack = onBack,
        ) {
            if (progress != null && progress.sessions > 0) {
                Pill("Best ${progress.bestAccuracy}%")
            }
        }
        if (topic == null) {
            JsonError(load)
            return@Column
        }
        PrimaryTabRow(selectedTabIndex = tab, containerColor = Color.Transparent) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("1. Theory & Notes") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("2. Practice Arena") })
        }
        when (tab) {
            0 -> TheoryTab(vm, topic)
            else -> PracticeTab(vm, topic, progress)
        }
    }
}

@Composable
private fun JsonError(load: TopicLoad) {
    SectionCard(Modifier.padding(24.dp), color = AppColors.extra.wrongContainer) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.ErrorOutline, null, tint = AppColors.extra.wrong)
            Spacer(Modifier.width(8.dp))
            Text("Could not read assets/content/${load.fileName}", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(8.dp))
        Text(load.error.orEmpty(), style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        Text("Fix the JSON (a missing comma or quote is the usual cause) and rebuild the app.",
            style = MaterialTheme.typography.bodyMedium)
    }
}

/* ------------------------------ Theory ------------------------------ */

@Composable
private fun TheoryTab(vm: MainViewModel, topic: Topic) {
    val bookmarks by vm.bookmarks.collectAsStateWithLifecycle()
    LaunchedEffect(topic.id) { vm.markTheoryRead(topic.id) }

    LazyColumn(
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        if (topic.placeholder) {
            item {
                SectionCard(color = MaterialTheme.colorScheme.tertiaryContainer) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Construction, null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                        Spacer(Modifier.width(10.dp))
                        Text("Placeholder content – replace topic_%02d.json with the final material.".format(topic.id),
                            color = MaterialTheme.colorScheme.onTertiaryContainer)
                    }
                }
            }
        }
        if (topic.summary.isNotBlank()) {
            item { Text(rich(topic.summary), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        itemsIndexed(topic.theoryBlocks) { index, block ->
            val marked = bookmarks.any { it.topicId == topic.id && it.blockIndex == index }
            TheoryBlockCard(block, marked) { vm.toggleBookmark(topic.id, index, block.heading, marked) }
        }
        item { NotesCard(vm, topic.id) }
    }
}

@Composable
fun TheoryBlockCard(block: TheoryBlock, bookmarked: Boolean, onToggleBookmark: () -> Unit) {
    SectionCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Top) {
            Text(rich(block.heading), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f).padding(top = 8.dp))
            IconButton(onClick = onToggleBookmark) {
                Icon(
                    if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (bookmarked) "Remove bookmark" else "Bookmark",
                    tint = if (bookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (block.body.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            RichBody(block.body)
        }
        block.callout?.let {
            Spacer(Modifier.height(14.dp))
            CalloutBox(it.type, it.title, it.text)
        }
        if (block.comparisonTable.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            ComparisonTable(block.tableHeaders, block.comparisonTable.map { it.left to it.right })
        }
        if (block.examples.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Text("Beispiele", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            block.examples.forEach { ex ->
                Row(Modifier.padding(vertical = 3.dp)) {
                    Box(Modifier.padding(top = 10.dp).size(6.dp).clip(RoundedCornerShape(3.dp)).background(MaterialTheme.colorScheme.primary))
                    Spacer(Modifier.width(12.dp))
                    Text(rich(ex), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun CalloutBox(type: String, title: String, text: String) {
    val c = MaterialTheme.colorScheme
    val (icon: ImageVector, bg: Color, accent: Color) = when (type.lowercase()) {
        "tip" -> Triple(Icons.Rounded.Lightbulb, c.secondaryContainer, c.secondary)
        "warning", "warn", "attention" -> Triple(Icons.Rounded.Warning, AppColors.extra.wrongContainer, AppColors.extra.wrong)
        else -> Triple(Icons.Rounded.Info, c.primaryContainer, c.primary)
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(bg),
    ) {
        Box(Modifier.width(5.dp).heightIn(min = 56.dp).background(accent))
        Row(Modifier.padding(14.dp)) {
            Icon(icon, null, tint = accent)
            Spacer(Modifier.width(12.dp))
            Column {
                if (title.isNotBlank()) Text(rich(title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(rich(text), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun ComparisonTable(headers: List<String>, rows: List<Pair<String, String>>) {
    val c = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, c.outlineVariant), color = c.surfaceContainerLowest) {
        Column {
            if (headers.size >= 2) {
                Row(Modifier.fillMaxWidth().background(c.primaryContainer).padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text(rich(headers[0]), Modifier.weight(0.38f), fontWeight = FontWeight.Bold, color = c.onPrimaryContainer)
                    Text(rich(headers[1]), Modifier.weight(0.62f), fontWeight = FontWeight.Bold, color = c.onPrimaryContainer)
                }
            }
            rows.forEachIndexed { i, (l, r) ->
                Row(
                    Modifier.fillMaxWidth()
                        .background(if (i % 2 == 1) c.surfaceContainerLow else Color.Transparent)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(rich(l), Modifier.weight(0.38f).padding(end = 12.dp), style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold)
                    Text(rich(r), Modifier.weight(0.62f), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun NotesCard(vm: MainViewModel, topicId: Int) {
    val saved by vm.note(topicId).collectAsStateWithLifecycle(initialValue = null)
    var text by remember(topicId) { mutableStateOf<String?>(null) }
    // Initialise the editor once the saved note arrives.
    LaunchedEffect(saved) { if (text == null && saved != null) text = saved }
    // Debounced auto-save.
    LaunchedEffect(text) {
        val t = text ?: return@LaunchedEffect
        if (t == saved) return@LaunchedEffect
        delay(600)
        vm.saveNote(topicId, t)
    }
    SectionCard(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.EditNote, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text("My notes", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.weight(1f))
            Text("Saved automatically", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = text.orEmpty(),
            onValueChange = { text = it },
            placeholder = { Text("Write your own examples, mnemonics, questions for the teacher…") },
            minLines = 4,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/* ------------------------------ Practice ------------------------------ */

@Composable
private fun PracticeTab(vm: MainViewModel, topic: Topic, progress: ProgressEntry?) {
    var sessionId by remember(topic.id) { mutableLongStateOf(0L) }
    var shuffle by rememberSaveable { mutableStateOf(true) }
    var items by remember(topic.id) { mutableStateOf<List<SessionItem>?>(null) }
    val key = topicKey(topic.id)

    fun start() {
        val list = topic.exercises.map { SessionItem(it, key, "${topic.id}. ${topic.title}") }
        items = if (shuffle) list.shuffled() else list
        sessionId = System.nanoTime()
    }

    val running = items
    if (running != null) {
        PracticeSession(
            title = "Practice Arena",
            subtitle = null,
            items = running,
            sessionId = sessionId,
            showSource = false,
            emptyMessage = "",
            onAnswer = { item, correct -> vm.recordAnswer(item.exercise.id, item.sourceKey, correct) },
            onFinish = { correct, total -> vm.finishSession(key, correct, total) },
            onClose = { items = null },
            onRestart = { start() },
        )
        return
    }

    if (topic.exercises.isEmpty()) {
        EmptyState(Icons.Rounded.Construction, "No exercises yet",
            "Add an \"exercises\" list to topic_%02d.json and they will appear here automatically.".format(topic.id))
        return
    }

    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionCard(Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
            Text("${topic.exercises.size} exercises", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            val kinds = topic.exercises.groupingBy { it.kind.label }.eachCount()
            Text(kinds.entries.joinToString("  ·  ") { "${it.value} ${it.key.lowercase()}" },
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            if (progress != null && progress.sessions > 0) {
                Text("Sessions: ${progress.sessions}   ·   Best: ${progress.bestAccuracy}%   ·   Last: ${progress.lastAccuracy}%",
                    style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(16.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = ::start) {
                    Icon(Icons.Rounded.PlayArrow, null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (progress?.sessions ?: 0 > 0) "Practise again" else "Start practice")
                }
                FilterChip(
                    selected = shuffle,
                    onClick = { shuffle = !shuffle },
                    label = { Text("Shuffle") },
                    leadingIcon = { Icon(Icons.Rounded.Shuffle, null, Modifier.size(18.dp)) },
                )
            }
        }
        Text("Score 80% or more to mark the topic as mastered. Wrong answers go to your Mistakes queue and come back in the Daily Mix.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(max = 720.dp))
    }
}
