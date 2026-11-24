package com.example.classeviva.ui.homework

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.classeviva.api.Agenda
import com.example.classeviva.api.AgendaResponse
import com.example.classeviva.data.homeworkList
import androidx.compose.foundation.layout.WindowInsets

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeworkScreen(agenda: List<Agenda>) {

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
                },
                windowInsets = WindowInsets(0.dp)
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

            items(agenda) { task ->
                HomeworkCard(
                    task = task
                )
            }
            item {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}