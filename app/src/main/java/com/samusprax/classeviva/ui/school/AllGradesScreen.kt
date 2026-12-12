package com.samusprax.classeviva.ui.school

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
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

@Composable
fun AllGradesScreen(
    viewModel: AgendaViewModel,
    contentPadding: PaddingValues,
) {
    val sortedGrades = remember(viewModel.grades) {
        viewModel.grades.sortedWith(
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
            .fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            top = contentPadding.calculateTopPadding() + 16.dp,
            end = 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (sortedGrades.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(180.dp)
                        .clip(MaterialTheme.shapes.extraLarge)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Book,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = stringResource(R.string.no_grades),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            itemsIndexed(
                items = sortedGrades,
                key = { _, grade -> grade.evtId ?: grade.hashCode() }
            ) { _, grade ->
                FullGradeCard(grade = grade)
            }
        }
    }
}

@Composable
private fun FullGradeCard(grade: Grade) {
    val value = grade.decimalValue
    val (badgeBg, badgeText) = when {
        value == null -> Color(0xFF1565C0).copy(alpha = 0.15f) to Color(0xFF1565C0)
        value >= 6.0 -> Color(0xFF1B5E20).copy(alpha = 0.15f) to Color(0xFF2E7D32)
        else -> Color(0xFFC62828).copy(alpha = 0.15f) to Color(0xFFC62828)
    }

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
                    text = grade.subjectDesc ?: "Materia sconosciuta",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val meta = listOfNotNull(formattedDate, grade.componentDesc).joinToString(" • ")
                if (meta.isNotEmpty()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                grade.teacherName?.let { teacher ->
                    Text(
                        text = teacher,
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
}
@Composable
fun GradesScreen(
    state: String?,
    viewModel: AgendaViewModel,
    contentPadding: PaddingValues,
) {
    when (state) {
        "Grades" -> AllGradesScreen(viewModel, contentPadding)
        "Insuff" -> BelowSixSubjectsWidgetScreen(viewModel, contentPadding)
        "Notes" -> NotesScreen(viewModel,contentPadding)
    }
}