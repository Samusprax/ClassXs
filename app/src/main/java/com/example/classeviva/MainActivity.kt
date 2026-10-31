package com.example.classeviva

import android.R
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.classeviva.ui.theme.ClassevivaTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.foundation.clickable


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ClassevivaTheme {
                HomeworkScreen()
            }
        }
    }
}
// dati dallapi di classeviva
data class Homework(
    val evtId: Int,
    val evtCode: String,
    val evtDatetimeBegin: String,
    val evtDatetimeEnd: String,
    val isFullDay: Boolean,
    val notes: String,
    val authorName: String,
    val classDesc: String,
    val subjectId: Int?,
    val subjectDesc: String?,
    val homeworkId: Int?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeworkScreen() {
    val homeworkList = listOf(
        Homework(
            evtId = 1878740,
            evtCode = "AGHW",
            evtDatetimeBegin = "2026-03-16T11:00:00+01:00",
            evtDatetimeEnd = "2026-03-16T12:00:00+01:00",
            isFullDay = false,
            notes = "interrogazione",
            authorName = "redacted teacher 1",
            classDesc = "redacted class",
            subjectId = 211511,
            subjectDesc = "chimica",
            homeworkId = null
        ),
        Homework(
            evtId = 1893972,
            evtCode = "AGHW",
            evtDatetimeBegin = "2026-03-17T08:00:00+01:00",
            evtDatetimeEnd = "2026-03-17T09:00:00+01:00",
            isFullDay = false,
            notes = "Sezioni: 354 - figura B",
            authorName = "redacted teacher 2",
            classDesc = "redacted class",
            subjectId = 211496,
            subjectDesc = "disegno",
            homeworkId = null
        ),
        Homework(
            evtId = 1878767,
            evtCode = "AGHW",
            evtDatetimeBegin = "2026-03-20T09:00:00+01:00",
            evtDatetimeEnd = "2026-03-20T10:00:00+01:00",
            isFullDay = false,
            notes = "interrogazione",
            authorName = "redacted teacher 1",
            classDesc = "redacted class",
            subjectId = 211511,
            subjectDesc = "chimica",
            homeworkId = null
        )
    )
// prime 3 scritte

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Study space", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Your homework, all in one place",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Your homework",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            items(homeworkList) { task ->
                HomeworkCard(
                    task = task,
                )
            }

            item {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

// display dei compiti
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeworkCard(task: Homework) {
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
                Text(task.notes, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    task.evtDatetimeEnd,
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
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("View details") },
                        onClick = {
                            menuExpanded = false
                            showDetails = true
                        }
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
                    DetailRow("Event code", task.evtCode)
                    DetailRow("Start", task.evtDatetimeBegin)
                    DetailRow("End", task.evtDatetimeEnd)
                    DetailRow("Full day", task.isFullDay.toString())
                    DetailRow("Notes", task.notes)
                    DetailRow("Teacher", task.authorName)
                    DetailRow("Class", task.classDesc)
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

@Preview(showBackground = true)
@Composable
fun HomeworkScreenPreview() {
    ClassevivaTheme {
        HomeworkScreen()
    }
}

