package com.samusprax.classeviva.ui.components

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.remote.creation.dsl.sin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.samusprax.classeviva.R
import com.samusprax.classeviva.api.AbsenceCategory
import com.samusprax.classeviva.api.AbsenceEvent
import com.samusprax.classeviva.api.Grade
import com.samusprax.classeviva.api.Notes
import com.samusprax.classeviva.api.toCategory
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.cos
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.sin

enum class SchoolWidgetType(val defaultOrder: Int) {
    GRADES_SUMMARY(defaultOrder = 0),
    BELOW_SIX_SUBJECTS(defaultOrder = 1),
    NOTES_SUMMARY(defaultOrder = 2),
    ABSENCES_SUMMARY(defaultOrder = 3),
    PRESENCE_AVERAGE(defaultOrder = 4),
    AVERAGE(defaultOrder = 5),
}

data class SchoolWidgetItem(
    val type: SchoolWidgetType,
    val isVisible: Boolean = true,
    val order: Int = type.defaultOrder
)

data class DayPresenceItem(
    val date: LocalDate,
    val label: String,
    val isPresent: Boolean,
    val dayAverage: Double?,
    val isCurrentDay: Boolean = false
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

@Composable
fun PresenceAverageWidget(
    events: List<AbsenceEvent>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    grades: List<Grade> = emptyList()
) {
    val average = remember(grades) {
        val validGrades = grades.filter {
            it.canceled != true && it.noAverage != true && it.decimalValue != null
        }
        if (validGrades.isEmpty()) {
            null
        } else {
            val totalWeight = validGrades.sumOf { grade ->
                grade.weightFactor?.takeIf { it > 0 }?.toDouble() ?: 1.0
            }
            if (totalWeight > 0.0) {
                validGrades.sumOf { grade ->
                    val value = grade.decimalValue ?: 0.0
                    val weight = grade.weightFactor?.takeIf { it > 0 }?.toDouble() ?: 1.0
                    value * weight
                } / totalWeight
            } else {
                null
            }
        }
    }
    val items = remember(events, grades, average) {
        buildLastSevenDaysPresence(
            events = events,
            grades = grades,
            fallbackAverage = average
        )
    }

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
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.EventBusy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = "Assenze & Media",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Text(
                        text = average?.let { "Ø %.2f".format(it).replace('.', ',') } ?: "Ø —",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(
                thickness = 1.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                items.forEachIndexed { index, item ->
                    PresenceColumnItem(
                        item = item,
                        fallbackAverage = average,
                        modifier = Modifier.weight(1f)
                    )
                    if (shouldInsertWeekendDivider(items, index)) {
                        WeekendBlockDivider(
                            modifier = Modifier
                                .fillMaxHeight(0.76f)
                                .padding(horizontal = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (item.isCurrentDay) FontWeight.Bold else FontWeight.Medium,
                            textDecoration = TextDecoration.Underline,
                            color = if (item.isCurrentDay) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .height(2.dp)
                                .clip(CircleShape)
                                .background(
                                    if (item.isCurrentDay) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                                    }
                                )
                        )
                    }
                    if (shouldInsertWeekendDivider(items, index)) {
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .height(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(10.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PresenceColumnItem(
    item: DayPresenceItem,
    fallbackAverage: Double?,
    modifier: Modifier = Modifier
) {
    val barColor = if (item.isCurrentDay) {
        MaterialTheme.colorScheme.inverseSurface
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val barTextColor = if (item.isCurrentDay) {
        MaterialTheme.colorScheme.inverseOnSurface
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }
    val badgeFill = if (item.isCurrentDay) {
        MaterialTheme.colorScheme.inverseSurface
    } else {
        MaterialTheme.colorScheme.surface
    }
    val checkTint = if (item.isCurrentDay) {
        MaterialTheme.colorScheme.inverseOnSurface
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val effectiveAverage = (item.dayAverage ?: fallbackAverage ?: 6.0).coerceIn(1.0, 10.0)
    val totalHeightFraction = (effectiveAverage / 10.0).toFloat().coerceIn(0.38f, 1.0f)
    val avgLabel = "%.1f".format(effectiveAverage).replace('.', ',')

    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 3.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(totalHeightFraction)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(percent = 50))
                    .background(barColor)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(top = 5.dp, bottom = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                if (item.isPresent) {
                    ScallopedStatusBadge(
                        icon = Icons.Outlined.Check,
                        fillColor = badgeFill,
                        iconTint = checkTint,
                        size = 26.dp
                    )
                } else {
                    ScallopedStatusBadge(
                        icon = Icons.Outlined.Close,
                        fillColor = if (item.isCurrentDay) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        iconTint = if (item.isCurrentDay) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                        size = 26.dp
                    )
                }

                Text(
                    text = avgLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = barTextColor,
                    maxLines = 1
                )
            }
        }
    }
}
@Composable
private fun ScallopedStatusBadge(
    icon: ImageVector,
    fillColor: Color,
    iconTint: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val lobes = 12
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val outerR = minOf(cx, cy) * 0.96f
            val innerR = outerR * 0.78f
            val path = Path()
            val steps = lobes * 2
            for (i in 0..steps) {
                val angle = (i * PI / lobes).toFloat()
                val r = if (i % 2 == 0) outerR else innerR
                val x = cx + r * cos(angle)
                val y = cy + r * sin(angle)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path = path, color = fillColor)
            drawPath(
                path = path,
                color = iconTint.copy(alpha = 0.25f),
                style = Stroke(width = 1.dp.toPx())
            )
        }
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}

private fun buildLastSevenDaysPresence(
    events: List<AbsenceEvent>,
    grades: List<Grade>,
    fallbackAverage: Double?
): List<DayPresenceItem> {
    val today = LocalDate.now()
    val absentDates = events
        .filter { it.toCategory() == AbsenceCategory.ABSENCE }
        .mapNotNull { event ->
            event.evtDate?.let { raw ->
                runCatching { LocalDate.parse(raw, DateTimeFormatter.ISO_LOCAL_DATE) }.getOrNull()
            }
        }
        .toSet()

    val datedGrades = grades.mapNotNull { grade ->
        val value = grade.decimalValue ?: return@mapNotNull null
        val date = grade.evtDate?.let { raw ->
            runCatching { LocalDate.parse(raw, DateTimeFormatter.ISO_LOCAL_DATE) }.getOrNull()
        } ?: return@mapNotNull null
        date to value
    }

    val schoolDays = generateSequence(today) { it.minusDays(1) }
        .filter { it.dayOfWeek != java.time.DayOfWeek.SUNDAY }
        .take(6)
        .toList()
        .asReversed()

    return schoolDays.map { date ->
        val isAbsent = absentDates.contains(date)
        val gradesUpToDate = datedGrades.filter { !it.first.isAfter(date) }.map { it.second }
        val dayAvg = if (gradesUpToDate.isNotEmpty()) {
            gradesUpToDate.average()
        } else {
            fallbackAverage
        }

        DayPresenceItem(
            date = date,
            label = date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()).uppercase(),
            isPresent = !isAbsent,
            dayAverage = dayAvg,
            isCurrentDay = date == today
        )
    }
}
@Composable
private fun WeekendBlockDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.width(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
        )
    }
}

private fun shouldInsertWeekendDivider(
    items: List<DayPresenceItem>,
    index: Int
): Boolean {
    if (index !in 0 until items.lastIndex) return false
    val currentDay = items[index].date.dayOfWeek
    val nextDay = items[index + 1].date.dayOfWeek
    return currentDay == java.time.DayOfWeek.SATURDAY && nextDay == java.time.DayOfWeek.MONDAY
}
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

                    //Spacer(modifier = Modifier.width(12.dp))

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

//        if (visibleItems.isNotEmpty()) {
//            Spacer(Modifier.height(4.dp))
//
//            Card(
//                onClick = onClick,
//                modifier = Modifier.fillMaxWidth(),
//                shape = RoundedCornerShape(
//                    topStart = 8.dp,
//                    topEnd = 8.dp,
//                    bottomStart = 24.dp,
//                    bottomEnd = 24.dp
//                ),
//                colors = CardDefaults.cardColors(
//                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
//                )
//            ) {
//                Column(
//                    verticalArrangement = Arrangement.spacedBy(4.dp),
//                    modifier = Modifier.padding(8.dp)
//                ) {
//                    visibleItems.forEachIndexed { index, item ->
//                        val shape = if (visibleItems.size == 1) {
//                            RoundedCornerShape(24.dp)
//                        } else {
//                            rowShapes[index.coerceAtMost(rowShapes.lastIndex)]
//                        }
//
//                        val barColor = if (item.isOnTheEdge) {
//                            MaterialTheme.colorScheme.tertiary
//                        } else {
//                            MaterialTheme.colorScheme.error
//                        }
//
//                        val progress by animateFloatAsState(
//                            targetValue = (item.average / 6.0).toFloat().coerceIn(0f, 1f),
//                            animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
//                            label = "BelowSixProgress_${item.subject}"
//                        )
//
//                        Surface(
//                            modifier = Modifier.fillMaxWidth(),
//                            shape = shape,
//                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
//                            tonalElevation = 1.dp
//                        ) {
//                            Column(
//                                modifier = Modifier
//                                    .fillMaxWidth()
//                                    .padding(horizontal = 14.dp, vertical = 12.dp),
//                                verticalArrangement = Arrangement.spacedBy(8.dp)
//                            ) {
//                                Row(
//                                    modifier = Modifier.fillMaxWidth(),
//                                    horizontalArrangement = Arrangement.SpaceBetween,
//                                    verticalAlignment = Alignment.CenterVertically
//                                ) {
//                                    Column(modifier = Modifier.weight(1f)) {
//                                        Text(
//                                            text = item.subject,
//                                            style = MaterialTheme.typography.bodyLarge,
//                                            fontWeight = FontWeight.Medium,
//                                            maxLines = 1,
//                                            overflow = TextOverflow.Ellipsis
//                                        )
//                                        Text(
//                                            text = when {
//                                                item.isOnTheEdge && item.neededForSix != null ->
//                                                    "In bilico • serve ~${"%.1f".format(item.neededForSix).replace('.', ',')}"
//                                                item.neededForSix != null ->
//                                                    "Serve ~${"%.1f".format(item.neededForSix).replace('.', ',')} per il 6"
//                                                else ->
//                                                    "Serve più di un voto per il 6"
//                                            },
//                                            style = MaterialTheme.typography.bodySmall,
//                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
//                                            maxLines = 1,
//                                            overflow = TextOverflow.Ellipsis
//                                        )
//                                    }
//
//                                    Spacer(modifier = Modifier.width(12.dp))
//
//                                    Surface(
//                                        shape = CircleShape,
//                                        color = barColor.copy(alpha = 0.16f),
//                                        contentColor = barColor
//                                    ) {
//                                        Text(
//                                            text = "%.2f".format(item.average).replace('.', ','),
//                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
//                                            style = MaterialTheme.typography.labelLarge,
//                                            fontWeight = FontWeight.Bold
//                                        )
//                                    }
//                                }
//
//                                LinearWavyProgressIndicator(
//                                    progress = { progress },
//                                    modifier = Modifier.fillMaxWidth(),
//                                    color = barColor,
//                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
//                                )
//                            }
//                        }
//                    }
//                }
//            }
//        }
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