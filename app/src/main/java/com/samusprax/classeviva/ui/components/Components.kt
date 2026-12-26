package com.samusprax.classeviva.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.FontDownload
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SettingsSuggest
import androidx.compose.material.icons.outlined.SystemUpdateAlt
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.samusprax.classeviva.R
import com.samusprax.classeviva.ThemeMode
import com.samusprax.classeviva.api.AbsenceCategory
import com.samusprax.classeviva.api.Agenda
import com.samusprax.classeviva.api.GitHubRelease
import com.samusprax.classeviva.api.Grade
import com.samusprax.classeviva.api.Notes
import com.samusprax.classeviva.api.downloadApk
import com.samusprax.classeviva.api.getLatestRelease
import com.samusprax.classeviva.api.normalizeVersion
import com.samusprax.classeviva.api.openApkInstaller
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.samusprax.classeviva.api.AbsenceEvent
import com.samusprax.classeviva.api.toCategory
import java.time.DayOfWeek

@Composable
fun Bar(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    }

    var hideSundays by remember {
        mutableStateOf(prefs.getBoolean("hide_sundays", true))
    }
    val tomorrow = remember(hideSundays) {
        val nextDay = LocalDate.now().plusDays(1)
        if (hideSundays && nextDay.dayOfWeek == DayOfWeek.SUNDAY) {
            nextDay.plusDays(1)
        } else {
            nextDay
        }
    }
    val dates = remember(tomorrow, hideSundays) {
        (-30L..30L)
            .map { tomorrow.plusDays(it) }
            .filter { !hideSundays || it.dayOfWeek != DayOfWeek.SUNDAY }
    }

    val pagerState = rememberPagerState(
        initialPage = dates.indexOf(selectedDate).coerceAtLeast(0),
        pageCount = { dates.size }
    )

    var syncingPager by remember { mutableStateOf(true) }

    LaunchedEffect(selectedDate) {
        val page = dates.indexOf(selectedDate)
        if (page >= 0 && page != pagerState.currentPage) {
            syncingPager = true
            pagerState.animateScrollToPage(page)
        }
        syncingPager = false
    }

    LaunchedEffect(pagerState, dates) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .drop(1)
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

@Composable
fun HomeworkCard(
    task: Agenda,
    onToggleTest: (Agenda) -> Unit,
) {
    var notesExpanded by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    val title = task.subjectDesc
        ?.takeIf { it.isNotBlank() }
        ?: task.authorName?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.homework)

    val notes = task.notes?.toString()?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.no_notes)
    val text2 = stringResource(R.string.copied)
    Box {
        Card(
            modifier = Modifier
                .animateContentSize()
                .clip(RoundedCornerShape(24.dp))
                .combinedClickable(
                    onClick = { notesExpanded = !notesExpanded },
                    onLongClick = {menuExpanded = true }
                ),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                val text = task.evtDatetimeBegin.toString()

                val timeText = runCatching {
                    java.time.OffsetDateTime.parse(text)
                        .toLocalTime()
                        .format(DateTimeFormatter.ofPattern("HH:mm"))
                }.recoverCatching {
                    java.time.LocalDateTime.parse(text)
                        .toLocalTime()
                        .format(DateTimeFormatter.ofPattern("HH:mm"))
                }.getOrElse {
                    ""
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = title,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if(task.isTest) {
                        Spacer(Modifier.weight(1f))
                        Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = "Test",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(6.dp)
                        )
                    }
                    }
                    if (timeText.isNotBlank()) {
                        Spacer(Modifier.weight(1f))

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = timeText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = notes,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (notesExpanded) Int.MAX_VALUE else 3,
                    overflow = TextOverflow.Ellipsis
                )
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = Color.Transparent,
                    shadowElevation = 0.dp,
                    offset = DpOffset(-16.dp,0.dp)
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.copy)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            clipboard.setText(AnnotatedString("$title\n$notes"))
                            menuExpanded = false
                            Toast.makeText(
                                context,
                                text2,
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier
                            .padding(vertical = 2.dp)
                            .clip(RoundedCornerShape(16.dp, 16.dp, 6.dp, 6.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(
                                    if (task.isTest == true) R.string.unmark_as_test
                                    else R.string.mark_as_test
                                )
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (task.isTest == true) {
                                    Icons.Outlined.Check
                                } else {
                                    Icons.Outlined.Quiz
                                },
                                contentDescription = null
                            )
                        },
                        onClick = {
                            onToggleTest(task)
                            menuExpanded = false
                        },
                        modifier = Modifier
                            .padding(vertical = 2.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.chatgpt)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            openChatGPTWithHomework(context,"$title\n$notes",task.isTest)
                        },
                        modifier = Modifier
                            .padding(vertical = 2.dp)
                            .clip(RoundedCornerShape(6.dp, 6.dp, 16.dp, 16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    )
                }
            }
        }
    }
}
fun openChatGPTWithHomework(context: Context, homework: String,isTest: Boolean) {
    val prompt = if (isTest) {
        """
        Help the student prepare for a test based on the information below.
        Reply in the same language as the material.

        Create useful study materials as appropriate:
        - A clear summary of the key topics.
        - A compact revision sheet with important facts, terms, and formulas.
        - Practice questions, followed by an answer key in a separate section.
        - Brief explanations for difficult concepts.

        Use only information provided in the material. If required source material
        is missing, respond only with:
        - A short request to upload photos or paste the text.
        - A compact list of the page numbers mentioned in the homework.
        Do not invent page numbers.

        Keep the result organized and focused.

        Homework and test details:
        $homework
        """.trimIndent()
    } else {
        """
        Help with this homework. Reply in the same language as the homework.

        If required source material is missing, respond only with:
        - A short action request to upload photos or paste the text.
        - A compact list of the page numbers mentioned in the homework.
        Do not add greetings, emojis, explanations, questions about the book title,
        or closing remarks. Do not invent page numbers.

        Once the material is provided, give the answer in a compact, organized format.
        Use short labels or numbered steps only when useful. Avoid conversational
        filler and include only information needed to complete the homework.

        Homework:
        $homework
        """.trimIndent()
    }

    val uri = Uri.parse("https://chatgpt.com/")
        .buildUpon()
        .appendQueryParameter("q", prompt)
        .build()

    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
}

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
                dragAmount < -80f && currentIndex < routes.lastIndex -> currentIndex + 1
                dragAmount > 80f && currentIndex > 0 -> currentIndex - 1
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

@Composable
fun PreferenceCategory(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun SettingsToggle(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector,
    shape: Shape = RoundedCornerShape(24.dp),
    enabled: Boolean = true
) {
    val cardAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.5f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cardAlpha"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(cardAlpha)
            .then(
                if (!enabled) Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { onCheckedChange(!checked) }
                ) else Modifier
            ),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
                thumbContent = {
                    val thumbSize by animateDpAsState(
                        targetValue = if (checked) 28.dp else 24.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "thumb_size"
                    )

                    val iconColor by animateColorAsState(
                        targetValue = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "switch_icon_color"
                    )

                    Box(
                        modifier = Modifier.size(thumbSize),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = checked,
                            transitionSpec = {
                                (fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                        scaleIn(initialScale = 0.5f, animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMediumLow)))
                                    .togetherWith(fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                            scaleOut(targetScale = 0.5f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)))
                            },
                            label = "switch_icon_anim"
                        ) { isChecked ->
                            Icon(
                                imageVector = if (isChecked) Icons.Filled.Check else Icons.Filled.Close,
                                contentDescription = null,
                                modifier = Modifier.size(if (isChecked) 18.dp else 16.dp),
                                tint = iconColor
                            )
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun SettingsActionItem(
    title: String,
    summary: String,
    onClick: () -> Unit,
    icon: ImageVector,
    shape: Shape,
    trailing: @Composable (() -> Unit)? = null,
    badge: @Composable (() -> Unit)? = null
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                    if (badge != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        badge()
                    }
                }
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (trailing != null) {
                trailing()
                Spacer(modifier = Modifier.width(8.dp))
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
fun ThemeSelector(
    selectedTheme: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    shape: Shape = RoundedCornerShape(24.dp)
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DarkMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = stringResource(R.string.theme),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val themeOptions = listOf(
                ThemeMode.System to stringResource(R.string.theme_system),
                ThemeMode.Light to stringResource(R.string.theme_light),
                ThemeMode.Dark to stringResource(R.string.theme_dark)
            )

            ZenithToggleButtonGroup(
                options = themeOptions.map { ZenithToggleOption(text = it.second) },
                selectedIndices = setOf(themeOptions.indexOfFirst { it.first == selectedTheme }),
                onToggle = { index -> onThemeChange(themeOptions[index].first) },
                size = ZenithButtonSize.Medium,
                isInsideContainer = true
            )
        }
    }
}

@Composable
fun AboutActionCard(
    title: String,
    icon: ImageVector,
    shape: Shape,
    onClick: () -> Unit
) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = {
                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    onClick()
                }
            ),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun ZenithToggleButtonGroup(
    options: List<ZenithToggleOption>,
    selectedIndices: Set<Int>,
    onToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isMultiSelect: Boolean = false,
    size: ZenithButtonSize = ZenithButtonSize.Medium,
    isInsideContainer: Boolean = false,
    isShowingCheck: Boolean = true,
    isScalingEnabled: Boolean = true,
    showTextSelected: Boolean = false,
    isFillMaxWidth: Boolean = true
) {
    val resH = when(size){ZenithButtonSize.Small->32.dp; ZenithButtonSize.Medium->40.dp; ZenithButtonSize.Large->48.dp; else->56.dp}
    Row(
        modifier = modifier
            .height(resH)
            .then(if (isFillMaxWidth) Modifier.fillMaxWidth() else Modifier),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = selectedIndices.contains(index)
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val scope = rememberCoroutineScope()

            var isTapped by remember { mutableStateOf(false) }

            val animatedWeight by animateFloatAsState(
                targetValue = when {
                    isPressed || isTapped -> if (showTextSelected) option.weight * 1.8f else option.weight * 1.4f
                    isSelected -> if (showTextSelected) option.weight * 1.6f else option.weight * 1.2f
                    else -> if (showTextSelected) option.weight * 0.85f else option.weight
                },
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                label = "wAnim_$index"
            )

            val baseR = resH / 2
            val smallR = resH * 0.2f
            val startR by animateDpAsState(targetValue = if (isPressed || isTapped) baseR * 0.6f else if (isSelected || index == 0) baseR else smallR)
            val endR by animateDpAsState(targetValue = if (isPressed || isTapped) baseR * 0.6f else if (isSelected || index == options.size - 1) baseR else smallR)
            val currentType = if (isSelected) (option.selectedType ?: ZenithButtonType.Filled) else (option.type ?: ZenithButtonType.Tonal)

            val unselectedBg = if (isInsideContainer) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }

            val unselectedContent = if (isInsideContainer) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }

            ZenithButton(
                onClick = {
                    scope.launch {
                        isTapped = true
                        delay(100)
                        isTapped = false
                    }
                    onToggle(index)
                },
                modifier = Modifier.weight(animatedWeight),
                type = currentType,
                size = size,
                text = if (showTextSelected) {
                    if (isSelected || isPressed || isTapped) option.text else null
                } else option.text,
                icon = if (isSelected && isMultiSelect && isShowingCheck && option.icon == null) Icons.Default.Check else option.icon,
                isLoading = option.isLoading,
                loadingProgress = option.loadingProgress,
                backgroundProgress = option.backgroundProgress,
                containerColor = option.containerColor ?: if (isSelected) null else unselectedBg,
                contentColor = option.contentColor ?: if (isSelected) null else unselectedContent,
                enabled = option.enabled,
                selected = isSelected,
                interactionSource = interactionSource,
                contentScaleEnabled = isScalingEnabled,
                shape = RoundedCornerShape(topStart = startR, bottomStart = startR, topEnd = endR, bottomEnd = endR)
            )
        }
    }
}
enum class ZenithButtonType {
    Filled, Tonal, Elevated, Outlined, Text, Hold
}

enum class ZenithButtonSize {
    Small, Medium, Large, ExtraLarge
}

data class ZenithToggleOption(
    val text: String? = null,
    val icon: ImageVector? = null,
    val weight: Float = 1f,
    val type: ZenithButtonType? = null,
    val selectedType: ZenithButtonType? = null,
    val isLoading: Boolean = false,
    val loadingProgress: Float? = null,
    val backgroundProgress: Float? = null,
    val backgroundProgressProvider: (() -> Float)? = null,
    val containerColor: Color? = null,
    val contentColor: Color? = null,
    val enabled: Boolean = true
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ZenithButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: ZenithButtonType = ZenithButtonType.Filled,
    size: ZenithButtonSize = ZenithButtonSize.ExtraLarge,
    text: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onDisabledClick: (() -> Unit)? = null,
    isLoading: Boolean = false,
    loadingProgress: Float? = null,
    backgroundProgress: Float? = null,
    backgroundProgressProvider: (() -> Float)? = null,
    fillMaxWidth: Boolean = false,
    containerColor: Color? = null,
    contentColor: Color? = null,
    pillCornerRadius: Dp? = null,
    pressedCornerRadius: Dp? = null,
    height: Dp? = null,
    shape: Shape? = null,
    selected: Boolean = false,
    onHoldComplete: (() -> Unit)? = null,
    holdDuration: Long = 1500L,
    enableAfterDelayMillis: Long = 0L,
    interactionSource: MutableInteractionSource? = null,
    isFirst: Boolean = true,
    isLast: Boolean = true,
    isDisableWeight: Boolean = false,
    isDisableExpand: Boolean = false,
    contentScaleEnabled: Boolean = true,
    content: @Composable (RowScope.() -> Unit)? = null
) {
    val actualInteractionSource = interactionSource ?: remember { MutableInteractionSource() }

    ZenithButtonCore(
        onClick = onClick,
        modifier = modifier,
        type = type,
        size = size,
        text = text,
        icon = icon,
        enabled = enabled,
        onDisabledClick = onDisabledClick,
        isLoading = isLoading,
        loadingProgress = loadingProgress,
        backgroundProgress = backgroundProgress,
        backgroundProgressProvider = backgroundProgressProvider,
        fillMaxWidth = fillMaxWidth,
        containerColor = containerColor,
        contentColor = contentColor,
        pillCornerRadiusOverride = pillCornerRadius,
        pressedCornerRadiusOverride = pressedCornerRadius,
        heightOverride = height,
        selected = selected,
        onHoldComplete = onHoldComplete,
        holdDuration = holdDuration,
        enableAfterDelayMillis = enableAfterDelayMillis,
        coreInteractionSource = actualInteractionSource,
        customShape = shape,
        isFirst = isFirst,
        isLast = isLast,
        isDisableWeight = isDisableWeight,
        isDisableExpand = isDisableExpand,
        contentScaleEnabled = contentScaleEnabled,
        content = content
    )
}

@Composable
fun RowScope.ZenithButtonWeighted(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    weight: Float = 1f,
    type: ZenithButtonType = ZenithButtonType.Filled,
    size: ZenithButtonSize = ZenithButtonSize.ExtraLarge,
    text: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onDisabledClick: (() -> Unit)? = null,
    isLoading: Boolean = false,
    loadingProgress: Float? = null,
    backgroundProgress: Float? = null,
    backgroundProgressProvider: (() -> Float)? = null,
    containerColor: Color? = null,
    contentColor: Color? = null,
    pillCornerRadius: Dp? = null,
    pressedCornerRadius: Dp? = null,
    height: Dp? = null,
    selected: Boolean = false,
    onHoldComplete: (() -> Unit)? = null,
    holdDuration: Long = 1500L,
    enableAfterDelayMillis: Long = 0L,
    interactionSource: MutableInteractionSource? = null,
    isFirst: Boolean = true,
    isLast: Boolean = true,
    shape: Shape? = null,
    isDisableWeight: Boolean = false,
    isDisableExpand: Boolean = false,
    contentScaleEnabled: Boolean = true,
    content: @Composable (RowScope.() -> Unit)? = null
) {
    val actualInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    val isPressed by actualInteractionSource.collectIsPressedAsState()
    val scope = rememberCoroutineScope()

    var isTapped by remember { mutableStateOf(false) }
    val visualPressed = isPressed || isTapped

    val animatedWeight by animateFloatAsState(
        targetValue = when {
            visualPressed -> weight * 1.25f
            selected -> weight * 1.1f
            else -> weight
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "wAnim"
    )

    val finalModifier = if (isDisableWeight) modifier.weight(weight) else modifier.weight(animatedWeight)

    ZenithButtonCore(
        onClick = {
            scope.launch {
                isTapped = true
                delay(100)
                isTapped = false
            }
            onClick()
        },
        modifier = finalModifier,
        type = type,
        size = size,
        text = text,
        icon = icon,
        enabled = enabled,
        onDisabledClick = onDisabledClick,
        isLoading = isLoading,
        loadingProgress = loadingProgress,
        backgroundProgress = backgroundProgress,
        backgroundProgressProvider = backgroundProgressProvider,
        fillMaxWidth = false,
        containerColor = containerColor,
        contentColor = contentColor,
        pillCornerRadiusOverride = pillCornerRadius,
        pressedCornerRadiusOverride = pressedCornerRadius,
        heightOverride = height,
        selected = selected,
        onHoldComplete = onHoldComplete,
        holdDuration = holdDuration,
        enableAfterDelayMillis = enableAfterDelayMillis,
        coreInteractionSource = actualInteractionSource,
        customShape = shape,
        isFirst = isFirst,
        isLast = isLast,
        isDisableWeight = isDisableWeight,
        isDisableExpand = isDisableExpand,
        contentScaleEnabled = contentScaleEnabled,
        content = content
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ZenithButtonCore(
    onClick: () -> Unit,
    modifier: Modifier,
    type: ZenithButtonType,
    size: ZenithButtonSize,
    text: String?,
    icon: ImageVector?,
    enabled: Boolean,
    onDisabledClick: (() -> Unit)? = null,
    isLoading: Boolean,
    loadingProgress: Float?,
    backgroundProgress: Float?,
    backgroundProgressProvider: (() -> Float)?,
    fillMaxWidth: Boolean,
    containerColor: Color?,
    contentColor: Color?,
    pillCornerRadiusOverride: Dp?,
    pressedCornerRadiusOverride: Dp?,
    heightOverride: Dp?,
    selected: Boolean,
    onHoldComplete: (() -> Unit)?,
    holdDuration: Long,
    enableAfterDelayMillis: Long,
    coreInteractionSource: MutableInteractionSource,
    isFirst: Boolean,
    isLast: Boolean,
    customShape: Shape?,
    isDisableWeight: Boolean = false,
    isDisableExpand: Boolean = false,
    contentScaleEnabled: Boolean,
    content: @Composable (RowScope.() -> Unit)?
) {
    val isPressed by coreInteractionSource.collectIsPressedAsState()
    var isTapped by remember { mutableStateOf(false) }
    val visualPressed = isPressed || isTapped

    val curPressed by rememberUpdatedState(isPressed)
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val shakeOffset = remember { Animatable(0f) }

    val delayAnim = remember(enableAfterDelayMillis) {
        Animatable(if (enableAfterDelayMillis > 0) 0f else 1f)
    }
    var isDelaying by remember(enableAfterDelayMillis) {
        mutableStateOf(enableAfterDelayMillis > 0)
    }

    val bounceScale = remember { Animatable(1f) }

    LaunchedEffect(enableAfterDelayMillis) {
        if (enableAfterDelayMillis > 0) {
            delayAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = enableAfterDelayMillis.toInt().coerceAtLeast(1),
                    easing = LinearEasing
                )
            )
            isDelaying = false
            bounceScale.animateTo(
                targetValue = 1f,
                initialVelocity = 2f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        } else {
            delayAnim.snapTo(1f)
        }
    }

    val resH = heightOverride ?: when(size){ZenithButtonSize.Small->32.dp; ZenithButtonSize.Medium->40.dp; ZenithButtonSize.Large->48.dp; else->64.dp}
    val resPillR = pillCornerRadiusOverride ?: (resH / 2)
    val resPressR = pressedCornerRadiusOverride ?: when(size){ZenithButtonSize.Small->8.dp; ZenithButtonSize.Medium->12.dp; ZenithButtonSize.Large->16.dp; else->24.dp}
    val resTextS = when(size){ZenithButtonSize.Small->MaterialTheme.typography.labelSmall; ZenithButtonSize.Medium->MaterialTheme.typography.labelMedium; ZenithButtonSize.Large->MaterialTheme.typography.labelLarge; else->MaterialTheme.typography.titleMedium}
    val resIconS = when(size){ZenithButtonSize.Small->16.dp; ZenithButtonSize.Medium->18.dp; ZenithButtonSize.Large->20.dp; else->24.dp}
    val resPadH = when(size){ZenithButtonSize.Small->8.dp; ZenithButtonSize.Medium->12.dp; ZenithButtonSize.Large->20.dp; else->24.dp}
    val resInnerR = when(size){ZenithButtonSize.Small->4.dp; ZenithButtonSize.Medium->6.dp; ZenithButtonSize.Large->8.dp; else->12.dp}

    val animInnerR by animateDpAsState(
        targetValue = if (visualPressed) resPressR else resInnerR,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "animInnerR"
    )

    val holdAnim = remember { Animatable(0f) }
    val isHoldAction = onHoldComplete != null || type == ZenithButtonType.Hold

    val baseProgress = backgroundProgress ?: (backgroundProgressProvider?.invoke() ?: 0f)
    val animatedProgressState = animateFloatAsState(
        targetValue = if (isDelaying) 1f else baseProgress,
        animationSpec = if (isDelaying)
            tween(
                durationMillis = enableAfterDelayMillis.toInt().coerceAtLeast(1),
                easing = LinearEasing
            )
        else
            spring(stiffness = Spring.StiffnessHigh),
        label = "smoothProgress"
    )

    val secondsLeft by remember(enableAfterDelayMillis) {
        derivedStateOf {
            kotlin.math.ceil((1f - delayAnim.value) * (enableAfterDelayMillis / 1000f)).toInt()
        }
    }

    val cScaleState = animateFloatAsState(
        targetValue = if (visualPressed && enabled) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "cScale"
    )

    val animR by animateDpAsState(
        targetValue = if (!enabled || visualPressed) resPressR else resPillR,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "animR"
    )

    val resExPad = when(size) {
        ZenithButtonSize.Small -> 4.dp
        ZenithButtonSize.Medium -> 8.dp
        ZenithButtonSize.Large -> 12.dp
        ZenithButtonSize.ExtraLarge -> 16.dp
    }

    val exPad by animateDpAsState(
        targetValue = when {
            isDisableExpand || !contentScaleEnabled -> 0.dp
            visualPressed -> resExPad
            selected -> resExPad / 2
            else -> 0.dp
        },
        label = "exPad"
    )

    LaunchedEffect(isPressed) {
        if (isPressed && enabled && !isLoading && !isDelaying) {
            try { haptic.performHapticFeedback(HapticFeedbackType.LongPress) } catch (e: Exception) { e.printStackTrace() }
            if (isHoldAction) {
                holdAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = holdDuration.toInt().coerceAtLeast(1),
                        easing = LinearEasing
                    )
                )
                if (curPressed) {
                    try { haptic.performHapticFeedback(HapticFeedbackType.LongPress) } catch (e: Exception) { e.printStackTrace() }
                    onHoldComplete?.invoke()
                    holdAnim.snapTo(0f)
                }
            }
        } else if (!isPressed && isHoldAction) {
            holdAnim.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
        }
    }

    val fShape = customShape ?: RoundedCornerShape(
        topStart = if (isFirst) animR else animInnerR,
        bottomStart = if (isFirst) animR else animInnerR,
        topEnd = if (isLast) animR else animInnerR,
        bottomEnd = if (isLast) animR else animInnerR
    )
    val primary = MaterialTheme.colorScheme.primary

    val targetBg = containerColor ?: when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.16f)
        type == ZenithButtonType.Filled || type == ZenithButtonType.Hold -> if (isLoading || isDelaying) MaterialTheme.colorScheme.primaryContainer else primary
        type == ZenithButtonType.Tonal -> MaterialTheme.colorScheme.secondaryContainer
        type == ZenithButtonType.Elevated -> MaterialTheme.colorScheme.surfaceContainerLow
        else -> Color.Transparent
    }
    val animatedBg by animateColorAsState(targetValue = targetBg, label = "bgAnim")

    val targetContent = contentColor ?: when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        type == ZenithButtonType.Filled || type == ZenithButtonType.Hold -> MaterialTheme.colorScheme.onPrimary
        type == ZenithButtonType.Tonal -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> primary
    }
    val animatedContentColor by animateColorAsState(targetValue = targetContent, label = "contentAnim")

    val progressBrush = remember(animatedContentColor) {
        Brush.horizontalGradient(
            listOf(animatedContentColor.copy(alpha = 0.12f), animatedContentColor.copy(alpha = 0.24f))
        )
    }

    Surface(
        onClick = {
            if (!enabled) {
                onDisabledClick?.invoke()
                scope.launch {
                    val intensity = with(density) { 6.dp.toPx() }
                    shakeOffset.animateTo(intensity, spring(stiffness = 10000f))
                    shakeOffset.animateTo(-intensity, spring(stiffness = 10000f))
                    shakeOffset.animateTo(intensity / 2, spring(stiffness = 10000f))
                    shakeOffset.animateTo(-intensity / 2, spring(stiffness = 10000f))
                    shakeOffset.animateTo(0f, spring(stiffness = 10000f))
                }
            } else {
                scope.launch {
                    isTapped = true
                    delay(100)
                    isTapped = false
                }
                onClick()
            }
        },
        modifier = modifier
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .height(resH)
            .graphicsLayer { translationX = shakeOffset.value },
        enabled = (enabled && !isLoading && !isDelaying) || !enabled,
        shape = fShape,
        color = animatedBg,
        contentColor = animatedContentColor,
        tonalElevation = if (type == ZenithButtonType.Elevated) 2.dp else 0.dp,
        shadowElevation = if (type == ZenithButtonType.Elevated) 2.dp else 0.dp,
        border = if (type == ZenithButtonType.Outlined) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
        interactionSource = coreInteractionSource
    ) {
        Box(
            modifier = Modifier.then(if (fillMaxWidth) Modifier.fillMaxSize() else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .drawBehind {
                        val p = maxOf(animatedProgressState.value, holdAnim.value)
                        if (p > 0f) {
                            drawRect(
                                brush = progressBrush,
                                size = this.size.copy(width = this.size.width * p)
                            )
                        }
                    }
            )

            Box(
                modifier = Modifier
                    .padding(horizontal = resPadH + exPad),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = isLoading || isDelaying,
                    transitionSpec = { fadeIn(spring(stiffness = Spring.StiffnessLow)) togetherWith fadeOut(spring(stiffness = Spring.StiffnessLow)) },
                    label = "cSwitch"
                ) { loadingOrDelay ->
                    if (loadingOrDelay) {
                        if (loadingProgress == null && !isDelaying) {
                            LoadingIndicator(color = animatedContentColor, modifier = Modifier.size(resH * 0.6f))
                        } else {
                            Box(contentAlignment = Alignment.Center) {
                                CircularWavyProgressIndicator(
                                    progress = {
                                        (if (isDelaying) delayAnim.value else (loadingProgress ?: 0f))
                                            .coerceIn(0f, 1f)
                                    },
                                    color = animatedContentColor,
                                    trackColor = animatedContentColor.copy(alpha = 0.12f),
                                    stroke = Stroke(width = with(density) { (resH * 0.06f).toPx() }),
                                    trackStroke = Stroke(width = with(density) { (resH * 0.06f).toPx() }),
                                    modifier = Modifier.size(resH * 0.7f)
                                )

                                if (isDelaying) {
                                    if (secondsLeft > 0) {
                                        Text(
                                            text = secondsLeft.toString(),
                                            style = resTextS,
                                            fontWeight = FontWeight.Black,
                                            color = animatedContentColor
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.graphicsLayer {
                                val scale = if (contentScaleEnabled) {
                                    cScaleState.value * bounceScale.value
                                } else 1f
                                scaleX = scale
                                scaleY = scale
                            }
                        ) {
                            if (content != null) { content() } else {
                                AnimatedVisibility(
                                    visible = icon != null,
                                    enter = fadeIn() + expandHorizontally(),
                                    exit = fadeOut() + shrinkHorizontally()
                                ) {
                                    icon?.let {
                                        Icon(
                                            imageVector = it,
                                            contentDescription = null,
                                            modifier = Modifier.size(resIconS)
                                        )
                                    }
                                }
                                AnimatedVisibility(
                                    visible = text != null,
                                    enter = fadeIn() + expandHorizontally(),
                                    exit = fadeOut() + shrinkHorizontally()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (icon != null) {
                                            Spacer(Modifier.width(resH * 0.15f))
                                        }
                                        Text(
                                            text = text ?: "",
                                            style = resTextS,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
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


@Composable
fun AverageBadge(
    average: Double?,
    avgBg: Color,
    avgFg: Color,
    size: Modifier = Modifier.size(92.dp),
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
        contentColor = avgFg,
    ) {
        BoxWithConstraints(
            modifier = size,
            contentAlignment = Alignment.Center
        ) {
            CircularWavyProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxSize().padding(4.dp),
                color = avgFg,
                trackColor = avgFg.copy(alpha = 0.18f)
            )
            val textFontSize = (maxWidth.value * 0.25f).sp
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = average?.let {
                        "%.2f".format(it).replace('.', ',')
                    } ?: "—",
                    fontSize = textFontSize,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun Modifier.previewScale(scale: Float) = this.then(
    Modifier.layout { measurable, constraints ->
        val childConstraints = Constraints(
            minWidth = 0,
            maxWidth = (constraints.maxWidth / scale).toInt(),
            minHeight = 0,
            maxHeight = if (constraints.hasBoundedHeight) {
                (constraints.maxHeight / scale).toInt()
            } else {
                Constraints.Infinity
            }
        )

        val placeable = measurable.measure(childConstraints)
        val width = (placeable.width * scale).toInt()
        val height = (placeable.height * scale).toInt()

        layout(width, height) {
            placeable.placeWithLayer(0, 0) {
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(0f, 0f)
            }
        }
    }
)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWidgetsBottomSheet(
    controller: SchoolDashboardController,
    grades: List<Grade>,
    notes: List<Notes>,
    absences: List<AbsenceEvent> = emptyList(),
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
){
    val hiddenWidgets = controller.widgets.filterNot { it.isVisible }

    ModalBottomSheet(onDismissRequest = onDismiss,sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text("Widget", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(12.dp))

            if (hiddenWidgets.isEmpty()) {
                Text(
                    stringResource(R.string.no_widget),
                    modifier = Modifier.padding(vertical = 16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    verticalItemSpacing = 4.dp,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(
                        items = hiddenWidgets,
                        key = { it.type.name }
                    ) { widget ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Box {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(6.dp),
                                ) {
                                    when (widget.type) {
                                        SchoolWidgetType.PRESENCE_AVERAGE ->
                                            PresenceAverageWidget(
                                                events = absences,
                                                onClick = {},
                                                modifier = Modifier.fillMaxWidth().previewScale(0.60f)
                                            )

                                        SchoolWidgetType.GRADES_SUMMARY ->
                                            GradesSummaryWidget(
                                                onClick = {},
                                                modifier = Modifier.fillMaxWidth().previewScale(0.50f),
                                                grades = grades
                                            )

                                        SchoolWidgetType.BELOW_SIX_SUBJECTS ->
                                            BelowSixSubjectsWidget(
                                                grades = grades,
                                                onClick = {},
                                                modifier = Modifier.fillMaxWidth().previewScale(0.55f)
                                            )

                                        SchoolWidgetType.NOTES_SUMMARY ->
                                            NotesSummaryWidget(
                                                notes = notes,
                                                onClick = {},
                                                modifier = Modifier.fillMaxWidth().previewScale(0.60f)
                                            )

                                        SchoolWidgetType.ABSENCES_SUMMARY ->
                                            AbsencesSummaryWidget(
                                                events = absences,
                                                onClick = {},
                                                modifier = Modifier.fillMaxWidth().previewScale(0.60f)
                                            )

                                        SchoolWidgetType.AVERAGE ->
                                            AverageWidget(
                                                onClick = {},
                                                modifier = Modifier.fillMaxWidth().previewScale(0.50f),
                                                grades = grades
                                            )
                                    }
                                }
                        FilledTonalIconButton(
                                    onClick = { controller.toggleVisibility(widget.type) },
                                    modifier = Modifier.align(Alignment.BottomEnd),
                                    shape = CircleShape
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Aggiungi widget"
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
@Composable
fun UpdateChecker(requestId : Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var release by remember { mutableStateOf<GitHubRelease?>(null) }
    var apkFile by remember { mutableStateOf<File?>(null) }
    var buttonLabel by remember { mutableStateOf("") }
    buttonLabel = stringResource(R.string.update_download)
    var buttonUpdate = stringResource(R.string.update_install)
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(requestId) {
        if (requestId == 0) return@LaunchedEffect
        try {
            val latest = getLatestRelease()
            val installedVersion = context.packageManager
                .getPackageInfo(context.packageName, 0)
                .versionName
                .orEmpty()

            if (normalizeVersion(latest.tagName) != normalizeVersion(installedVersion)) {
                release = latest
            }
        } catch (e: Exception) {
            errorMessage = e.message ?: "Could not check for updates."
        }
    }

    val update = release

    if (update != null) {
        UpdateBottomSheet(
            release = update,
            onUpdate = {
                scope.launch {
                    val file = apkFile
                    if (file != null && file.exists()) {
                        if (!context.packageManager.canRequestPackageInstalls()) {
                            val settingsIntent = Intent(
                                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.parse("package:${context.packageName}")
                            )
                            context.startActivity(settingsIntent)
                        } else {
                            openApkInstaller(context, file)
                        }
                    } else {
                        busy = true
                        try {
                            val downloaded = downloadApk(context, update.apkUrl)
                            apkFile = downloaded
                            buttonLabel = buttonUpdate
                            openApkInstaller(context, downloaded)
                        } catch (e: Exception) {
                            errorMessage = e.message ?: "Download failed."
                        } finally {
                            busy = false
                        }
                    }
                }
            },
            buttonLabel = buttonLabel,
            busy = busy,
            errorMessage = errorMessage
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateBottomSheet(
    release: GitHubRelease,
    buttonLabel: String,
    busy: Boolean,
    errorMessage: String?,
    onUpdate: () -> Unit
) {
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp-200.dp
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val iconScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "updateIconScale"
    )
    val scope = rememberCoroutineScope()
    var showUpdateSheet by remember { mutableStateOf(true) }
    if (showUpdateSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                scope.launch {
                    sheetState.hide()
                    showUpdateSheet = false
                }
            },
            sheetState = sheetState,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = screenHeight * 0.9f)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 24.dp,
                        top = 12.dp,
                        end = 24.dp,
                        bottom = 140.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item {
                        UpdateHeaderSection(
                            release = release,
                            iconScale = iconScale
                        )
                    }
                    item { Text(release.body) }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        )
                        .padding(24.dp)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    ZenithGroupedButton(size = ZenithButtonSize.ExtraLarge) {
                        ZenithButtonWeighted(
                            onClick = {
                                scope.launch {
                                    sheetState.hide()
                                    showUpdateSheet = false
                                }
                            },
                            weight = 1f,
                            text = stringResource(R.string.update_later),
                            type = ZenithButtonType.Tonal,
                            size = ZenithButtonSize.ExtraLarge,
                            isFirst = true,
                            isLast = false
                        )

                        ZenithButtonWeighted(
                            onClick = {
                                if (!busy) onUpdate()
                            },
                            weight = 1.5f,
                            text = if (busy) stringResource(R.string.update_downloading) else buttonLabel,
                            icon = if (busy) null else Icons.Outlined.Download,
                            type = ZenithButtonType.Filled,
                            size = ZenithButtonSize.ExtraLarge,
                            isFirst = false,
                            isLast = true
                        )
                    }
                }
            }
        }
    }
}
@Composable
private fun UpdateHeaderSection(
    release: GitHubRelease,
    iconScale: Float
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .size(80.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.update_new_version_available),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )

        Row(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.tertiary,
                shape = CircleShape
            ) {
                Text(
                    text = release.tagName,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onTertiary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun ZenithGroupedButton(
    modifier: Modifier = Modifier,
    size: ZenithButtonSize = ZenithButtonSize.Large,
    content: @Composable RowScope.() -> Unit
) {
    val spacing = when(size) {
        ZenithButtonSize.Small -> 2.dp
        ZenithButtonSize.Medium -> 4.dp
        ZenithButtonSize.Large -> 4.dp
        ZenithButtonSize.ExtraLarge -> 4.dp
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeBottomSheet(
    initialMinutes: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp

    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var minutes by remember { mutableIntStateOf(initialMinutes) }

    val containerColor by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.surfaceContainerLow,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "containerColor"
    )
    val MIN_MINUTES = 15
    val MAX_MINUTES = 120
    val STEP_MINUTES = 5
    val scrollState = rememberScrollState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = screenHeight * 0.9f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(start = 16.dp, end = 16.dp, bottom = 100.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.background_check_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.background_check_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
                    color = containerColor
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.background_check_interval),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            IconButton(
                                onClick = {
                                    minutes = (minutes - STEP_MINUTES).coerceAtLeast(MIN_MINUTES)
                                },
                                modifier = Modifier.background(
                                    MaterialTheme.colorScheme.secondaryContainer,
                                    CircleShape
                                )
                            ) {
                                Text("-", style = MaterialTheme.typography.headlineMedium)
                            }
                            Text(
                                text = when {
                                    minutes >= 1440 -> "${minutes / 1440}d" + if (minutes % 1440 > 0) " ${(minutes % 1440) / 60}h" else ""
                                    minutes >= 60 -> "${minutes / 60}h" + if (minutes % 60 > 0) " ${minutes % 60}m" else ""
                                    else -> "${minutes}m"
                                },
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                            IconButton(
                                onClick = {
                                    minutes = (minutes + STEP_MINUTES).coerceAtMost(MAX_MINUTES)
                                },
                                modifier = Modifier.background(
                                    MaterialTheme.colorScheme.secondaryContainer,
                                    CircleShape
                                )
                            ) {
                                Text("+", style = MaterialTheme.typography.headlineMedium)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                ZenithGroupedButton(size = ZenithButtonSize.Small) {
                    val presets = listOf(15, 60, 120)
                    presets.forEachIndexed { index, preset ->
                        val isSelected = minutes == preset
                        val label = when {
                            preset >= 1440 -> "${preset / 1440}d"
                            preset >= 60 -> "${preset / 60}h"
                            else -> "${preset}m"
                        }
                        val pShape = when (index) {
                            0 -> RoundedCornerShape(bottomStart = 28.dp, topStart = 8.dp, topEnd = 8.dp, bottomEnd = 8.dp)
                            presets.lastIndex -> RoundedCornerShape(bottomEnd = 28.dp, topEnd = 8.dp, topStart = 8.dp, bottomStart = 8.dp)
                            else -> RoundedCornerShape(8.dp)
                        }
                        ZenithButtonWeighted(
                            onClick = { minutes = preset },
                            text = label,
                            type = if (isSelected) ZenithButtonType.Filled else ZenithButtonType.Tonal,
                            size = ZenithButtonSize.Small,
                            selected = isSelected,
                            shape = pShape,
                            isFirst = index == 0,
                            isLast = index == presets.lastIndex,
                            contentScaleEnabled = false
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, MaterialTheme.colorScheme.surface),
                            startY = 0f,
                            endY = 40f
                        )
                    )
                    .padding(16.dp)
                    .navigationBarsPadding()
            ) {
                ZenithButton(
                    onClick = {
                        scope.launch {
                            sheetState.hide()
                            onSave(minutes)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(R.string.save)
                )
            }
        }
    }
}
