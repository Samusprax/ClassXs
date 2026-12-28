package com.samusprax.classeviva.ui.components

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samusprax.classeviva.R
import com.samusprax.classeviva.api.AbsenceCategory
import com.samusprax.classeviva.api.AbsenceEvent
import com.samusprax.classeviva.api.Grade
import com.samusprax.classeviva.api.Notes
import com.samusprax.classeviva.api.notes
import com.samusprax.classeviva.api.toCategory
import com.samusprax.classeviva.data.AgendaViewModel
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

enum class SchoolWidgetType(val defaultOrder: Int) {
    GRADES_SUMMARY(defaultOrder = 0),
    BELOW_SIX_SUBJECTS(defaultOrder = 1),
    NOTES_SUMMARY(defaultOrder = 2),
    ABSENCES_SUMMARY(defaultOrder = 3),
    AVERAGE(defaultOrder = 4),
    NEXT_TEST(defaultOrder = 5)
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

        val missing = SchoolWidgetType.entries
            .filter { type -> saved.none { it.type == type } }
            .mapIndexed { i, type -> SchoolWidgetItem(type, isVisible = false, order = saved.size + i) }

        return saved + missing
    }

    private fun defaultList() = SchoolWidgetType.entries
        .sortedBy { it.defaultOrder }
        .mapIndexed { i, type -> SchoolWidgetItem(type, isVisible = false, order = i) }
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
    var currentPeriod by remember(grades) {
        mutableStateOf(
            grades
                .filter { !it.periodDesc.isNullOrBlank() }
                .maxByOrNull { it.periodPos ?: Int.MIN_VALUE }
                ?.periodDesc
        )
    }
    val grades = remember(grades, currentPeriod) {
        if (currentPeriod == null) grades
        else grades.filter { it.periodDesc == currentPeriod }
    }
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
                bottomStart = 24.dp,
                bottomEnd = 24.dp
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
                                    belowSixList.isEmpty() -> stringResource(R.string.no_insuff)
                                    edgeCount > 0 -> stringResource(R.string.insuff2, edgeCount)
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
    }
}
@Composable
fun GradesSummaryWidget(
    grades: List<Grade>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recentGrades = remember(grades) { grades.take(2) }
    val periods = grades
        .mapNotNull { it.periodDesc?.takeIf(String::isNotBlank) }
        .distinct()
    var selectedPeriod by remember(grades) {
        mutableStateOf(
            grades
                .filter { !it.periodDesc.isNullOrBlank() }
                .maxByOrNull { it.periodPos ?: Int.MIN_VALUE }
                ?.periodDesc
        )
    }
    Column(modifier = modifier.fillMaxWidth()) {
        val periodOptions: List<String?> = listOf(null) + periods
        val selectedIndex = periodOptions.indexOf(selectedPeriod).coerceAtLeast(0)

        var swipeDirection by remember { mutableIntStateOf(1) }
        var dragDistance by remember { mutableFloatStateOf(0f) }
        var showSwipeIndicator by remember { mutableStateOf(false) }
        var indicatorVersion by remember { mutableIntStateOf(0) }

        LaunchedEffect(indicatorVersion) {
            if (showSwipeIndicator) {
                delay(1000)
                showSwipeIndicator = false
            }
        }
        Card(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(periodOptions, selectedIndex) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, amount ->
                            change.consume()
                            dragDistance += amount
                        },
                        onDragEnd = {
                            val nextIndex = when {
                                dragDistance < -60f ->
                                    (selectedIndex + 1).coerceAtMost(periodOptions.lastIndex)
                                dragDistance > 60f ->
                                    (selectedIndex - 1).coerceAtLeast(0)
                                else -> selectedIndex
                            }

                            if (nextIndex != selectedIndex) {
                                swipeDirection = if (nextIndex > selectedIndex) 1 else -1
                                selectedPeriod = periodOptions[nextIndex]
                                showSwipeIndicator = true
                                indicatorVersion++
                            }

                            dragDistance = 0f
                        },
                        onDragCancel = { dragDistance = 0f }
                    )
                },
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
            Box {
                AnimatedContent(
                    targetState = selectedPeriod,
                    label = "grades period",
                    transitionSpec = {
                        if (swipeDirection > 0) {
                            (slideInHorizontally { it } + fadeIn()) togetherWith
                                    (slideOutHorizontally { -it } + fadeOut())
                        } else {
                            (slideInHorizontally { -it } + fadeIn()) togetherWith
                                    (slideOutHorizontally { it } + fadeOut())
                        }
                    }
                ) { period ->
                    val gradesForPeriod = remember(grades, period) {
                        if (period == null) grades
                        else grades.filter { it.periodDesc == period }
                    }

                    val averageForPeriod = remember(gradesForPeriod) {
                        val validGrades = gradesForPeriod.filter {
                            it.canceled != true &&
                                    it.noAverage != true &&
                                    it.decimalValue != null
                        }

                        if (validGrades.isEmpty()) {
                            null
                        } else {
                            val totalWeight = validGrades.sumOf {
                                it.weightFactor?.takeIf { weight -> weight > 0 }?.toDouble() ?: 1.0
                            }

                            validGrades.sumOf {
                                (it.decimalValue ?: 0.0) *
                                        (it.weightFactor?.takeIf { weight -> weight > 0 }?.toDouble() ?: 1.0)
                            } / totalWeight
                        }
                    }
                    val (avgBg, avgFg) = when {
                        averageForPeriod == null ->
                            MaterialTheme.colorScheme.secondaryContainer to
                                    MaterialTheme.colorScheme.onSecondaryContainer

                        averageForPeriod >= 6.0 ->
                            Color(0xFF1B5E20).copy(alpha = 0.14f) to Color(0xFF2E7D32)

                        else ->
                            Color(0xFFC62828).copy(alpha = 0.14f) to Color(0xFFC62828)
                    }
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
                                average = averageForPeriod,
                                avgBg = avgBg,
                                avgFg = avgFg
                            )
                        }
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = showSwipeIndicator,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest
                    ) {
                        Text(
                            text = selectedPeriod ?: stringResource(R.string.all),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = showSwipeIndicator,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        periodOptions.forEachIndexed { index, _ ->
                            Box(
                                Modifier
                                    .size(if (index == selectedIndex) 8.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (index == selectedIndex) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        }
                                    )
                            )
                        }
                    }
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
                        text = stringResource(R.string.notes),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when {
                            notes.isEmpty() -> stringResource(R.string.no_notes_regist)
                            unreadCount > 0 -> stringResource(
                                R.string.notes_unread,
                                unreadCount,
                                notes.size
                            )
                            else -> stringResource(R.string.notes_regist, notes.size)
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
    val recentEvents = remember(events) { events.filter{it.isJustified == false} }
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
            shape = if (recentEvents.isEmpty()) {
                RoundedCornerShape(24.dp)
            } else {
                RoundedCornerShape(
                    topStart = 24.dp,
                    topEnd = 24.dp,
                    bottomStart = 8.dp,
                    bottomEnd = 8.dp
                )
            },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.absences),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Surface(
                                color = MaterialTheme.colorScheme.tertiary,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = when {
                                        events.isEmpty() ->
                                            stringResource(R.string.no_events)

                                        unjustifiedCount > 0 ->
                                            stringResource(
                                                R.string.events_to_justify,
                                                unjustifiedCount
                                            )

                                        else ->
                                            stringResource(R.string.all_events_justified)
                                    },
                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 2.dp
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Text(
                        text = stringResource(
                            R.string.attendance_summary,
                            absencesCount,
                            latesCount,
                            earlyExitsCount
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = CircleShape,
                    color = badgeBg,
                    contentColor = badgeFg
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = events.size.toString(),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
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
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    recentEvents.forEachIndexed { _, event ->
                        val formattedDate = event.evtDate?.let { raw ->
                            runCatching {
                                LocalDate.parse(raw, DateTimeFormatter.ISO_LOCAL_DATE)
                                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                            }.getOrDefault(raw)
                        } ?: "Data n/d"

                        val categoryLabel = stringResource(event.toCategory().labelRes)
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
                            shape = RoundedCornerShape(24.dp),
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
@Composable
fun AverageWidget(
    grades: List<Grade>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val periods = grades
        .mapNotNull { it.periodDesc?.takeIf(String::isNotBlank) }
        .distinct()
    var selectedPeriod by remember(grades) {
        mutableStateOf(
            grades
                .filter { !it.periodDesc.isNullOrBlank() }
                .maxByOrNull { it.periodPos ?: Int.MIN_VALUE }
                ?.periodDesc
        )
    }
        val periodOptions: List<String?> = listOf(null) + periods
        val selectedIndex = periodOptions.indexOf(selectedPeriod).coerceAtLeast(0)

        var swipeDirection by remember { mutableIntStateOf(1) }
        var dragDistance by remember { mutableFloatStateOf(0f) }
        var showSwipeIndicator by remember { mutableStateOf(false) }
        var indicatorVersion by remember { mutableIntStateOf(0) }

        LaunchedEffect(indicatorVersion) {
            if (showSwipeIndicator) {
                delay(1000)
                showSwipeIndicator = false
            }
        }
        Card(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(periodOptions, selectedIndex) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, amount ->
                            change.consume()
                            dragDistance += amount
                        },
                        onDragEnd = {
                            val nextIndex = when {
                                dragDistance < -60f ->
                                    (selectedIndex + 1).coerceAtMost(periodOptions.lastIndex)

                                dragDistance > 60f ->
                                    (selectedIndex - 1).coerceAtLeast(0)

                                else -> selectedIndex
                            }

                            if (nextIndex != selectedIndex) {
                                swipeDirection = if (nextIndex > selectedIndex) 1 else -1
                                selectedPeriod = periodOptions[nextIndex]
                                showSwipeIndicator = true
                                indicatorVersion++
                            }

                            dragDistance = 0f
                        },
                        onDragCancel = { dragDistance = 0f }
                    )
                },
            shape = RoundedCornerShape(
                topStart = 24.dp,
                topEnd = 24.dp,
                bottomStart = 24.dp,
                bottomEnd = 24.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent
            )
        ) {
            Box(modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)) {
                AnimatedContent(
                    targetState = selectedPeriod,
                    label = "grades period",
                    transitionSpec = {
                        if (swipeDirection > 0) {
                            (slideInHorizontally { it } + fadeIn()) togetherWith
                                    (slideOutHorizontally { -it } + fadeOut())
                        } else {
                            (slideInHorizontally { -it } + fadeIn()) togetherWith
                                    (slideOutHorizontally { it } + fadeOut())
                        }
                    }
                ) { period ->
                    val gradesForPeriod = remember(grades, period) {
                        if (period == null) grades
                        else grades.filter { it.periodDesc == period }
                    }

                    val averageForPeriod = remember(gradesForPeriod) {
                        val validGrades = gradesForPeriod.filter {
                            it.canceled != true &&
                                    it.noAverage != true &&
                                    it.decimalValue != null
                        }

                        if (validGrades.isEmpty()) {
                            null
                        } else {
                            val totalWeight = validGrades.sumOf {
                                it.weightFactor?.takeIf { weight -> weight > 0 }?.toDouble() ?: 1.0
                            }

                            validGrades.sumOf {
                                (it.decimalValue ?: 0.0) *
                                        (it.weightFactor?.takeIf { weight -> weight > 0 }
                                            ?.toDouble() ?: 1.0)
                            } / totalWeight
                        }
                    }
                    val (avgBg, avgFg) = when {
                        averageForPeriod == null ->
                            MaterialTheme.colorScheme.secondaryContainer to
                                    MaterialTheme.colorScheme.onSecondaryContainer

                        averageForPeriod >= 6.0 ->
                            Color(0xFF1B5E20).copy(alpha = 0.14f) to Color(0xFF2E7D32)

                        else ->
                            Color(0xFFC62828).copy(alpha = 0.14f) to Color(0xFFC62828)
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        AverageBadge(
                            average = averageForPeriod,
                            avgBg = avgBg,
                            avgFg = avgFg,
                            size = Modifier.size(128.dp)
                        )
                    }
                }
                Box(modifier = Modifier
                    .align(Alignment.TopCenter)) {
                    Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondary
                ) {
                    Text(
                        text = selectedPeriod ?: stringResource(R.string.all),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium
                    )
                }}

                androidx.compose.animation.AnimatedVisibility(
                    visible = showSwipeIndicator,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        periodOptions.forEachIndexed { index, _ ->
                            Box(
                                Modifier
                                    .size(if (index == selectedIndex) 8.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (index == selectedIndex) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }
}

@Composable
fun NextTestWidget(
    onClick: (LocalDate) -> Unit,
    viewModel: AgendaViewModel,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val agenda = viewModel.agenda

    val upcomingTests = remember(agenda, today) {
        agenda
            .filter { it.isTest == true }
            .mapNotNull { event ->
                val date = event.evtDatetimeBegin
                    ?.let { value ->
                        runCatching {
                            Instant.parse(value)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                        }.getOrNull()
                    }

                date
                    ?.takeIf { !it.isBefore(today) }
                    ?.let { event to it }
            }
            .sortedBy { it.second }
    }

    var selectedIndex by remember(upcomingTests) {
        mutableIntStateOf(0)
    }
    var swipeDirection by remember { mutableIntStateOf(1) }
    var dragDistance by remember { mutableFloatStateOf(0f) }
    var showSwipeIndicator by remember { mutableStateOf(false) }
    var indicatorVersion by remember { mutableIntStateOf(0) }
    var notesExpanded by remember { mutableStateOf(false) }
    val selectedTest = upcomingTests.getOrNull(selectedIndex)

    LaunchedEffect(indicatorVersion) {
        if (showSwipeIndicator) {
            delay(1_000)
            showSwipeIndicator = false
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onLongClick = { selectedTest?.second?.let(onClick) },
                onClick = { notesExpanded = !notesExpanded },
            )
            .pointerInput(upcomingTests, selectedIndex) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, amount ->
                        change.consume()
                        dragDistance += amount
                    },
                    onDragEnd = {
                        val nextIndex = when {
                            dragDistance < -60f ->
                                (selectedIndex + 1).coerceAtMost(upcomingTests.lastIndex)

                            dragDistance > 60f ->
                                (selectedIndex - 1).coerceAtLeast(0)

                            else -> selectedIndex
                        }

                        if (nextIndex != selectedIndex) {
                            swipeDirection =
                                if (nextIndex > selectedIndex) 1 else -1
                            selectedIndex = nextIndex
                            showSwipeIndicator = true
                            indicatorVersion++
                        }

                        dragDistance = 0f
                    },
                    onDragCancel = {
                        dragDistance = 0f
                    }
                )
            },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        if (selectedTest == null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Event,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.next_test),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.no_test),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF1B5E20).copy(alpha = 0.14f),
                        contentColor = Color(0xFF2E7D32)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Complete",
                            modifier = Modifier.padding(6.dp).size(32.dp)
                        )
                    }
                }
            }
        } else {
            Box {
                AnimatedContent(
                    targetState = selectedTest,
                    label = "upcoming test",
                    transitionSpec = {
                        if (swipeDirection > 0) {
                            (slideInHorizontally { it } + fadeIn()) togetherWith
                                    (slideOutHorizontally { -it } + fadeOut())
                        } else {
                            (slideInHorizontally { -it } + fadeIn()) togetherWith
                                    (slideOutHorizontally { it } + fadeOut())
                        }
                    }
                ) { test ->
                    val (testEvent, date) = test
                    val daysUntilTest = ChronoUnit.DAYS.between(today, date).toInt()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 16.dp,
                                top = 16.dp,
                                end = 16.dp,
                                bottom = 16.dp
                            ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                modifier = Modifier.size(56.dp),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Event,
                                        contentDescription = null,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.next_test),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(Modifier.width(8.dp))

                            Surface(
                                shape = CircleShape,
                                color = if (daysUntilTest < 7) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                },
                                contentColor = if (daysUntilTest < 7) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                }
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.day_left,
                                        daysUntilTest
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }


                        Text(
                            text = testEvent.subjectDesc
                                ?: testEvent.authorName
                                ?: "Test",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        testEvent.notes
                            ?.takeIf { it.isNotBlank() }
                            ?.let { notes ->
                                Text(
                                    text = notes,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = if (notesExpanded) Int.MAX_VALUE else 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = showSwipeIndicator && upcomingTests.size > 1,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            upcomingTests.forEachIndexed { index, _ ->
                                Box(
                                    modifier = Modifier
                                        .size(if (index == selectedIndex) 8.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (index == selectedIndex) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            }
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}