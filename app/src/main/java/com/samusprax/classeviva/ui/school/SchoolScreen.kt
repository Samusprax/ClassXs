package com.samusprax.classeviva.ui.school

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.samusprax.classeviva.R
import com.samusprax.classeviva.api.Grade
import com.samusprax.classeviva.api.grades
import com.samusprax.classeviva.data.AgendaViewModel
import com.samusprax.classeviva.ui.components.AddWidgetsBottomSheet
import com.samusprax.classeviva.ui.components.BelowSixSubjectsWidget
import com.samusprax.classeviva.ui.components.GradesSummaryWidget
import com.samusprax.classeviva.ui.components.SchoolDashboardController
import com.samusprax.classeviva.ui.components.SchoolWidgetType
import com.samusprax.classeviva.ui.navigation.navItems
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.time.Duration.Companion.milliseconds

fun Modifier.swipeBetweenScreens(
    currentRoute: String,
    routes: List<String>,
    navController: NavController
): Modifier = pointerInput(currentRoute, routes) {
    var dragAmount = 0f

    detectHorizontalDragGestures(
        onHorizontalDrag = { change, amount ->
            dragAmount += amount
            change.consume()
        },
        onDragEnd = {
            val currentIndex = routes.indexOf(currentRoute)

            val targetIndex = when {
                currentIndex < 0 -> currentIndex
                dragAmount < -80f && currentIndex < routes.lastIndex ->
                    currentIndex + 1
                dragAmount > 80f && currentIndex > 0 ->
                    currentIndex - 1
                else -> currentIndex
            }

            dragAmount = 0f

            if (targetIndex >= 0 && targetIndex != currentIndex) {
                navController.navigate(routes[targetIndex]) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        },
        onDragCancel = {
            dragAmount = 0f
        }
    )
}

val routes = navItems.map { it.route }

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SchoolScreen(
    contentPadding: PaddingValues,
    navController: NavController,
    viewModel: AgendaViewModel,
    isEditMode: Boolean
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "school"
    val scope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    var refreshComplete by remember { mutableStateOf(false) }
    val pullState = rememberPullToRefreshState()
    val onOpenAllGrades = { navController.navigate("grades/Grades") }
    val onOpenBelowSix = { navController.navigate("grades/Insuff") }

    val sortedGrades = remember(viewModel.grades) {
        viewModel.grades.sortedWith(
            compareByDescending<Grade> { grade ->
                grade.evtDate?.let { rawDate ->
                    runCatching {
                        LocalDate.parse(rawDate, DateTimeFormatter.ISO_LOCAL_DATE)
                    }.getOrNull()
                }
            }.thenByDescending { it.evtId }
        )
    }

    val average = remember(sortedGrades) {
        val nums = sortedGrades.mapNotNull { it.decimalValue }
        if (nums.isNotEmpty()) nums.average() else null
    }

    PullToRefreshBox(
        modifier = Modifier
            .fillMaxSize()
            .swipeBetweenScreens(
                currentRoute = currentRoute,
                routes = routes,
                navController = navController
            ),
        isRefreshing = isRefreshing,
        onRefresh = {
            scope.launch {
                isRefreshing = true
                try {
                    viewModel.refreshGrades()
                    delay(400.milliseconds)
                    refreshComplete = true
                } catch (_: Exception) {
                } finally {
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
                    .padding(top = contentPadding.calculateTopPadding() + 16.dp),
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
        val context = LocalContext.current
        val dashboardController = remember {
            SchoolDashboardController(context.applicationContext)
        }
        val visibleWidgets = dashboardController.widgets.filter { it.isVisible }
        Box() {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = contentPadding.calculateTopPadding() + 16.dp,
                    end = 16.dp,
                    bottom = contentPadding.calculateBottomPadding() + 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    count = visibleWidgets.size,
                    key = { index -> visibleWidgets[index].type.name }
                ) { index ->
                    val widgetConfig = visibleWidgets[index]

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                    ) {
                        RenderSchoolWidget(
                            type = widgetConfig.type,
                            sortedGrades = sortedGrades,
                            average = average,
                            onOpenAllGrades = onOpenAllGrades,
                            onOpenBelowSix = onOpenBelowSix
                        )

                        AnimatedVisibility(
                            visible = isEditMode,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .zIndex(1f),
                            enter = fadeIn() + scaleIn() + slideInVertically { -it / 2 },
                            exit = fadeOut() + scaleOut() + slideOutVertically { -it / 2 }
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shadowElevation = 4.dp
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { dashboardController.moveUp(widgetConfig.type) },
                                        enabled = index > 0
                                    ) {
                                        Icon(
                                            Icons.Outlined.KeyboardArrowUp,
                                            contentDescription = "Sposta su"
                                        )
                                    }

                                    IconButton(
                                        onClick = { dashboardController.moveDown(widgetConfig.type) },
                                        enabled = index < visibleWidgets.lastIndex
                                    ) {
                                        Icon(
                                            Icons.Outlined.KeyboardArrowDown,
                                            contentDescription = "Sposta giù"
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            dashboardController.toggleVisibility(widgetConfig.type)
                                        }
                                    ) {
                                        Icon(
                                            Icons.Outlined.Delete,
                                            contentDescription = "Nascondi widget",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            var showAddWidgets by remember { mutableStateOf(false) }

            AnimatedVisibility(
                visible = isEditMode,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 110.dp, end = 16.dp),
                enter = fadeIn() + scaleIn() + slideInHorizontally { it / 2 },
                exit = fadeOut() + scaleOut() + slideOutHorizontally { it / 2 }
            ) {
                FloatingActionButton(
                    onClick = { showAddWidgets = true },
                    modifier = Modifier.size(80.dp),
                    shape = RoundedCornerShape(28.dp),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Add",
                        modifier = Modifier.size(44.dp)
                    )
                }
            }


            if (showAddWidgets) {
                AddWidgetsBottomSheet(
                    grades = sortedGrades,
                    average = average,
                    controller = dashboardController,
                    onDismiss = { showAddWidgets = false }
                )
            }

        }
    }
}

@Composable
private fun RenderSchoolWidget(
    type: SchoolWidgetType,
    sortedGrades: List<Grade>,
    average: Double?,
    onOpenAllGrades: () -> Unit,
    onOpenBelowSix: () -> Unit
) {
    when (type) {
        SchoolWidgetType.GRADES_SUMMARY -> {
            GradesSummaryWidget(
                grades = sortedGrades,
                average = average,
                onClick = onOpenAllGrades
            )
        }

        SchoolWidgetType.BELOW_SIX_SUBJECTS -> {
            BelowSixSubjectsWidget(
                grades = sortedGrades,
                onClick = onOpenBelowSix
            )
        }
    }
}


