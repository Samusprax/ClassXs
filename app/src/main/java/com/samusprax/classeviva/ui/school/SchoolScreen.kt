package com.samusprax.classeviva.ui.school

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.samusprax.classeviva.R
import com.samusprax.classeviva.api.Grade
import com.samusprax.classeviva.data.AgendaViewModel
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
        val controller = viewModel.dashboardController
        val visibleWidgets = controller.widgets.filter { it.isVisible }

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

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isEditMode) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = widgetConfig.type.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { controller.moveUp(widgetConfig.type) },
                                        enabled = index > 0
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.KeyboardArrowUp,
                                            contentDescription = "Sposta su"
                                        )
                                    }

                                    IconButton(
                                        onClick = { controller.moveDown(widgetConfig.type) },
                                        enabled = index < visibleWidgets.lastIndex
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.KeyboardArrowDown,
                                            contentDescription = "Sposta giù"
                                        )
                                    }

                                    IconButton(
                                        onClick = { controller.toggleVisibility(widgetConfig.type) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.VisibilityOff,
                                            contentDescription = "Nascondi widget"
                                        )
                                    }
                                }
                            }
                        }
                    }

                    RenderSchoolWidget(
                        type = widgetConfig.type,
                        sortedGrades = sortedGrades,
                        average = average,
                        onOpenAllGrades = onOpenAllGrades,
                        onOpenBelowSix = onOpenBelowSix
                    )
                }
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

private data class SubjectBelowSixInfo(
    val subject: String,
    val average: Double,
    val neededForSix: Double?,
    val isOnTheEdge: Boolean
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BelowSixSubjectsWidget(
    grades: List<Grade>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val belowSixList = remember(grades) {
        grades
            .mapNotNull { grade ->
                val subj = grade.subjectDesc?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val num = grade.decimalValue ?: return@mapNotNull null
                subj to num
            }
            .groupBy({ it.first }, { it.second })
            .mapNotNull { (subj, values) ->
                val avg = values.average()
                if (avg >= 6.0) return@mapNotNull null
                val rawNeeded = 6.0 * (values.size + 1) - values.sum()
                val needed = if (rawNeeded <= 10.0) rawNeeded.coerceAtLeast(1.0) else null
                SubjectBelowSixInfo(
                    subject = subj,
                    average = avg,
                    neededForSix = needed,
                    isOnTheEdge = avg >= 5.5
                )
            }
            .sortedBy { it.average }
    }

    val edgeCount = remember(belowSixList) { belowSixList.count { it.isOnTheEdge } }
    val visibleItems = remember(belowSixList) { belowSixList.take(3) }

    val rowShapes = listOf(
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
        RoundedCornerShape(8.dp),
        RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
    )

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Materie sotto il 6",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when {
                            belowSixList.isEmpty() -> "Nessuna materia insufficiente"
                            edgeCount > 0 -> "$edgeCount in bilico • ordinati dalla media più bassa"
                            else -> "Ordinati dalla media più bassa"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    shape = CircleShape,
                    color = if (belowSixList.isEmpty()) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                    contentColor = if (belowSixList.isEmpty()) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = belowSixList.size.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            if (visibleItems.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    visibleItems.forEachIndexed { index, item ->
                        val shape = if (visibleItems.size == 1) {
                            RoundedCornerShape(20.dp)
                        } else {
                            rowShapes[index.coerceAtMost(rowShapes.lastIndex)]
                        }

                        val barColor = if (item.isOnTheEdge) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.error
                        }

                        val progress by animateFloatAsState(
                            targetValue = (item.average / 6.0).toFloat().coerceIn(0f, 1f),
                            animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
                            label = "BelowSixProgress_${item.subject}"
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = shape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.subject,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = when {
                                                item.isOnTheEdge && item.neededForSix != null ->
                                                    "In bilico • serve ~${"%.1f".format(item.neededForSix).replace('.', ',')}"
                                                item.neededForSix != null ->
                                                    "Serve ~${"%.1f".format(item.neededForSix).replace('.', ',')} per il 6"
                                                else ->
                                                    "Serve più di un voto per il 6"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Surface(
                                        shape = CircleShape,
                                        color = barColor.copy(alpha = 0.16f),
                                        contentColor = barColor
                                    ) {
                                        Text(
                                            text = "%.2f".format(item.average).replace('.', ','),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                LinearWavyProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = barColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GradesSummaryWidget(
    grades: List<Grade>,
    average: Double?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recentGrades = remember(grades) { grades.take(3) }

    val (avgBg, avgFg) = when {
        average == null ->
            MaterialTheme.colorScheme.secondaryContainer to
                    MaterialTheme.colorScheme.onSecondaryContainer

        average >= 6.0 ->
            Color(0xFF1B5E20).copy(alpha = 0.14f) to Color(0xFF2E7D32)

        else ->
            Color(0xFFC62828).copy(alpha = 0.14f) to Color(0xFFC62828)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Card(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(
                topStart = 24.dp,
                topEnd = 24.dp,
                bottomStart = 8.dp,
                bottomEnd = 8.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.School,
                                contentDescription = null,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.grades),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiary,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = if (grades.isEmpty()) {
                                        stringResource(R.string.no_grades)
                                    } else {
                                        stringResource(
                                            R.string.grades_registered,
                                            grades.size
                                        )
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))

                    AverageBadge(
                        average = average,
                        avgBg = avgBg,
                        avgFg = avgFg
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Card(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(
                topStart = 8.dp,
                topEnd = 8.dp,
                bottomStart = 24.dp,
                bottomEnd = 24.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            if (recentGrades.isNotEmpty()) {
                val gradeCardShapes = listOf(
                    RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
                    RoundedCornerShape(8.dp),
                    RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    recentGrades.forEachIndexed { index, grade ->
                        val cardShape = gradeCardShapes[index % gradeCardShapes.size]

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = cardShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tonalElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = grade.subjectDesc ?: "Materia sconosciuta",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    grade.componentDesc
                                        ?.takeIf { it.isNotBlank() }
                                        ?.let { comp ->
                                            Text(
                                                text = comp,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Surface(
                                    shape = CircleShape,
                                    color = avgBg,
                                    contentColor = avgFg,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = grade.displayValue
                                                ?: grade.decimalValue?.toString()
                                                ?: "—",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AverageBadge(
    average: Double?,
    avgBg: Color,
    avgFg: Color
) {
    val targetProgress = ((average ?: 0.0) / 10.0)
        .coerceIn(0.0, 1.0)
        .toFloat()

    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "AverageProgress"
    )

    Surface(
        shape = CircleShape,
        color = avgBg,
        contentColor = avgFg
    ) {
        Box(
            modifier = Modifier.size(92.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularWavyProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxSize().padding(4.dp),
                color = avgFg,
                trackColor = avgFg.copy(alpha = 0.18f)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = average?.let {
                        "%.2f".format(it).replace('.', ',')
                    } ?: "—",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}