package com.example.classeviva.ui.homework

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.classeviva.api.Agenda
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalLocale
import com.example.classeviva.data.AgendaViewModel
import kotlinx.coroutines.launch
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput





//@Composable
////box
//fun DayCircleItem(
//    day: DayItem,
//    isSelected: Boolean,
//    onClick: () -> Unit
//) {
//    Box(
//        modifier = Modifier
//            .size(54.dp)
//            .clip(CircleShape)
//            //.background(Color.Transparent)
//            .border(1.dp, Color.Black.copy(alpha = 1f), CircleShape)
//            .clickable { onClick() },
//        contentAlignment = Alignment.Center
//    ) {
//        Column(
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.Center
//        ) {
//            Text(
//                text = day.dayLetter,
//                fontSize = 11.sp,
//                fontWeight = FontWeight.Bold,
//                lineHeight = 12.sp
//            )
//            Spacer(modifier = Modifier.height(2.dp))
//            Text(
//                text = day.dayNumber,
//                fontSize = 18.sp,
//                fontWeight = FontWeight.Bold,
//                lineHeight = 20.sp
//            )
//        }
//    }
//}
@Composable
fun DayCircleItem(
    day: DayItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "dayContainerColor",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        label = "dayContentColor",
    )

    Surface(
        modifier = modifier
            .size(56.dp)
            .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = onClick,
            ),
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        border = if (isSelected) {
            null
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        },
        tonalElevation = if (isSelected) 2.dp else 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = day.dayLetter,
                style = MaterialTheme.typography.labelSmall,
            )
            Text(
                text = day.dayNumber,
                style = MaterialTheme.typography.titleMedium,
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
            .fillMaxWidth(),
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
fun Bar(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {
    val tomorrow = remember { LocalDate.now().plusDays(1) }
    val dates = remember(tomorrow) {
        (-30L..30L).map { tomorrow.plusDays(it) }
    }

    val pagerState = rememberPagerState(
        initialPage = dates.indexOf(selectedDate).coerceAtLeast(0),
        pageCount = { dates.size }
    )
    LaunchedEffect(selectedDate) {
        val page = dates.indexOf(selectedDate)
        if (page >= 0 && page != pagerState.currentPage) {
            pagerState.animateScrollToPage(page)
        }
    }


    LaunchedEffect(pagerState.currentPage) {
        onDateSelected(dates[pagerState.currentPage])
    }

    val weekdayFormat = remember { DateTimeFormatter.ofPattern("EEE", Locale.getDefault()) }
    val scope = rememberCoroutineScope()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)

    ) {
        Text(
            text = selectedDate.format(
                DateTimeFormatter.ofPattern("MMMM", LocalLocale.current.platformLocale)
            ).replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .padding(start = 24.dp)
        )
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp),
            pageSize = PageSize.Fixed(72.dp),
            contentPadding = PaddingValues(horizontal = 24.dp),
            pageSpacing = 8.dp,
            snapPosition = SnapPosition.Center
        ) { page ->
            val date = dates[page]
            val selected = page == pagerState.currentPage

            val circleSize by animateDpAsState(
                targetValue = if (selected) 64.dp else 48.dp,
                label = "dateCircleSize"
            )

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                val isTomorrow = date == tomorrow

                Surface(
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(page)
                        }
                    },
                    modifier = Modifier.size(circleSize),
                    shape = CircleShape,
                    color = when {
                        selected -> MaterialTheme.colorScheme.primaryContainer
                        isTomorrow -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.surfaceContainer
                    },
                    contentColor = when {
                        selected -> MaterialTheme.colorScheme.onPrimaryContainer
                        isTomorrow -> MaterialTheme.colorScheme.onSecondaryContainer
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = date.format(weekdayFormat).take(1).uppercase(),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = date.dayOfMonth.toString(),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }

        // Render homework for selectedDate here.
    }
}

@Composable
fun HomeworkScreen(
    viewModel: AgendaViewModel,
    agenda: List<Agenda>
) {
    var selectedDate by remember {
        mutableStateOf(LocalDate.now().plusDays(1))
    }

    val dayAgenda = viewModel.eventsForDay(selectedDate)

    var dragAmount by remember { mutableFloatStateOf(0f) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(selectedDate) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, amount ->
                        dragAmount += amount
                    },
                    onDragEnd = {
                        when {
                            dragAmount < -60f ->
                                selectedDate = selectedDate.plusDays(1)
                            dragAmount > 60f ->
                                selectedDate = selectedDate.minusDays(1)
                        }
                        dragAmount = 0f
                    },
                    onDragCancel = {
                        dragAmount = 0f
                    }
                )
            },
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Bar(
                selectedDate = selectedDate,
                onDateSelected = { selectedDate = it }
            )
        }

        item {
            Text(
                text = "Your homework",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        if (dayAgenda.isEmpty()) {
            item {
                Text(
                    text = "No homework for this day",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        } else {
            items(dayAgenda) { task ->
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    HomeworkCard(task = task)
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
