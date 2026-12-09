package com.samusprax.classeviva.ui.home

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samusprax.classeviva.api.Agenda
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import com.samusprax.classeviva.R

@Composable
fun HomeworkCard(task: Agenda) {
    var notesExpanded by remember { mutableStateOf(false) }
    var showDetails by remember { mutableStateOf(false) }

    val title = task.subjectDesc
        ?.takeIf { it.isNotBlank() }
        ?: task.authorName?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.homework)

    val notes = task.notes?.toString()?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.no_notes)

    Card(
        modifier = Modifier
            .animateContentSize()
            .clip(shape = RoundedCornerShape(24.dp))
            .combinedClickable(
                onClick = { notesExpanded = !notesExpanded },
                onLongClick = { showDetails = true }
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            val timeText = formatHomeworkTime(task.evtDatetimeEnd)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (timeText.isNotBlank()) {
                    Spacer(Modifier.weight(1f))

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = notes,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (notesExpanded) Int.MAX_VALUE else 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }


    if (showDetails) {
        BasicAlertDialog(onDismissRequest = { showDetails = false }) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .heightIn(max = 600.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp)
                ) {
                    Text(
                        text = stringResource(R.string.homework_details),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(Modifier.height(16.dp))

                    DetailRow(stringResource(R.string.event_id), task.evtId.toString())
                    DetailRow(stringResource(R.string.event_code), task.evtCode.toString())
                    DetailRow(stringResource(R.string.start), task.evtDatetimeBegin.toString())
                    DetailRow(stringResource(R.string.end), task.evtDatetimeEnd.toString())
                    DetailRow(stringResource(R.string.full_day), task.isFullDay.toString())
                    DetailRow(stringResource(R.string.notes), notes)
                    DetailRow(stringResource(R.string.teacher), task.authorName ?: "—")
                    DetailRow(stringResource(R.string.class_label), task.classDesc ?: "—")
                    DetailRow(stringResource(R.string.subject_id), task.subjectId?.toString() ?: "—")
                    DetailRow(stringResource(R.string.subject), task.subjectDesc ?: "—")
                    DetailRow(stringResource(R.string.homework_id), task.homeworkId?.toString() ?: "—")

                    TextButton(
                        onClick = { showDetails = false },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(stringResource(R.string.close))
                    }
                }
            }
        }
    }
}


private fun formatHomeworkTime(value: Any?): String {
    if (value == null) return " "

    val text = value.toString()

    // Handles common ISO date-time strings, such as:
    // 2026-12-03T14:30:00 or 2026-12-03T14:30:00Z
    return runCatching {
        java.time.OffsetDateTime.parse(text)
            .toLocalTime()
            .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
    }.recoverCatching {
        java.time.LocalDateTime.parse(text)
            .toLocalTime()
            .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
    }.getOrElse {
        // If the value is already a time or uses a different format, show it unchanged.
        text
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
