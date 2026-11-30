package com.azim.deutsch.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.azim.deutsch.MainViewModel
import com.azim.deutsch.data.ProgressRepository.Companion.topicKey
import com.azim.deutsch.ui.common.rich
import com.azim.deutsch.ui.theme.AppColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    vm: MainViewModel,
    onDailyMix: () -> Unit,
    onMistakes: () -> Unit,
    onOpenTopic: (Int) -> Unit,
    onOpenListening: () -> Unit,
) {
    val summary by vm.summary.collectAsStateWithLifecycle()
    val topics by vm.topics.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()
    val topicList = topics.orEmpty()
    val mastered = topicList.count { progress[topicKey(it.id)]?.completed == true }
    val lastTopic = topicList
        .mapNotNull { t -> progress[topicKey(t.id)]?.let { t to it.lastStudied } }
        .filter { it.second > 0 }
        .maxByOrNull { it.second }?.first

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(32.dp)) {
        Text(greeting(), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
        Text(
            LocalDate.now().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(Locale.GERMAN)),
            style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard(Icons.Rounded.LocalFireDepartment, "${summary.streak}",
                if (summary.streak == 1) "day streak" else "day streak", Color(0xFFE07A3F), Modifier.weight(1f))
            StatCard(Icons.Rounded.School, "$mastered / ${topicList.size}", "topics mastered",
                MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            StatCard(Icons.Rounded.TrackChanges, summary.accuracy?.let { "$it%" } ?: "–", "overall accuracy",
                MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
            StatCard(Icons.Rounded.Replay, "${summary.mistakes}", "in mistakes queue",
                AppColors.extra.wrong, Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val wide = maxWidth > 900.dp
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    DailyMixCard(summary.answeredToday, onDailyMix, Modifier.weight(1.6f))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        SmallActionCard(Icons.Rounded.Replay, "Mistakes Review",
                            if (summary.mistakes == 0) "Queue is empty" else "${summary.mistakes} questions to fix", onMistakes)
                        if (lastTopic != null) {
                            SmallActionCard(Icons.Rounded.School, "Continue", "${lastTopic.id}. ${lastTopic.title}") { onOpenTopic(lastTopic.id) }
                        } else {
                            SmallActionCard(Icons.Rounded.School, "Start here", "Topic 1 · als & immer wenn") { onOpenTopic(1) }
                        }
                        SmallActionCard(Icons.Rounded.Headphones, "A2 Hören", "Short listening clips", onOpenListening)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    DailyMixCard(summary.answeredToday, onDailyMix, Modifier.fillMaxWidth())
                    SmallActionCard(Icons.Rounded.Replay, "Mistakes Review", "${summary.mistakes} questions", onMistakes)
                }
            }
        }

        Spacer(Modifier.height(32.dp))
        Text("Your 24 topics", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text("Tap a tile to open it. Colour shows your best score.", style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(14.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            topicList.forEach { t ->
                val p = progress[topicKey(t.id)]
                val c = MaterialTheme.colorScheme
                val (bg, fg) = when {
                    p?.completed == true -> AppColors.extra.successContainer to AppColors.extra.onSuccessContainer
                    p != null && p.sessions > 0 -> c.secondaryContainer to c.onSecondaryContainer
                    p?.theoryRead == true -> c.surfaceContainerHigh to c.onSurface
                    else -> c.surfaceContainerLow to c.onSurfaceVariant
                }
                Surface(
                    onClick = { onOpenTopic(t.id) },
                    shape = RoundedCornerShape(16.dp),
                    color = bg,
                    contentColor = fg,
                    border = BorderStroke(1.dp, c.outlineVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.width(200.dp).height(96.dp),
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row {
                            Text("${t.id}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            if (p != null && p.sessions > 0) Text("${p.bestAccuracy}%", style = MaterialTheme.typography.labelLarge)
                        }
                        Text(rich(t.title), style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

private fun greeting(): String {
    val h = java.time.LocalTime.now().hour
    return when {
        h < 11 -> "Guten Morgen!"
        h < 18 -> "Guten Tag!"
        else -> "Guten Abend!"
    }
}

@Composable
private fun StatCard(icon: ImageVector, value: String, label: String, accent: Color, modifier: Modifier) {
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(shape = RoundedCornerShape(12.dp), color = accent.copy(alpha = 0.15f), modifier = Modifier.size(44.dp)) {}
                Icon(icon, null, tint = accent)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun DailyMixCard(answeredToday: Int, onClick: () -> Unit, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    Surface(modifier, shape = RoundedCornerShape(28.dp), color = c.primary, contentColor = c.onPrimary) {
        Column(Modifier.padding(32.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Bolt, null, Modifier.size(32.dp))
                Spacer(Modifier.width(10.dp))
                Text("Daily 5-Minute Mix", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "10 quick questions from topics you've already studied. Your past mistakes come first, " +
                    "so the connectors stick long-term.",
                style = MaterialTheme.typography.bodyLarge,
                color = c.onPrimary.copy(alpha = 0.85f),
            )
            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = c.onPrimary, contentColor = c.primary),
                    modifier = Modifier.height(52.dp),
                ) {
                    Text("Start mix", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null)
                }
                Spacer(Modifier.width(20.dp))
                Text("$answeredToday answered today", style = MaterialTheme.typography.bodyMedium,
                    color = c.onPrimary.copy(alpha = 0.8f))
            }
        }
    }
}

@Composable
private fun SmallActionCard(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick, shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(rich(subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
