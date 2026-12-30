package com.samusprax.classeviva.ui.settings

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Colorize
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.samusprax.classeviva.R
import com.samusprax.classeviva.ThemeMode
import com.samusprax.classeviva.ui.navigation.navItems
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.graphics.shapes.toPath
import com.samusprax.classeviva.data.scheduleUpdateChecks
import com.samusprax.classeviva.ui.components.ThemeSelector
import com.samusprax.classeviva.ui.components.swipeBetweenScreens
import com.samusprax.classeviva.ui.components.AboutActionCard
import com.samusprax.classeviva.ui.components.PreferenceCategory
import com.samusprax.classeviva.ui.components.SettingsActionItem
import com.samusprax.classeviva.ui.components.SettingsToggle
import androidx.core.content.edit
import androidx.work.WorkManager
import com.google.firebase.analytics.FirebaseAnalytics
import com.samusprax.classeviva.api.GitHubRelease
import com.samusprax.classeviva.api.getLatestRelease
import com.samusprax.classeviva.api.normalizeVersion
import com.samusprax.classeviva.data.AgendaViewModel
import com.samusprax.classeviva.data.UpdateSettings
import com.samusprax.classeviva.ui.components.TimeBottomSheet
import com.samusprax.classeviva.ui.components.UpdateChecker
import com.samusprax.classeviva.ui.components.ZenithButtonSize
import com.samusprax.classeviva.ui.components.ZenithToggleButtonGroup
import com.samusprax.classeviva.ui.components.ZenithToggleOption
import com.samusprax.classeviva.ui.theme.AppThemeChoice
import net.mm2d.color.chooser.compose.ColorChooserDialog

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    contentPadding: PaddingValues,
    navController: NavController,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    pureBlack: Boolean,
    onPureBlackChange: (Boolean) -> Unit,
    onCanScrollChange: (Boolean) -> Unit,
    themeChoice: AppThemeChoice,
    onThemeChoiceChange: (AppThemeChoice) -> Unit,
    customSeed: Color,
    onCustomSeedChange: (Color) -> Unit,
    paletteStyleName: String,
    onPaletteStyleChange: (String) -> Unit,
    viewModel: AgendaViewModel
    ) {
    val listState = rememberLazyListState()

    val canScroll by remember {
        derivedStateOf {
            listState.canScrollForward || listState.canScrollBackward
        }
    }

    LaunchedEffect(canScroll) {
        onCanScrollChange(canScroll)
    }
    var expanded by remember { mutableStateOf(false) }
    val routes = remember { navItems.map { it.route } }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "school"
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("notification_prefs", Context.MODE_PRIVATE)
    }
    val uprefs = remember {
        context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    }
    var showSundays by remember {
        mutableStateOf(uprefs.getBoolean("hide_sundays", true))
    }
    var notificationsEnabled by remember {
        mutableStateOf(prefs.getBoolean("background_updates_enabled", false))
    }
    var showColorPicker by remember { mutableStateOf(false) }
    var paletteExpanded by remember { mutableStateOf(false) }

    val paletteStyles = listOf(
        "TonalSpot" to stringResource(R.string.palette_tonal_spot),
        "Vibrant" to stringResource(R.string.palette_vibrant),
        "Expressive" to stringResource(R.string.palette_expressive),
        "Rainbow" to stringResource(R.string.palette_rainbow)
    )
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .swipeBetweenScreens(
                currentRoute = currentRoute,
                routes = routes,
                navController = navController
            ),
        contentPadding = contentPadding,
        state = listState
    ) {
        item {
            PreferenceCategory(stringResource(R.string.preferences))
        }

        item {
            val currentLocale = AppCompatDelegate.getApplicationLocales()[0]
                ?.displayLanguage
                ?.replaceFirstChar { it.uppercase() }
                ?: stringResource(R.string.language_system)
            Box {
                SettingsActionItem(
                    title = stringResource(R.string.app_language),
                    summary = currentLocale,
                    icon = Icons.Outlined.Translate,
                    shape = RoundedCornerShape(
                        topStart = 24.dp,
                        topEnd = 24.dp,
                        bottomStart = 8.dp,
                        bottomEnd = 8.dp
                    ),
                    onClick = { expanded = true }
                )

                val itemShapes = listOf(
                    RoundedCornerShape(16.dp, 16.dp, 6.dp, 6.dp),
                    RoundedCornerShape(6.dp),
                    RoundedCornerShape(6.dp, 6.dp, 16.dp, 16.dp)
                )

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    containerColor = Color.Transparent,
                    shadowElevation = 0.dp,
                    offset = DpOffset(0.dp,-6.dp)
                ) {
                    DropdownMenuItem(
                        text = { Text("English") },
                        onClick = {
                            expanded = false
                            AppCompatDelegate.setApplicationLocales(
                                LocaleListCompat.forLanguageTags("en")
                            )
                        },
                        modifier = Modifier
                            .padding(vertical = 2.dp)
                            .clip(itemShapes[0])
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    )

                    DropdownMenuItem(
                        text = { Text("Italiano") },
                        onClick = {
                            expanded = false
                            AppCompatDelegate.setApplicationLocales(
                                LocaleListCompat.forLanguageTags("it")
                            )
                        },
                        modifier = Modifier
                            .padding(vertical = 2.dp)
                            .clip(itemShapes[1])
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    )

                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.use_system_language)) },
                        onClick = {
                            expanded = false
                            AppCompatDelegate.setApplicationLocales(
                                LocaleListCompat.getEmptyLocaleList()
                            )
                        },
                        modifier = Modifier
                            .padding(vertical = 2.dp)
                            .clip(itemShapes[2])
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    )
                }
            }
        }


        item {
            Spacer(modifier = Modifier.height(4.dp))
            ThemeSelector(selectedTheme = themeMode,onThemeChange = onThemeModeChange, shape = RoundedCornerShape(topStart = 8.dp,
            topEnd = 8.dp,
            bottomStart = 8.dp,
            bottomEnd = 8.dp))
        }

        item{
            Spacer(modifier = Modifier.height(4.dp))
            AnimatedVisibility(visible = themeMode == ThemeMode.Dark) {
            Column {
                SettingsToggle(
                    title = stringResource(R.string.oled_background),
                    description = stringResource(R.string.oled_background_subtitle),
                    checked = pureBlack,
                    onCheckedChange = onPureBlackChange,
                    icon = Icons.Outlined.Contrast,
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
                )
            }
            }
            Spacer(Modifier.height(4.dp))
            SettingsToggle(
                title = stringResource(R.string.dynamic_color_title),
                description = stringResource(R.string.dynamic_color_description),
                checked = themeChoice == AppThemeChoice.Dynamic,
                onCheckedChange = { enabled ->
                    onThemeChoiceChange(
                        if (enabled) AppThemeChoice.Dynamic
                        else AppThemeChoice.Custom
                    )
                },
                icon = Icons.Outlined.Palette,
                shape = RoundedCornerShape(8.dp)
            )

            AnimatedVisibility(visible = themeChoice != AppThemeChoice.Dynamic) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AppThemeChoice.entries
                            .filter { it != AppThemeChoice.Dynamic }
                            .forEach { preset ->
                                val isCustom = preset == AppThemeChoice.Custom
                                val selected = themeChoice == preset

                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (selected) {
                                                MaterialTheme.colorScheme.surfaceContainerHigh
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerLow
                                            }
                                        )
                                        .clickable {
                                            onThemeChoiceChange(preset)
                                            if (isCustom) showColorPicker = true
                                        }
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Surface(
                                        modifier = Modifier.size(32.dp),
                                        shape = CircleShape,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isCustom) {
                                                        Brush.sweepGradient(
                                                            listOf(
                                                                Color.Red,
                                                                Color.Yellow,
                                                                Color.Green,
                                                                Color.Cyan,
                                                                Color.Blue,
                                                                Color.Magenta,
                                                                Color.Red
                                                            )
                                                        )
                                                    } else {
                                                        Brush.linearGradient(
                                                            listOf(
                                                                requireNotNull(preset.primary),
                                                                requireNotNull(preset.primary)
                                                            )
                                                        )
                                                    }
                                                )
                                        )
                                    }
                                }
                            }
                    }
                    Spacer(Modifier.height(4.dp))
                    SettingsActionItem(
                        title = stringResource(R.string.palette_style),
                        summary = paletteStyles.firstOrNull { it.first == paletteStyleName }?.second
                            ?: "Tonal Spot",
                        icon = Icons.Outlined.Colorize,
                        shape = RoundedCornerShape(
                            topStart = 8.dp,
                            topEnd = 8.dp,
                            bottomStart = 8.dp,
                            bottomEnd = 8.dp
                        ),
                        onClick = { paletteExpanded = true }
                    )
                    if (showColorPicker) {
                        ColorChooserDialog(
                            onDismissRequest = { showColorPicker = false },
                            onConfirm = { color ->
                                onCustomSeedChange(color)
                                showColorPicker = false
                            },
                            initialColor = customSeed,
                            withAlpha = false,
                        )
                    }
                }
            }
            AnimatedVisibility(visible = themeChoice != AppThemeChoice.Dynamic) {
                Box() {
                    val itemShapes = listOf(
                        RoundedCornerShape(16.dp, 16.dp, 6.dp, 6.dp),
                        RoundedCornerShape(6.dp),
                        RoundedCornerShape(6.dp),
                        RoundedCornerShape(6.dp, 6.dp, 16.dp, 16.dp)
                    )
                    DropdownMenu(
                        expanded = paletteExpanded,
                        onDismissRequest = { paletteExpanded = false },
                        containerColor = Color.Transparent,
                        shadowElevation = 0.dp,
                        offset = DpOffset(x= 0.dp,y=-16.dp)
                    ) {
                        paletteStyles.forEachIndexed { index, (value, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    onPaletteStyleChange(value)
                                    paletteExpanded = false
                                },
                                modifier = Modifier
                                    .padding(vertical = 2.dp)
                                    .clip(itemShapes[index])
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            SettingsToggle(
                title = stringResource(R.string.hide_sundays_title),
                description = stringResource(R.string.hide_sundays_description),
                checked = showSundays,
                onCheckedChange = { enabled ->
                    showSundays = enabled
                    uprefs.edit()
                        .putBoolean("hide_sundays", enabled)
                        .apply()
                },
                icon = Icons.Outlined.CalendarMonth,
                shape = RoundedCornerShape(size = 8.dp)
            )
        }
        item {
            Spacer(Modifier.height(4.dp))
            SettingsToggle(
                title = stringResource(R.string.notif),
                description = stringResource(R.string.notif_desc),
                checked = notificationsEnabled,
                onCheckedChange = { enabled ->
                    notificationsEnabled = enabled

                    context.getSharedPreferences("notification_prefs", Context.MODE_PRIVATE)
                        .edit {
                            putBoolean("background_updates_enabled", enabled)
                        }

                    if (enabled) {
                        scheduleUpdateChecks(context)
                    } else {
                        WorkManager.getInstance(context)
                            .cancelUniqueWork("school_update_check")
                    }
                },
                icon = Icons.Outlined.Notifications,
                shape = if(notificationsEnabled) {
                    RoundedCornerShape(size = 8.dp)} else {RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 24.dp, bottomEnd = 24.dp)}
            )
            Spacer(Modifier.height(4.dp))
            AnimatedVisibility(visible = notificationsEnabled) {

                val agendaLabel = stringResource(R.string.homework)
                val gradesLabel = stringResource(R.string.grades)
                val notesLabel = stringResource(R.string.notes)

                val options = listOf(
                    ZenithToggleOption(text = agendaLabel, weight = 1f),
                    ZenithToggleOption(text = gradesLabel, weight = 1f),
                    ZenithToggleOption(text = notesLabel, weight = 1f)
                )

                val prefs = remember(context) {
                    context.getSharedPreferences(
                        UpdateSettings.PREFS_NAME,
                        Context.MODE_PRIVATE
                    )
                }
                var showTimeSheet by remember { mutableStateOf(false) }
                var selectedIndices by remember(prefs) {
                    mutableStateOf(
                        buildSet {
                            if (prefs.getBoolean(UpdateSettings.AGENDA_NOTIFICATIONS, true)) add(0)
                            if (prefs.getBoolean(UpdateSettings.GRADE_NOTIFICATIONS, true)) add(1)
                            if (prefs.getBoolean(UpdateSettings.NOTE_NOTIFICATIONS, true)) add(2)
                        }
                    )
                }
                Column() {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(
                            topStart = 8.dp,
                            topEnd = 8.dp,
                            bottomStart = 8.dp,
                            bottomEnd = 8.dp
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    ) {
                        ZenithToggleButtonGroup(
                            options = options,
                            isMultiSelect = true,
                            selectedIndices = selectedIndices,
                            onToggle = { index ->
                                val newSelection = if (index in selectedIndices) {
                                    selectedIndices - index
                                } else {
                                    selectedIndices + index
                                }

                                selectedIndices = newSelection

                                prefs.edit()
                                    .putBoolean(UpdateSettings.AGENDA_NOTIFICATIONS, 0 in newSelection)
                                    .putBoolean(UpdateSettings.GRADE_NOTIFICATIONS, 1 in newSelection)
                                    .putBoolean(UpdateSettings.NOTE_NOTIFICATIONS, 2 in newSelection)
                                    .apply()

                            },
                            size = ZenithButtonSize.Medium,
                            isInsideContainer = true,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    SettingsActionItem(
                        title = stringResource(R.string.background_check_settings_title),
                        summary = stringResource(R.string.background_check_settings_summary),
                        onClick = {showTimeSheet = true},
                        icon = Icons.Outlined.Schedule,
                        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 24.dp, bottomEnd = 24.dp),
                    )
                    Spacer(Modifier.height(4.dp))
                }
                if (showTimeSheet) {
                    TimeBottomSheet(
                        initialMinutes = uprefs.getInt("refresh_minutes",15),
                        onDismiss = { showTimeSheet = false },
                        onSave = { minutes: Int ->
                            uprefs.edit()
                                .putInt("refresh_minutes",minutes)
                            showTimeSheet = false
                        }
                    )
                }
            }
        }
        item {
            PreferenceCategory("Privacy")
            var analyticsEnabled by remember {
                mutableStateOf(prefs.getBoolean("analytics_enabled", true))
            }
            SettingsToggle(
                title = stringResource(R.string.analytics_title),
                description = stringResource(R.string.analytics_description),
                checked = analyticsEnabled,
                onCheckedChange = { enabled ->
                    analyticsEnabled = enabled
                    prefs.edit().putBoolean("analytics_enabled", enabled).apply()
                    FirebaseAnalytics.getInstance(context)
                        .setAnalyticsCollectionEnabled(enabled)
                },
                icon = Icons.Outlined.Analytics,
                shape = RoundedCornerShape(24.dp)
            )

        }
        item {
            PreferenceCategory(stringResource(R.string.app_info))

            val logoShape = remember {
                GenericShape { size, _ ->
                    val materialPath = MaterialShapes.Sunny.toPath()
                    val composePath = materialPath.asComposePath()
                    val matrix = Matrix()
                    matrix.scale(size.width, size.height)
                    composePath.transform(matrix)
                    addPath(composePath)
                }
            }
            var tapCount by remember { mutableIntStateOf(0) }
            var progressToast by remember { mutableStateOf<Toast?>(null) }
            val tapsToUnlock = 7
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(
                            topStart = 24.dp,
                            topEnd = 24.dp,
                            bottomStart = 8.dp,
                            bottomEnd = 8.dp
                        )
                    )
                    .clickable {
                        tapCount++
                        progressToast?.cancel()

                        val tapsLeft = tapsToUnlock - tapCount

                        if (tapsLeft > 0) {
                            val message = "$tapsLeft taps left"


                            progressToast = Toast.makeText(context, message, Toast.LENGTH_SHORT)
                            if (tapsLeft < 4) {progressToast?.show()}
                        } else {
                            progressToast = null
                            tapCount = 0

                            val eggIntent = Intent(Intent.ACTION_MAIN)
                                .addCategory("com.android.internal.category.PLATLOGO")

                            runCatching {
                                context.startActivity(eggIntent)
                            }.onFailure {
                                Toast.makeText(
                                    context,
                                    "Android Easter egg not available",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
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
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = logoShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.mipmap.ic_launcher_foreground),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_name),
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
                                val context = LocalContext.current
                                val versionName = remember {
                                    context.packageManager
                                        .getPackageInfo(context.packageName, 0)
                                        .versionName
                                        .orEmpty()
                                }

                                Text(
                                    text = "v$versionName",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiary,
                                    fontWeight = FontWeight.Bold
                                )

                            }
                        }
                    }
                }
            }
            var requestId by remember { mutableIntStateOf(0) }
            var release by remember { mutableStateOf<GitHubRelease?>(null) }
            var isChecking by remember { mutableStateOf(false) }
            val noUpdatesText = stringResource(R.string.no_updates)
            Spacer(modifier = Modifier.height(4.dp))
            AboutActionCard(
                title = stringResource(R.string.update_check),
                icon = Icons.Outlined.Update,
                shape = RoundedCornerShape(8.dp),
                onClick = {
                    if (!isChecking) {
                        requestId++
                    }
                }
            )

            LaunchedEffect(requestId) {
                if (requestId == 0) return@LaunchedEffect
                isChecking = true
                try {
                    val latest = getLatestRelease()
                    val installedVersion = context.packageManager
                        .getPackageInfo(context.packageName, 0)
                        .versionName
                        .orEmpty()

                    if (latest != null && normalizeVersion(latest.tagName) != normalizeVersion(installedVersion)) {
                        release = latest
                    } else {
                        Toast.makeText(context, noUpdatesText, Toast.LENGTH_SHORT).show()
                    }
                } catch (_: Exception) {

                } finally {
                    isChecking = false
                    requestId = 0
                }
            }
            UpdateChecker(requestId = requestId)
            val uriHandler = LocalUriHandler.current
            Spacer(modifier = Modifier.height(4.dp))
            AboutActionCard(
                title = stringResource(R.string.view_repo),
                icon = Icons.Outlined.Code,
                shape = RoundedCornerShape(8.dp),
                onClick = {
                    uriHandler.openUri(
                        "https://github.com/samusprax/ClassXs"
                    )
                }
            )

            Spacer(modifier = Modifier.height(4.dp))
            AboutActionCard(
                title = "GNU General Public Licence v3.0",
                icon = Icons.Outlined.Description,
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 24.dp, bottomEnd = 24.dp),
                onClick = {
                    uriHandler.openUri("https://github.com/samusprax/ClassXs/blob/main/LICENSE")
                },
                onLongClick = {
                    viewModel.loadSampleGrades()
                    Toast.makeText(context, "Fake grades loaded", Toast.LENGTH_SHORT).show()
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}