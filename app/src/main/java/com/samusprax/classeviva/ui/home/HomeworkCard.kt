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
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.width


// display dei compiti
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun HomeworkCard(task: Agenda) {
//    var menuExpanded by remember { mutableStateOf(false) }
//    var showDetails by remember { mutableStateOf(false) }
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(24.dp),
//        colors = CardDefaults.cardColors(
//            containerColor = MaterialTheme.colorScheme.surfaceContainer
//        )
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Column(modifier = Modifier.weight(1f)) {
//                Text(
//                    text = task.subjectDesc ?: "null",
//                    style = MaterialTheme.typography.labelLarge,
//                    color = MaterialTheme.colorScheme.primary
//                )
//                Spacer(Modifier.height(4.dp))
//                Text(task.notes.toString(), style = MaterialTheme.typography.titleMedium)
//                Spacer(Modifier.height(4.dp))
//                Text(
//                    task.evtDatetimeEnd.toString(),
//                    style = MaterialTheme.typography.bodyMedium,
//                    color = MaterialTheme.colorScheme.onSurfaceVariant
//                )
//            }
//            // menu a tenda
//            Box {
//                IconButton(onClick = { menuExpanded = true }) {
//                    Text("⋮", fontSize = 24.sp)
//                }
//
//                DropdownMenu(
//                    shape = RoundedCornerShape(12.dp),
//                    expanded = menuExpanded,
//                    onDismissRequest = { menuExpanded = false },
//                ) {
//                    DropdownMenuItem(
//                        text = { Text("View details") },
//                        onClick = ({
//                            menuExpanded = false
//                            showDetails = true
//                        })
//                    )
//                    DropdownMenuItem(
//                        text = { Text("View details2") },
//                        onClick = ({
//                            menuExpanded = false
//                            showDetails = true
//                        })
//                    )
//                }
//            }
//        }
//    }
//    // finestra di dettagli sui dati
//    if (showDetails) {
//        BasicAlertDialog(
//            onDismissRequest = { showDetails = false }
//        ) {
//            Surface(
//                shape = RoundedCornerShape(28.dp),
//                color = MaterialTheme.colorScheme.surface,
//                tonalElevation = 6.dp
//            ) {
//                Column(
//                    modifier = Modifier
//                        .widthIn(max = 420.dp)
//                        .heightIn(max = 600.dp)
//                        .verticalScroll(rememberScrollState())
//                        .padding(24.dp)
//                ) {
//                    Text(
//                        "Homework details",
//                        style = MaterialTheme.typography.headlineSmall
//                    )
//                    Spacer(Modifier.height(16.dp))
//
//                    DetailRow("Event ID", task.evtId.toString())
//                    DetailRow("Event code", task.evtCode.toString())
//                    DetailRow("Start", task.evtDatetimeBegin.toString())
//                    DetailRow("End", task.evtDatetimeEnd.toString())
//                    DetailRow("Full day", task.isFullDay.toString())
//                    DetailRow("Notes", task.notes.toString())
//                    DetailRow("Teacher", task.authorName.toString())
//                    DetailRow("Class", task.classDesc.toString())
//                    DetailRow("Subject ID", task.subjectId?.toString() ?: "null")
//                    DetailRow("Subject", task.subjectDesc ?: "null")
//                    DetailRow("Homework ID", task.homeworkId?.toString() ?: "null")
//
//                    TextButton(
//                        onClick = { showDetails = false },
//                        modifier = Modifier.align(Alignment.End)
//                    ) {
//                        Text("Close")
//                    }
//                }
//            }
//        }
//    }
//}
//@Composable
//fun DetailRow(label: String, value: String) {
//    Column(modifier = Modifier.padding(vertical = 6.dp)) {
//        Text(label, style = MaterialTheme.typography.labelMedium)
//        Text(value, style = MaterialTheme.typography.bodyMedium)
//    }
//}
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeworkCard(task: Agenda) {
    var notesExpanded by remember { mutableStateOf(false) }
    var showDetails by remember { mutableStateOf(false) }

    val title = task.subjectDesc
        ?.takeIf { it.isNotBlank() }
        ?: task.authorName?.takeIf { it.isNotBlank() }
        ?: "Homework"

    val notes = task.notes?.toString()?.takeIf { it.isNotBlank() }
        ?: "No notes"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .combinedClickable(
                onClick = { notesExpanded = !notesExpanded },
                onLongClick = { showDetails = true }
            ),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.width(12.dp))

                Text(
                    text = formatHomeworkTime(task.evtDatetimeEnd),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = notes,
                style = MaterialTheme.typography.bodyLarge,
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
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp)
                ) {
                    Text(
                        "Homework details",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(Modifier.height(16.dp))

                    DetailRow("Event ID", task.evtId.toString())
                    DetailRow("Event code", task.evtCode.toString())
                    DetailRow("Start", task.evtDatetimeBegin.toString())
                    DetailRow("End", task.evtDatetimeEnd.toString())
                    DetailRow("Full day", task.isFullDay.toString())
                    DetailRow("Notes", notes)
                    DetailRow("Teacher", task.authorName?.toString() ?: "—")
                    DetailRow("Class", task.classDesc?.toString() ?: "—")
                    DetailRow("Subject ID", task.subjectId?.toString() ?: "—")
                    DetailRow("Subject", task.subjectDesc ?: "—")
                    DetailRow("Homework ID", task.homeworkId?.toString() ?: "—")

                    TextButton(
                        onClick = { showDetails = false },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Close")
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
