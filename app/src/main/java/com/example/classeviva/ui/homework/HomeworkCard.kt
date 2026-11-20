package com.example.classeviva.ui.homework

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classeviva.api.Agenda
import com.example.classeviva.data.Homework

// display dei compiti
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeworkCard(task: Agenda) {
    var menuExpanded by remember { mutableStateOf(false) }
    var showDetails by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.subjectDesc ?: "null",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(4.dp))
                Text(task.notes.toString(), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    task.evtDatetimeEnd.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // menu a tenda
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Text("⋮", fontSize = 24.sp)
                }

                DropdownMenu(
                    shape = RoundedCornerShape(12.dp),
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("View details") },
                        onClick = ({
                            menuExpanded = false
                            showDetails = true
                        })
                    )
                    DropdownMenuItem(
                        text = { Text("View details2") },
                        onClick = ({
                            menuExpanded = false
                            showDetails = true
                        })
                    )
                }
            }
        }
    }
    // finestra di dettagli sui dati
    if (showDetails) {
        BasicAlertDialog(
            onDismissRequest = { showDetails = false }
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .heightIn(max = 600.dp)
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
                    DetailRow("Notes", task.notes.toString())
                    DetailRow("Teacher", task.authorName.toString())
                    DetailRow("Class", task.classDesc.toString())
                    DetailRow("Subject ID", task.subjectId?.toString() ?: "null")
                    DetailRow("Subject", task.subjectDesc ?: "null")
                    DetailRow("Homework ID", task.homeworkId?.toString() ?: "null")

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
@Composable
fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}