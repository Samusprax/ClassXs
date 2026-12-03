package com.samusprax.classeviva.ui.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.samusprax.classeviva.data.AgendaViewModel
import com.samusprax.classeviva.data.loaduser
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds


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
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
//        Text(
//            text = selectedDate.format(
//                DateTimeFormatter.ofPattern("MMMM", LocalLocale.current.platformLocale)
//            ).replaceFirstChar { it.uppercase() },
//            style = MaterialTheme.typography.titleMedium,
//            modifier = Modifier
//                .padding(start = 24.dp, bottom = 8.dp)
//        )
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
    }
}
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeScreen(
    contentPadding: PaddingValues,
    viewModel: AgendaViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    val pullState = rememberPullToRefreshState()

    var selectedDate by remember {
        mutableStateOf(LocalDate.now().plusDays(1))
    }
    var dragAmount by remember { mutableFloatStateOf(0f) }

    val dayAgenda = viewModel.eventsForDay(selectedDate)

    PullToRefreshBox(
        modifier = Modifier.fillMaxSize(),
        isRefreshing = isRefreshing,
        onRefresh = {
            scope.launch {
                isRefreshing = true
                try {
                    val studentId = loaduser().toString()
                    val formatter = DateTimeFormatter.ofPattern("yyyyMMdd")
                    val today = LocalDate.now()

                    viewModel.refreshAgenda(
                        studentId = studentId,
                        dateFrom = today.minusDays(30).format(formatter),
                        dateTo = today.plusDays(30).format(formatter)
                    )
                } catch (e: Exception){

                }finally {
                    delay(400.milliseconds)
                    isRefreshing = false
                }
            }
        },
        state = pullState,
        indicator = {
            PullToRefreshDefaults.LoadingIndicator(
                state = pullState,
                isRefreshing = isRefreshing,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(
                        top = contentPadding.calculateTopPadding() + 56.dp
                    )
            )
        }

    ) {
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
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding(),
                bottom = contentPadding.calculateBottomPadding()
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Bar(
                    selectedDate = selectedDate,
                    onDateSelected = { selectedDate = it }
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

            item { Spacer(Modifier.height(6.dp)) }
        }
    }
}

//@Composable
//fun HomeworkScreen(
//    viewModel: AgendaViewModel,
//    agenda: List<Agenda>,
//    contentPadding: PaddingValues
//) {
//    var selectedDate by remember {
//        mutableStateOf(LocalDate.now().plusDays(1))
//    }
//
//    val dayAgenda = viewModel.eventsForDay(selectedDate)
//    var dragAmount by remember { mutableFloatStateOf(0f) }
//
//    LazyColumn(
//        modifier = Modifier
//            .fillMaxSize()
//            .pointerInput(selectedDate) {
//                detectHorizontalDragGestures(
//                    onHorizontalDrag = { _, amount ->
//                        dragAmount += amount
//                    },
//                    onDragEnd = {
//                        when {
//                            dragAmount < -60f ->
//                                selectedDate = selectedDate.plusDays(1)
//                            dragAmount > 60f ->
//                                selectedDate = selectedDate.minusDays(1)
//                        }
//                        dragAmount = 0f
//                    },
//                    onDragCancel = {
//                        dragAmount = 0f
//                    }
//                )
//            },
//        contentPadding = PaddingValues(
//            top = contentPadding.calculateTopPadding(),
//            bottom = contentPadding.calculateBottomPadding()
//        ),
//        verticalArrangement = Arrangement.spacedBy(16.dp)
//    ) {
//        item {
//            Bar(
//                selectedDate = selectedDate,
//                onDateSelected = { selectedDate = it }
//            )
//        }
//
//        item {
//            Text(
//                text = "Your homework",
//                style = MaterialTheme.typography.titleLarge,
//                modifier = Modifier.padding(horizontal = 20.dp)
//            )
//        }
//
//        if (dayAgenda.isEmpty()) {
//            item {
//                Text(
//                    text = "No homework for this day",
//                    modifier = Modifier.padding(horizontal = 20.dp)
//                )
//            }
//        } else {
//            items(dayAgenda) { task ->
//                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
//                    HomeworkCard(task = task)
//                }
//            }
//        }
//
//        item { Spacer(Modifier.height(10.dp)) }
//    }
//}