package com.example.classeviva.ui.homework

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classeviva.api.Agenda
import android.R.attr.progress
import android.R.id.progress
import androidx.compose.material3.MaterialShapes.Companion.Pill
import androidx.compose.ui.graphics.Shape
import androidx.compose.material3.MaterialShapes.Companion.Square


@Composable
//box
fun DayCircleItem(
    day: DayItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(Pill.toShape())
            .background(Color.LightGray)
            //.border(1.dp, Color.Black.copy(alpha = 1f), Pill)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = day.dayLetter,
                color = Color.Black,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 12.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = day.dayNumber,
                color = Color.Black,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp
            )
        }
    }
}

data class DayItem(
    val id: Int,
    val dayLetter: String,
    val dayNumber: String
)



//disposizione giorni, scorrimento e remember giorno selezionato
@Composable
fun ClasseVivaCalendarStrip(
    days: List<DayItem>,
    initialSelectedId: Int = 24
) {
    var selectedDayId by remember { mutableIntStateOf(initialSelectedId) }

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(
            items = days,
            key = { it.id }
        ) { day ->
            DayCircleItem(
                day = day,
                isSelected = day.id == selectedDayId,
                onClick = { selectedDayId = day.id }
            )
        }
    }
}

@Composable
fun HomeworkScreen(agenda: List<Agenda>) {
    val sampleDays = listOf(
        DayItem(21, "M", "21"),
        DayItem(22, "M", "22"),
        DayItem(23, "G", "23"),
        DayItem(24, "V", "24"),
        DayItem(25, "S", "25"),
        DayItem(26, "D", "26"),
        DayItem(27, "L", "27")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Box(
                        modifier = Modifier
                            .width(190.dp)
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.LightGray),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = "Your homework",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(start = 16.dp)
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
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ClasseVivaCalendarStrip(days = sampleDays, initialSelectedId = 24)
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.LightGray),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Your homework",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            items(agenda) { task ->
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    HomeworkCard(task = task)
                }
            }

            item {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}