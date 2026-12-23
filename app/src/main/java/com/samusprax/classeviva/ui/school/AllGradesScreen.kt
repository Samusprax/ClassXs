package com.samusprax.classeviva.ui.school

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.samusprax.classeviva.R
import com.samusprax.classeviva.api.Grade
import com.samusprax.classeviva.data.AgendaViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.ui.platform.LocalConfiguration

data class SubjectAverage(
    val subjectId: Int?,
    val subjectCode: String?,
    val subjectName: String,
    val average: Double
)

private fun calculateSubjectAverages(grades: List<Grade>): List<SubjectAverage> {
    return grades
        .asSequence()
        .filter { it.canceled != true }
        .filter { it.noAverage != true }
        .filter { it.decimalValue != null }
        .groupBy { it.subjectId to it.subjectCode }
        .mapNotNull { (subjectKey, subjectGrades) ->
            val usableGrades = subjectGrades.mapNotNull { grade ->
                val value = grade.decimalValue ?: return@mapNotNull null
                val weight = grade.weightFactor
                    ?.takeIf { it > 0 }
                    ?.toDouble()
                    ?: 1.0

                value to weight
            }

            val totalWeight = usableGrades.sumOf { it.second }
            if (totalWeight == 0.0) return@mapNotNull null

            val average = usableGrades.sumOf { (value, weight) ->
                value * weight
            } / totalWeight

            val firstGrade = subjectGrades.first()

            SubjectAverage(
                subjectId = subjectKey.first,
                subjectCode = subjectKey.second,
                subjectName = firstGrade.subjectDesc
                    ?.takeIf { it.isNotBlank() }
                    ?: firstGrade.subjectCode
                    ?: "Subject",
                average = average
            )
        }
        .sortedBy { it.subjectName.lowercase() }
}
enum class AppTypeTab { ALL, AVG }
@Composable
fun AllGradesScreen(
    viewModel: AgendaViewModel,
    contentPadding: PaddingValues,
    selectedPeriod: String?
) {
    val grades = if (selectedPeriod == null) {
        viewModel.grades
    } else {
        viewModel.grades.filter { it.periodDesc == selectedPeriod }
    }
    var selectedSubject by remember {mutableStateOf<SubjectAverage?>(null)}
    var selectedTab by remember { mutableStateOf(AppTypeTab.ALL) }
    val subjects = calculateSubjectAverages(grades)
    val sortedGrades = remember(grades) {
        grades.sortedWith(
            compareByDescending<Grade> { grade ->
                grade.evtDate?.let { rawDate ->
                    runCatching {
                        LocalDate.parse(rawDate, DateTimeFormatter.ISO_LOCAL_DATE)
                    }.getOrNull()
                }
            }.thenByDescending { it.evtId }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding(),
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            TabRow(
                selectedTabIndex = if (selectedTab == AppTypeTab.ALL) 0 else 1,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clip(RoundedCornerShape(24.dp)),
            ) {
                Tab(
                    selected = selectedTab == AppTypeTab.ALL,
                    onClick = { selectedTab = AppTypeTab.ALL },
                    text = { Text(stringResource(R.string.all)) },
                )

                Tab(
                    selected = selectedTab == AppTypeTab.AVG,
                    onClick = { selectedTab = AppTypeTab.AVG },
                    text = { Text(stringResource(R.string.avg)) },
                )
            }
        }

        item {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    val direction =
                        if (targetState.ordinal > initialState.ordinal) 1 else -1

                    (
                            fadeIn(animationSpec = tween(300)) +
                                    slideInHorizontally { direction * it / 4 }
                            ).togetherWith(
                            fadeOut(animationSpec = tween(300)) +
                                    slideOutHorizontally { -direction * it / 4 }
                        )
                },
                label = "TabContent",
            ) { tab ->
                when (tab) {
                    AppTypeTab.ALL -> {
                        if (sortedGrades.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                                    .height(180.dp)
                                    .clip(MaterialTheme.shapes.extraLarge)
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Book,
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )

                                Spacer(Modifier.height(12.dp))

                                Text(
                                    text = stringResource(R.string.no_grades),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        } else {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                sortedGrades.forEach { grade ->
                                    key(grade.evtId ?: grade.hashCode()) {
                                        FullGradeCard(grade = grade)
                                    }
                                }
                            }
                        }
                    }

                    AppTypeTab.AVG -> {
                        if (subjects.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No grades available to average",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                subjects.chunked(2).forEach { rowSubjects ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        rowSubjects.forEach { subject ->
                                            SubjectAverageCard(
                                                subject = subject,
                                                modifier = Modifier.weight(1f),
                                                onClick = { selectedSubject = subject }
                                            )
                                        }

                                        if (rowSubjects.size == 1) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                            selectedSubject?.let { subject ->
                                SubjectGradesSheet(
                                    subject = subject,
                                    grades = viewModel.grades,
                                    onDismiss = { selectedSubject = null },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
private fun formatGradeDate(raw: String?): String {
    if (raw.isNullOrBlank()) return "Date unavailable"

    return runCatching {
        LocalDate.parse(raw, DateTimeFormatter.ISO_LOCAL_DATE)
            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    }.getOrDefault(raw)
}

@Composable
private fun SubjectAverageCard(
    subject: SubjectAverage,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val value: Double? = subject.average

    val (badgeBg, badgeText) = when {
        value == null ->
            Color(0xFF1565C0).copy(alpha = 0.15f) to Color(0xFF1565C0)

        value >= 6.0 ->
            Color(0xFF1B5E20).copy(alpha = 0.15f) to Color(0xFF2E7D32)

        else ->
            Color(0xFFC62828).copy(alpha = 0.15f) to Color(0xFFC62828)
    }

    val progress = ((value ?: 0.0) / 10.0)
        .toFloat()
        .coerceIn(0f, 1f)

    Card(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = subject.subjectName,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                minLines = 2
            )

            Spacer(Modifier.height(4.dp))

            Box(
                modifier = Modifier.size(88.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularWavyProgressIndicator(
                    progress = { progress },
                    wavelength = 36.dp,
                    modifier = Modifier.fillMaxSize(),
                    color = badgeText
                )

                Text(
                    text = value?.let { "%.1f".format(it) } ?: "—",
                    style = MaterialTheme.typography.titleMedium,
                    color = badgeText
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FullGradeCard(grade: Grade) {
    val value = grade.decimalValue
    val (badgeBg, badgeText) = when {
        value == null -> Color(0xFF1565C0).copy(alpha = 0.15f) to Color(0xFF1565C0)
        value >= 6.0 -> Color(0xFF1B5E20).copy(alpha = 0.15f) to Color(0xFF2E7D32)
        else -> Color(0xFFC62828).copy(alpha = 0.15f) to Color(0xFFC62828)
    }
    var showDetails by remember { mutableStateOf(false) }
    val formattedDate = remember(grade.evtDate) {
        grade.evtDate?.let { raw ->
            runCatching {
                LocalDate.parse(raw, DateTimeFormatter.ISO_LOCAL_DATE)
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            }.getOrDefault(raw)
        }
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = {showDetails = true},
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = grade.subjectDesc ?: "-",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(imageVector = Icons.Default.Today, contentDescription = "icona",
                        modifier = Modifier.size(with(LocalDensity.current) { MaterialTheme.typography.bodyMedium.fontSize.toDp() }))
                    val meta = listOfNotNull(formattedDate, grade.componentDesc).joinToString(" • ")
                    if (meta.isNotEmpty()) {
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }


                Row(modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(imageVector = Icons.Default.Person, contentDescription = "icona",
                        modifier = Modifier.size(with(LocalDensity.current) { MaterialTheme.typography.bodySmall.fontSize.toDp() }))
                    Text(
                        text = grade.teacherName.toString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                modifier = Modifier.size(52.dp),
                shape = CircleShape,
                color = badgeBg,
                contentColor = badgeText
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = grade.displayValue ?: grade.decimalValue?.toString() ?: "—",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
    if (showDetails) {
        ModalBottomSheet(
            onDismissRequest = { showDetails = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = grade.subjectDesc ?: "Materia sconosciuta",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )


                Text(
                    text = grade.decimalValue?.toString()
                        ?: grade.displayValue.toString(),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = badgeText
                )

                Surface(
                    color = MaterialTheme.colorScheme.tertiary,
                    shape = CircleShape
                ) {
                    Text(
                        text = grade.periodDesc ?: "",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onTertiary,
                        fontWeight = FontWeight.Bold
                    )

                }
                grade.notesForFamily
                    ?.takeIf { it.isNotBlank() }
                    ?.let { note ->
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectGradesSheet(
    subject: SubjectAverage,
    grades: List<Grade>,
    onDismiss: () -> Unit,
) {
    val subjectGrades = remember(subject, grades) {
        grades.filter { grade ->
            grade.subjectId == subject.subjectId &&
                    grade.subjectCode == subject.subjectCode &&
                    grade.canceled != true
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = LocalConfiguration.current.screenHeightDp.dp * 0.8f)
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = subject.subjectName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(12.dp))

            if (subjectGrades.isEmpty()) {
                Text(
                    text = "No grades for this subject",
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(subjectGrades) { grade ->
                        val value = grade.decimalValue
                        val (badgeBg, badgeText) = when {
                            value == null -> Color(0xFF1565C0).copy(alpha = 0.15f) to Color(0xFF1565C0)
                            value >= 6.0 -> Color(0xFF1B5E20).copy(alpha = 0.15f) to Color(0xFF2E7D32)
                            else -> Color(0xFFC62828).copy(alpha = 0.15f) to Color(0xFFC62828)
                        }
                        var expanded by remember(grade) { mutableStateOf(false) }
                        var hasOverflow by remember(grade) { mutableStateOf(false) }

                        val note = grade.notesForFamily
                            ?.takeIf { it.isNotBlank() }
                            ?: grade.teacherName
                                ?.takeIf { it.isNotBlank() }
                                .orEmpty()

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            onClick = {expanded = !expanded}
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = note,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = if (expanded) Int.MAX_VALUE else 2,
                                        overflow = TextOverflow.Ellipsis,
                                        onTextLayout = { result ->
                                            hasOverflow = result.hasVisualOverflow
                                        }
                                    )
                                    Text(
                                        text = formatGradeDate(grade.evtDate),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Surface(
                                    modifier = Modifier.size(52.dp),
                                    shape = CircleShape,
                                    color = badgeBg,
                                    contentColor = badgeText
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = grade.displayValue ?: grade.decimalValue?.toString() ?: "—",
                                            style = MaterialTheme.typography.titleLarge,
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
fun GradesScreen(
    state: String?,
    viewModel: AgendaViewModel,
    contentPadding: PaddingValues,
    selectedPeriod: String?
) {
    when (state) {
        "Grades" -> AllGradesScreen(viewModel, contentPadding, selectedPeriod)
        "Insuff" -> BelowSixSubjectsWidgetScreen(viewModel, contentPadding)
        "Notes" -> NotesScreen(viewModel,contentPadding)
        "Abs" -> AbsencesScreen(viewModel,contentPadding)
    }
}