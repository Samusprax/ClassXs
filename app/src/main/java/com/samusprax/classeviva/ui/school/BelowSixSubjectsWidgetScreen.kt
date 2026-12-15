package com.samusprax.classeviva.ui.school

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.CheckCircle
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.samusprax.classeviva.api.Grade
import com.samusprax.classeviva.data.AgendaViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val PositiveBg = Color(0xFF1B5E20).copy(alpha = 0.15f)
private val PositiveFg = Color(0xFF2E7D32)
private val NegativeBg = Color(0xFFC62828).copy(alpha = 0.15f)
private val NegativeFg = Color(0xFFC62828)
private val NeutralBg = Color(0xFF1565C0).copy(alpha = 0.15f)
private val NeutralFg = Color(0xFF1565C0)

private data class SubjectRecoveryDetail(
    val subject: String,
    val average: Double,
    val grades: List<Grade>,
    val neededForSix: Double?,
    val neededForSixHalf: Double?,
    val isOnTheEdge: Boolean
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BelowSixSubjectsWidgetScreen(
    viewModel: AgendaViewModel,
    contentPadding: PaddingValues
) {

    val details = remember(viewModel.grades) {
        viewModel.grades
            .filter { it.canceled != true && it.noAverage != true }
            .filter { !it.subjectDesc.isNullOrBlank() && it.decimalValue != null }
            .groupBy { it.subjectDesc!!.trim() }
            .mapNotNull { (subject, subjectGrades) ->
                val sorted = subjectGrades.sortedWith(
                    compareByDescending<Grade> { grade ->
                        grade.evtDate?.let { raw ->
                            runCatching {
                                LocalDate.parse(raw, DateTimeFormatter.ISO_LOCAL_DATE)
                            }.getOrNull()
                        }
                    }.thenByDescending { it.evtId }
                )
                val nums = sorted.mapNotNull { it.decimalValue }
                if (nums.isEmpty()) return@mapNotNull null

                val avg = nums.average()
                if (avg >= 6.0) return@mapNotNull null

                val sum = nums.sum()
                val n = nums.size

                fun neededFor(target: Double): Double? {
                    val req = target * (n + 1) - sum
                    return if (req <= 10.0) req.coerceIn(1.0, 10.0) else null
                }

                SubjectRecoveryDetail(
                    subject = subject,
                    average = avg,
                    grades = sorted,
                    neededForSix = neededFor(6.0),
                    neededForSixHalf = neededFor(5.75),
                    isOnTheEdge = avg >= 5.5
                )
            }
            .sortedBy { it.average }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding()
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "summary_header") {
            BelowSixHeader()
        }

        if (details.isEmpty()) {
            item(key = "empty_state") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = PositiveFg,
                            modifier = Modifier.size(36.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Tutto sufficiente",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Non hai materie con media inferiore a 6,00.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            items(
                items = details,
                key = { it.subject }
            ) { item ->
                SubjectRecoveryDetailCard(detail = item)
            }
        }
    }
}

@Composable
private fun BelowSixHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.TrendingDown,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(28.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SubjectRecoveryDetailCard(
    detail: SubjectRecoveryDetail
) {
    var expanded by remember(detail.subject) { mutableStateOf(false) }

    val (accentBg, accentFg) = if (detail.isOnTheEdge) {
        NeutralBg to NeutralFg
    } else {
        NegativeBg to NegativeFg
    }

    val progress by animateFloatAsState(
        targetValue = (detail.average / 6.0).toFloat().coerceIn(0f, 1f),
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "DetailProgress_${detail.subject}"
    )

    Card(
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth(),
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = detail.subject,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = CircleShape,
                            color = accentBg,
                            contentColor = accentFg
                        ) {
                            Text(
                                text = if (detail.isOnTheEdge) "In bilico" else "Sotto il 6",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Text(
                        text = "${detail.grades.size} voti registrati",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = accentBg,
                    contentColor = accentFg,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "%.2f".format(detail.average).replace('.', ','),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Icon(
                    imageVector = if (expanded) {
                        Icons.Default.ExpandLess
                    } else {
                        Icons.Default.ExpandMore
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }

            LinearWavyProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = accentFg,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoalChip(
                    label = "Per il 6,0",
                    valueText = detail.neededForSix?.let {
                        "%.1f".format(it).replace('.', ',')
                    } ?: "2+ prove",
                    modifier = Modifier.weight(1f)
                )
                GoalChip(
                    label = "Per il 5,5",
                    valueText = detail.neededForSixHalf?.let {
                        "%.1f".format(it).replace('.', ',')
                    } ?: "2+ prove",
                    modifier = Modifier.weight(1f)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    detail.grades.forEach { grade ->
                        val formattedDate = grade.evtDate?.let { raw ->
                            runCatching {
                                LocalDate.parse(raw, DateTimeFormatter.ISO_LOCAL_DATE)
                                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                            }.getOrDefault(raw)
                        }

                        val meta = listOfNotNull(
                            formattedDate,
                            grade.componentDesc?.takeIf { it.isNotBlank() },
                            grade.teacherName?.takeIf { it.isNotBlank() }
                        ).joinToString(" • ")

                        val valNum = grade.decimalValue
                        val (gradeBg, gradeFg) = when {
                            valNum == null -> NeutralBg to NeutralFg
                            valNum >= 6.0 -> PositiveBg to PositiveFg
                            else -> NegativeBg to NegativeFg
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (meta.isNotEmpty()) {
                                        Text(
                                            text = meta,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    grade.notesForFamily?.takeIf { it.isNotBlank() }?.let { note ->
                                        Text(
                                            text = note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Surface(
                                    shape = CircleShape,
                                    color = gradeBg,
                                    contentColor = gradeFg,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = grade.displayValue?.takeIf { it.isNotBlank() }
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
private fun GoalChip(
    label: String,
    valueText: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}