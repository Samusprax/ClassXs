package com.samusprax.classeviva.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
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
import com.samusprax.classeviva.R
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material3.*
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.distinctUntilChanged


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

    LaunchedEffect(pagerState, dates) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                onDateSelected(dates[page])
            }
    }

    val configuration = LocalConfiguration.current
    val locale = remember(configuration) {
        configuration.locales[0] ?: Locale.getDefault()
    }
    val weekdayFormat = remember(locale) {
        DateTimeFormatter.ofPattern("EEE", locale)
    }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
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
    viewModel: AgendaViewModel,
    selectedDate: LocalDate,
    onSelectedDateChange: (LocalDate) -> Unit
) {
    val scope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    val pullState = rememberPullToRefreshState()
    var dragAmount by remember { mutableFloatStateOf(0f) }
    var refreshComplete by remember { mutableStateOf(false) }

    PullToRefreshBox(
        modifier = Modifier.fillMaxSize(),
        isRefreshing = isRefreshing,
        onRefresh = {
            scope.launch {
                isRefreshing = true
                refreshComplete = false
                try {
                    val formatter = DateTimeFormatter.ofPattern("yyyyMMdd")
                    val today = LocalDate.now()

                    viewModel.refreshAgenda(
                        dateFrom = today.minusDays(30).format(formatter),
                        dateTo = today.plusDays(30).format(formatter)
                    )
                    delay(400.milliseconds)
                    refreshComplete  = true
                } catch (e: Exception){

                }finally {
                    isRefreshing = false
                    delay(400.milliseconds)
                    refreshComplete = false
                }
            }
        },
        state = pullState,
        indicator = {
            val scale by animateFloatAsState(
                targetValue = if (isRefreshing || refreshComplete) {
                    1f
                } else {
                    pullState.distanceFraction.coerceIn(0f, 1f)
                },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                label = "LoadingIndicatorScale"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = contentPadding.calculateTopPadding() + 100.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            alpha = scale.coerceIn(0f, 1f)
                        },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AnimatedContent(
                            targetState = refreshComplete,
                            label = "RefreshIndicatorIcon"
                        ) { isComplete ->
                            if (isComplete) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "Refresh complete",
                                    modifier = Modifier.size(24.dp)
                                )
                            } else {
                                LoadingIndicator()
                            }
                        }
                    }
                }
            }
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
                                    onSelectedDateChange(selectedDate.plusDays(1))
                                dragAmount > 60f ->
                                    onSelectedDateChange(selectedDate.minusDays(1))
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
                    onDateSelected = onSelectedDateChange
                )
            }

            item {
                AnimatedContent(
                    targetState = selectedDate,
                    transitionSpec = {
                        val movingForward = targetState > initialState

                        if (movingForward) {
                            (slideInHorizontally(
                                initialOffsetX = { it / 3 },
                                animationSpec = tween(250)
                            ) + fadeIn()) togetherWith
                                    (slideOutHorizontally(
                                        targetOffsetX = { -it / 3 },
                                        animationSpec = tween(250)
                                    ) + fadeOut())
                        } else {
                            (slideInHorizontally(
                                initialOffsetX = { -it / 3 },
                                animationSpec = tween(250)
                            ) + fadeIn()) togetherWith
                                    (slideOutHorizontally(
                                        targetOffsetX = { it / 3 },
                                        animationSpec = tween(250)
                                    ) + fadeOut())
                        }
                    },
                    label = "homework-for-selected-day"
                ) { date ->
                    val tasks = viewModel.eventsForDay(date)

                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (tasks.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                                    .height(180.dp)
                                    .clip(MaterialTheme.shapes.extraLarge)
                                    //.background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.EventAvailable,
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )

                                Spacer(Modifier.height(12.dp))

                                Text(
                                    text = stringResource(R.string.no_homework_for_this_day),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            tasks.forEach { task ->
                                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                                    HomeworkCard(task = task)
                                }
                            }
                        }
//                        Box(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .padding(horizontal = 20.dp)
//                                .height(180.dp)
//                                .clip(MaterialTheme.shapes.extraLarge)
//                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
//                            contentAlignment = Alignment.Center
//                        ) {
//                            Text(
//                                text = "work in progress widgets",
//                                modifier = Modifier.padding(24.dp),
//                                style = MaterialTheme.typography.titleMedium,
//                                color = MaterialTheme.colorScheme.onSurfaceVariant,
//                                textAlign = TextAlign.Center
//                            )
//                        }
                    }
                }
            }


            item { Spacer(Modifier.height(6000.dp)) }
        }
    }
}
