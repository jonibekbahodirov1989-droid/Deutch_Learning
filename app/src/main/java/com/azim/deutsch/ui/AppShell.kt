package com.azim.deutsch.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.azim.deutsch.MainViewModel
import com.azim.deutsch.SessionItem
import com.azim.deutsch.ui.exercise.PracticeSession
import com.azim.deutsch.ui.grammar.GrammarScreen
import com.azim.deutsch.ui.home.HomeScreen
import com.azim.deutsch.ui.listening.ListeningScreen
import com.azim.deutsch.ui.settings.SettingsScreen
import kotlinx.coroutines.launch

enum class Dest(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home),
    GRAMMAR("B1 Grammar", Icons.AutoMirrored.Rounded.MenuBook),
    LISTENING("A2 Hören", Icons.Rounded.Headphones),
    SETTINGS("Progress", Icons.Rounded.Insights),
}

/** A running Daily Mix / Mistakes review, shown over the current screen. */
data class ActiveSession(
    val title: String,
    val subtitle: String,
    val items: List<SessionItem>,
    val kind: Kind,
    val id: Long = System.nanoTime(),
) {
    enum class Kind { DAILY_MIX, MISTAKES }
}

@Composable
fun AppShell(vm: MainViewModel) {
    var dest by rememberSaveable { mutableStateOf(Dest.HOME) }
    var selectedTopicId by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedTrackId by rememberSaveable { mutableStateOf<String?>(null) }
    var session by remember { mutableStateOf<ActiveSession?>(null) }
    val scope = rememberCoroutineScope()

    fun openTopic(id: Int) {
        session = null
        selectedTopicId = id
        dest = Dest.GRAMMAR
    }

    fun startDailyMix() = scope.launch {
        session = ActiveSession("Daily 5-Minute Mix", "Mistakes first, then due questions", vm.buildDailyMix(), ActiveSession.Kind.DAILY_MIX)
    }

    fun startMistakes() = scope.launch {
        session = ActiveSession("Mistakes Review", "Answer correctly to clear a question", vm.buildMistakeReview(), ActiveSession.Kind.MISTAKES)
    }

    Row(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        NavigationRail(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            header = {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 12.dp).size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("DE", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium)
                    }
                }
            },
        ) {
            Spacer(Modifier.weight(1f))
            Dest.entries.forEach { d ->
                NavigationRailItem(
                    selected = dest == d && session == null,
                    onClick = { session = null; dest = d },
                    icon = { Icon(d.icon, contentDescription = d.label) },
                    label = { Text(d.label, style = MaterialTheme.typography.labelMedium) },
                    colors = NavigationRailItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    modifier = Modifier.padding(vertical = 6.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.height(12.dp))
        }

        Box(Modifier.weight(1f).fillMaxHeight()) {
            val active = session
            if (active != null) {
                BackHandler { session = null }
                PracticeSession(
                    title = active.title,
                    subtitle = active.subtitle,
                    items = active.items,
                    sessionId = active.id,
                    showSource = true,
                    emptyMessage = if (active.kind == ActiveSession.Kind.MISTAKES)
                        "No mistakes in the queue. Gut gemacht!"
                    else "Practise at least one grammar topic first. The mix only uses topics you have already studied.",
                    onAnswer = { item, correct -> vm.recordAnswer(item.exercise.id, item.sourceKey, correct) },
                    onFinish = { _, _ -> },
                    onClose = { session = null },
                    onRestart = {
                        if (active.kind == ActiveSession.Kind.MISTAKES) startMistakes() else startDailyMix()
                    },
                )
            } else when (dest) {
                Dest.HOME -> HomeScreen(
                    vm = vm,
                    onDailyMix = { startDailyMix() },
                    onMistakes = { startMistakes() },
                    onOpenTopic = ::openTopic,
                    onOpenListening = { dest = Dest.LISTENING },
                )
                Dest.GRAMMAR -> GrammarScreen(
                    vm = vm,
                    selectedTopicId = selectedTopicId,
                    onSelectTopic = { selectedTopicId = it },
                )
                Dest.LISTENING -> ListeningScreen(
                    vm = vm,
                    selectedTrackId = selectedTrackId,
                    onSelectTrack = { selectedTrackId = it },
                )
                Dest.SETTINGS -> SettingsScreen(
                    vm = vm,
                    onOpenTopic = ::openTopic,
                    onMistakes = { startMistakes() },
                )
            }
        }
    }
}
