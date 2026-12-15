package com.samusprax.classeviva.ui.components

import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.samusprax.classeviva.R
import com.samusprax.classeviva.api.AbsenceCategory
import com.samusprax.classeviva.api.AbsenceEvent
import com.samusprax.classeviva.api.Grade
import com.samusprax.classeviva.api.Notes
import com.samusprax.classeviva.api.toCategory
import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class SchoolWidgetType(val defaultOrder: Int) {
    GRADES_SUMMARY(defaultOrder = 0),
    BELOW_SIX_SUBJECTS(defaultOrder = 1),
    NOTES_SUMMARY(defaultOrder = 2),
    ABSENCES_SUMMARY(defaultOrder = 3)
}

data class SchoolWidgetItem(
    val type: SchoolWidgetType,
    val isVisible: Boolean = true,
    val order: Int = type.defaultOrder
)

class WidgetStorage(context: Context) {
    private val prefs = context.getSharedPreferences("school_widgets", Context.MODE_PRIVATE)

    fun save(widgets: List<SchoolWidgetItem>) {
        val raw = widgets
            .sortedBy { it.order }
            .joinToString(",") { "${it.type.name}:${it.isVisible}" }
        prefs.edit().putString("layout", raw).apply()
    }

    fun load(): List<SchoolWidgetItem> {
        val raw = prefs.getString("layout", null) ?: return defaultList()

        val saved = raw.split(",").mapIndexedNotNull { index, entry ->
            val (name, vis) = entry.split(":").takeIf { it.size == 2 } ?: return@mapIndexedNotNull null
            val type = runCatching { SchoolWidgetType.valueOf(name) }.getOrNull() ?: return@mapIndexedNotNull null
            SchoolWidgetItem(type = type, isVisible = vis.toBoolean(), order = index)
        }

        // Add any brand-new widgets you add to the enum later
        val missing = SchoolWidgetType.entries
            .filter { type -> saved.none { it.type == type } }
            .mapIndexed { i, type -> SchoolWidgetItem(type, isVisible = true, order = saved.size + i) }

        return saved + missing
    }

    private fun defaultList() = SchoolWidgetType.entries
        .sortedBy { it.defaultOrder }
        .mapIndexed { i, type -> SchoolWidgetItem(type, isVisible = true, order = i) }
}

class SchoolDashboardController(context: Context) {
    private val storage = WidgetStorage(context)
    private val _widgets = mutableStateListOf<SchoolWidgetItem>().apply {
        addAll(storage.load())
    }

    val widgets: List<SchoolWidgetItem>
        get() = _widgets.sortedBy { it.order }

    fun toggleVisibility(type: SchoolWidgetType) {
        val i = _widgets.indexOfFirst { it.type == type }
        if (i >= 0) {
            _widgets[i] = _widgets[i].copy(isVisible = !_widgets[i].isVisible)
            storage.save(widgets)
        }
    }

    fun moveUp(type: SchoolWidgetType) {
        val sorted = widgets.toMutableList()
        val pos = sorted.indexOfFirst { it.type == type }
        if (pos > 0) {
            sorted[pos] = sorted[pos - 1].also { sorted[pos - 1] = sorted[pos] }
            applyOrder(sorted)
        }
    }

    fun moveDown(type: SchoolWidgetType) {
        val sorted = widgets.toMutableList()
        val pos = sorted.indexOfFirst { it.type == type }
        if (pos in 0 until sorted.lastIndex) {
            sorted[pos] = sorted[pos + 1].also { sorted[pos + 1] = sorted[pos] }
            applyOrder(sorted)
        }
    }

    fun resetDefaults() {
        _widgets.clear()
        SchoolWidgetType.entries.sortedBy { it.defaultOrder }.forEachIndexed { i, type ->
            _widgets.add(SchoolWidgetItem(type, isVisible = true, order = i))
        }
        storage.save(widgets)
    }

    private fun applyOrder(sorted: List<SchoolWidgetItem>) {
        sorted.forEachIndexed { idx, item ->
            val i = _widgets.indexOfFirst { it.type == item.type }
            if (i >= 0) _widgets[i] = item.copy(order = idx)
        }
        storage.save(widgets)
    }
}

private data class SubjectBelowSixInfo(
    val subject: String,
    val average: Double,
    val neededForSix: Double?,
    val isOnTheEdge: Boolean
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BelowSixSubjectsWidget(
    grades: List<Grade>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val belowSixList = remember(grades) {
        grades
            .mapNotNull { grade ->
                val subj = grade.subjectDesc?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val num = grade.decimalValue ?: return@mapNotNull null
                subj to num
            }
            .groupBy({ it.first }, { it.second })
            .mapNotNull { (subj, values) ->
                val avg = values.average()
                if (avg >= 6.0) return@mapNotNull null
                val rawNeeded = 6.0 * (values.size + 1) - values.sum()
                val needed = if (rawNeeded <= 10.0) rawNeeded.coerceAtLeast(1.0) else null
                SubjectBelowSixInfo(
                    subject = subj,
                    average = avg,
                    neededForSix = needed,
                    isOnTheEdge = avg >= 5.5
                )
            }
            .sortedBy { it.average }
    }

    val edgeCount = remember(belowSixList) { belowSixList.count { it.isOnTheEdge } }
    val visibleItems = remember(belowSixList) { belowSixList.take(3) }

    val rowShapes = listOf(
        RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
        RoundedCornerShape(8.dp),
        RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
    )

    val (iconBg, iconFg) = if (belowSixList.isEmpty()) {
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Card(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(
                topStart = 24.dp,
                topEnd = 24.dp,
                bottomStart = 8.dp,
                bottomEnd = 8.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (belowSixList.isEmpty()) {
                                    Icons.Rounded.Check
                                } else {
                                    Icons.AutoMirrored.Outlined.TrendingDown
                                },
                                contentDescription = null,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.insuff),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.tertiary,
                            shape = CircleShape
                        ) {
                            Text(
                                text = when {
                                    belowSixList.isEmpty() -> "Nessuna insufficienza"
                                    edgeCount > 0 -> "$edgeCount in bilico"
                                    else -> "Ordinate per media"
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Surface(
                        shape = CircleShape,
                        color = iconBg,
                        contentColor = iconFg,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = belowSixList.size.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        if (visibleItems.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))

            Card(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(
                    topStart = 8.dp,
                    topEnd = 8.dp,
                    bottomStart = 24.dp,
                    bottomEnd = 24.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    visibleItems.forEachIndexed { index, item ->
                        val shape = if (visibleItems.size == 1) {
                            RoundedCornerShape(24.dp)
                        } else {
                            rowShapes[index.coerceAtMost(rowShapes.lastIndex)]
                        }

                        val barColor = if (item.isOnTheEdge) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.error
                        }

                        val progress by animateFloatAsState(
                            targetValue = (item.average / 6.0).toFloat().coerceIn(0f, 1f),
                            animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
                            label = "BelowSixProgress_${item.subject}"
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = shape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tonalElevation = 1.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.subject,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = when {
                                                item.isOnTheEdge && item.neededForSix != null ->
                                                    "In bilico • serve ~${"%.1f".format(item.neededForSix).replace('.', ',')}"
                                                item.neededForSix != null ->
                                                    "Serve ~${"%.1f".format(item.neededForSix).replace('.', ',')} per il 6"
                                                else ->
                                                    "Serve più di un voto per il 6"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Surface(
                                        shape = CircleShape,
                                        color = barColor.copy(alpha = 0.16f),
                                        contentColor = barColor
                                    ) {
                                        Text(
                                            text = "%.2f".format(item.average).replace('.', ','),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                LinearWavyProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = barColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun GradesSummaryWidget(
    grades: List<Grade>,
    average: Double?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recentGrades = remember(grades) { grades.take(3) }

    val (avgBg, avgFg) = when {
        average == null ->
            MaterialTheme.colorScheme.secondaryContainer to
                    MaterialTheme.colorScheme.onSecondaryContainer

        average >= 6.0 ->
            Color(0xFF1B5E20).copy(alpha = 0.14f) to Color(0xFF2E7D32)

        else ->
            Color(0xFFC62828).copy(alpha = 0.14f) to Color(0xFFC62828)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Card(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(
                topStart = 24.dp,
                topEnd = 24.dp,
                bottomStart = 8.dp,
                bottomEnd = 8.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.School,
                                contentDescription = null,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.grades),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiary,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = if (grades.isEmpty()) {
                                        stringResource(R.string.no_grades)
                                    } else {
                                        stringResource(
                                            R.string.grades_registered,
                                            grades.size
                                        )
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))

                    AverageBadge(
                        average = average,
                        avgBg = avgBg,
                        avgFg = avgFg
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Card(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(
                topStart = 8.dp,
                topEnd = 8.dp,
                bottomStart = 24.dp,
                bottomEnd = 24.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            if (recentGrades.isNotEmpty()) {
                val gradeCardShapes = listOf(
                    RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
                    RoundedCornerShape(8.dp),
                    RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    recentGrades.forEachIndexed { index, grade ->
                        val cardShape = gradeCardShapes[index % gradeCardShapes.size]

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = cardShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tonalElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = grade.subjectDesc ?: "Materia sconosciuta",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    grade.componentDesc
                                        ?.takeIf { it.isNotBlank() }
                                        ?.let { comp ->
                                            Text(
                                                text = comp,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                }

                                Spacer(modifier = Modifier.width(12.dp))
                                val (GradBg, GradFg) = when {
                                    grade.decimalValue == null -> Color(0xFF1565C0).copy(alpha = 0.15f) to Color(0xFF1565C0)
                                    grade.decimalValue >= 6.0 -> Color(0xFF1B5E20).copy(alpha = 0.15f) to Color(0xFF2E7D32)
                                    else -> Color(0xFFC62828).copy(alpha = 0.15f) to Color(0xFFC62828)
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = GradBg,
                                    contentColor = GradFg,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = grade.displayValue
                                                ?: grade.decimalValue?.toString()
                                                ?: "—",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotesSummaryWidget(
    notes: List<Notes>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recentNotes = remember(notes) { notes.take(2) }
    val unreadCount = remember(notes) { notes.count { it.readStatus == false } }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Note",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when {
                            notes.isEmpty() -> "Nessuna nota registrata"
                            unreadCount > 0 -> "$unreadCount non lette • ${notes.size} totali"
                            else -> "${notes.size} note registrate"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (recentNotes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    recentNotes.forEach { note ->
                        val formattedDate = note.evtDate?.let { raw ->
                            runCatching {
                                LocalDate.parse(raw, DateTimeFormatter.ISO_LOCAL_DATE)
                                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                            }.getOrDefault(raw)
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = note.evtText?.trim().orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                val meta = listOfNotNull(note.category.label, formattedDate).joinToString(" • ")
                                if (meta.isNotEmpty()) {
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun AbsencesSummaryWidget(
    events: List<AbsenceEvent>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recentEvents = remember(events) { events.take(3) }
    val unjustifiedCount = remember(events) { events.count { it.isJustified == false } }

    val absencesCount = remember(events) {
        events.count { it.toCategory() == AbsenceCategory.ABSENCE }
    }
    val latesCount = remember(events) {
        events.count { it.toCategory() == AbsenceCategory.LATE }
    }
    val earlyExitsCount = remember(events) {
        events.count { it.toCategory() == AbsenceCategory.EARLY_EXIT }
    }

    val (badgeBg, badgeFg) = when {
        events.isEmpty() ->
            MaterialTheme.colorScheme.secondaryContainer to
                    MaterialTheme.colorScheme.onSecondaryContainer

        unjustifiedCount > 0 ->
            Color(0xFFC62828).copy(alpha = 0.14f) to Color(0xFFC62828)

        else ->
            Color(0xFF1B5E20).copy(alpha = 0.14f) to Color(0xFF2E7D32)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Card(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(
                topStart = 24.dp,
                topEnd = 24.dp,
                bottomStart = 8.dp,
                bottomEnd = 8.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.EventBusy,
                                contentDescription = null,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Assenze e ritardi",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.tertiary,
                            shape = CircleShape
                        ) {
                            Text(
                                text = when {
                                    events.isEmpty() -> "Nessun evento"
                                    unjustifiedCount > 0 -> "$unjustifiedCount da giustificare"
                                    else -> "Tutto giustificato"
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Surface(
                        shape = CircleShape,
                        color = badgeBg,
                        contentColor = badgeFg,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = events.size.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Text(
                    text = "$absencesCount assenze • $latesCount ritardi • $earlyExitsCount uscite",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (recentEvents.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))

            Card(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(
                    topStart = 8.dp,
                    topEnd = 8.dp,
                    bottomStart = 24.dp,
                    bottomEnd = 24.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                val eventCardShapes = listOf(
                    RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
                    RoundedCornerShape(8.dp),
                    RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    recentEvents.forEachIndexed { index, event ->
                        val cardShape = if (recentEvents.size == 1) {
                            RoundedCornerShape(24.dp)
                        } else {
                            eventCardShapes[index.coerceAtMost(eventCardShapes.lastIndex)]
                        }

                        val formattedDate = event.evtDate?.let { raw ->
                            runCatching {
                                LocalDate.parse(raw, DateTimeFormatter.ISO_LOCAL_DATE)
                                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                            }.getOrDefault(raw)
                        } ?: "Data n/d"

                        val categoryLabel = event.toCategory().label
                        val subtitle = event.justifReasonDesc?.takeIf { it.isNotBlank() }
                            ?: event.evtValue?.takeIf { it.isNotBlank() }?.let { "Valore: $it" }
                            ?: if (event.hoursAbsence.isNotEmpty()) {
                                "Ore: ${event.hoursAbsence.joinToString(", ")}"
                            } else {
                                null
                            }

                        val justified = event.isJustified == true
                        val (statusBg, statusFg, statusText) = if (justified) {
                            Triple(
                                Color(0xFF1B5E20).copy(alpha = 0.15f),
                                Color(0xFF2E7D32),
                                "OK"
                            )
                        } else {
                            Triple(
                                Color(0xFFC62828).copy(alpha = 0.15f),
                                Color(0xFFC62828),
                                "!"
                            )
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = cardShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tonalElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "$categoryLabel • $formattedDate",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (subtitle != null) {
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Surface(
                                    shape = CircleShape,
                                    color = statusBg,
                                    contentColor = statusFg,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = statusText,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}