package com.samusprax.classeviva

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeveloperMode
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Filter
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Login
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.remote.creation.dsl.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import com.materialkolor.PaletteStyle
import com.samusprax.classeviva.api.Cookies
import com.samusprax.classeviva.api.login
import com.samusprax.classeviva.api.whoAmI
import com.samusprax.classeviva.data.AgendaViewModel
import com.samusprax.classeviva.data.CredentialCipher
import com.samusprax.classeviva.data.scheduleUpdateChecks
import com.samusprax.classeviva.ui.components.UpdateChecker
import com.samusprax.classeviva.ui.components.ZenithButtonSize
import com.samusprax.classeviva.ui.components.ZenithButtonType
import com.samusprax.classeviva.ui.components.ZenithButtonWeighted
import com.samusprax.classeviva.ui.components.ZenithGroupedButton
import com.samusprax.classeviva.ui.components.openChatGPTWithHomework
import com.samusprax.classeviva.ui.home.HomeScreen
import com.samusprax.classeviva.ui.navigation.AppBottomBar
import com.samusprax.classeviva.ui.navigation.TopBar
import com.samusprax.classeviva.ui.navigation.navItems
import com.samusprax.classeviva.ui.school.GradesScreen
import com.samusprax.classeviva.ui.school.SchoolScreen
import com.samusprax.classeviva.ui.settings.SettingsScreen
import com.samusprax.classeviva.ui.theme.ClassevivaTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.coroutines.cancellation.CancellationException
import com.samusprax.classeviva.ui.theme.AppThemeChoice
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private val notificationDate = mutableStateOf<LocalDate?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent(intent)
        scheduleUpdateChecks(applicationContext)
        setContent {
            val context = LocalContext.current
            val prefs = remember {
                context.getSharedPreferences("user_prefs", MODE_PRIVATE)
            }

            var themeMode by remember {
                mutableStateOf(
                    runCatching {
                        ThemeMode.valueOf(
                            prefs.getString("theme_mode", ThemeMode.System.name)!!
                        )
                    }.getOrDefault(ThemeMode.System)
                )
            }

            var pureBlack by remember {
                mutableStateOf(prefs.getBoolean("pure_black", false))
            }

            var themeChoice by remember {
                mutableStateOf(
                    runCatching {
                        AppThemeChoice.valueOf(
                            prefs.getString("theme_choice", AppThemeChoice.Dynamic.name)!!
                        )
                    }.getOrDefault(AppThemeChoice.Dynamic)
                )
            }

            var customSeed by remember {
                mutableStateOf(
                    colorFromPreferenceHex(prefs.getString("custom_seed", null))
                )
            }

            var paletteStyleName by remember {
                mutableStateOf(prefs.getString("palette_style", "TonalSpot") ?: "TonalSpot")
            }

            val paletteStyle = when (paletteStyleName) {
                "Vibrant" -> PaletteStyle.Vibrant
                "Expressive" -> PaletteStyle.Expressive
                "Rainbow" -> PaletteStyle.Rainbow
                else -> PaletteStyle.TonalSpot
            }

            LaunchedEffect(themeMode, pureBlack, themeChoice, customSeed, paletteStyleName) {
                prefs.edit()
                    .putString("theme_mode", themeMode.name)
                    .putBoolean("pure_black", pureBlack)
                    .putString("theme_choice", themeChoice.name)
                    .putString("custom_seed", customSeed.toPreferenceHex())
                    .putString("palette_style", paletteStyleName)
                    .apply()
            }


            val viewModel: AgendaViewModel = viewModel()
            viewModel.loadSavedAgenda()

            val darkTheme = when (themeMode) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }

            ClassevivaTheme(
                darkTheme = darkTheme,
                pureBlack = pureBlack && darkTheme,
                choice = themeChoice,
                customSeed = customSeed,
                paletteStyle = paletteStyle,
            ) {
                SchoolApp(
                    viewModel = viewModel,
                    themeMode = themeMode,
                    onThemeModeChange = { themeMode = it },
                    pureBlack = pureBlack,
                    onPureBlackChange = { pureBlack = it },
                    themeChoice = themeChoice,
                    onThemeChoiceChange = { themeChoice = it },
                    customSeed = customSeed,
                    onCustomSeedChange = { customSeed = it },
                    paletteStyleName = paletteStyleName,
                    onPaletteStyleChange = { paletteStyleName = it },
                    notificationDate = notificationDate.value,
                    onNotificationDateConsumed = { notificationDate.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        cancelTappedNotification(intent)

        val dateText = intent?.getStringExtra("selectedDate")
            ?: intent?.data?.getQueryParameter("selectedDate")

        notificationDate.value = dateText
            ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    }

    private fun cancelTappedNotification(intent: Intent?) {
        val id = intent?.getIntExtra("notification_id", -1) ?: -1
        if (id != -1) {
            NotificationManagerCompat.from(this).cancel(id)
        }
    }
    private fun Color.toPreferenceHex(): String =
        String.format(Locale.US, "#%08X", toArgb())

    private fun colorFromPreferenceHex(value: String?): Color =
        runCatching {
            value?.removePrefix("#")?.toLong(16)?.let { Color(it.toInt()) }
        }.getOrNull() ?: Color(0xFF6750A4)
}
enum class ThemeMode { System, Light, Dark }

@Composable
fun SchoolApp(
    viewModel: AgendaViewModel,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    pureBlack: Boolean,
    onPureBlackChange: (Boolean) -> Unit,
    notificationDate : LocalDate?,
    onNotificationDateConsumed: () -> Unit,
    themeChoice: AppThemeChoice,
    customSeed: Color,
    onCustomSeedChange: (Color) -> Unit,
    paletteStyleName: String,
    onPaletteStyleChange: (String) -> Unit,
    onThemeChoiceChange: (AppThemeChoice) -> Unit,
    ) {
    val cipher = remember { CredentialCipher() }
    val navController = rememberNavController()
    val context = LocalContext.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val enterAlwaysScrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val pinnedScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val periods = viewModel.grades
        .mapNotNull { it.periodDesc?.takeIf(String::isNotBlank) }
        .distinct()
    var selectedPeriod by remember(viewModel.grades) {
        mutableStateOf(
            viewModel.grades
                .filter { !it.periodDesc.isNullOrBlank() }
                .maxByOrNull { it.periodPos ?: Int.MIN_VALUE }
                ?.periodDesc
        )
    }
    val scrollBehavior = if ( currentRoute == "account"|| currentRoute == "grades/{state}") pinnedScrollBehavior else enterAlwaysScrollBehavior
    var showPeriodMenu by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(LocalDate.now().plusDays(1)) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isEditMode by remember { mutableStateOf(false) }
    val gradesState = navBackStackEntry?.arguments?.getString("state")

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    UpdateChecker(1)
    LaunchedEffect(currentRoute) {
        scrollBehavior.state.heightOffset = 0f
        scrollBehavior.state.contentOffset = 0f
    }
    var loggedIn by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        val tag = "AuthSync"

        val prefs = context.getSharedPreferences(
            "user_prefs",
            Context.MODE_PRIVATE
        )
        val savedUser = prefs.getString("saved_username", null)?.let {
            runCatching { cipher.decrypt(it) }.onFailure { err ->
                Log.e(tag, "Failed decrypting saved_username", err)
            }.getOrNull()
        }
        val savedPass = prefs.getString("saved_password", null)?.let {
            runCatching { cipher.decrypt(it) }.onFailure { err ->
                Log.e(tag, "Failed decrypting saved_password", err)
            }.getOrNull()
        }

            if (!savedUser.isNullOrEmpty() && !savedPass.isNullOrEmpty()) {
                try {
                    login(savedUser, savedPass)
                    loggedIn = true
                    val formatter = DateTimeFormatter.ofPattern("yyyyMMdd")
                    val today = LocalDate.now()
                    viewModel.refreshAgenda(
                        dateFrom = today.minusDays(7).format(formatter),
                        dateTo = today.plusDays(14).format(formatter)
                    )
                    viewModel.refreshUser()
                    viewModel.refreshGrades()
                    viewModel.refreshNotes()
                    viewModel.refreshAbsences()
                } catch (e: Exception) {
                    loggedIn = false
                }
            }
        }
    LaunchedEffect(Unit) {
        try {
            whoAmI()
            val formatter = DateTimeFormatter.ofPattern("yyyyMMdd")
            val today = LocalDate.now()
            viewModel.refreshAgenda(
                dateFrom = today.minusDays(7).format(formatter),
                dateTo = today.plusDays(14).format(formatter)
            )
            viewModel.refreshUser()
            viewModel.refreshGrades()
            viewModel.refreshNotes()
            viewModel.refreshAbsences()
            loggedIn = true
        } catch (e: Exception) {
            loggedIn = false
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.toEpochDay() * 86_400_000L
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        selectedDate = LocalDate.ofEpochDay(millis / 86_400_000L)
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
    var showWebView by remember { mutableStateOf(false) }
    var screenCanScroll by remember { mutableStateOf(false) }
    Scaffold(
        modifier = Modifier.then(
            if (screenCanScroll) {
                Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
            } else {
                Modifier
            }
        ),
        topBar = {
            TopBar(
                currentRoute = currentRoute,
                navController = navController,
                scrollBehavior = scrollBehavior,
                onBack = { navController.popBackStack() },
                actions = {
                    Box(contentAlignment = Alignment.CenterEnd) {
                        AnimatedContent(
                            targetState = when {
                                currentRoute in listOf("home", "settings", "school") -> "user"
                                currentRoute == "account" && showWebView -> "close"
                                currentRoute == "grades/{state}" && gradesState == "Grades" -> "filter"
                                else -> "none"
                            },
                            transitionSpec = {
                                (fadeIn(animationSpec = spring(stiffness = Spring.StiffnessLow)) +
                                        scaleIn(
                                            initialScale = 0.92f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessLow
                                            )
                                        ) +
                                        slideInHorizontally(
                                            initialOffsetX = { it / 2 },
                                            animationSpec = spring(stiffness = Spring.StiffnessLow)
                                        ))
                                    .togetherWith(
                                        fadeOut(animationSpec = spring(stiffness = Spring.StiffnessLow)) +
                                                scaleOut(targetScale = 0.92f) +
                                                slideOutHorizontally(
                                                    targetOffsetX = { it / 2 },
                                                    animationSpec = spring(stiffness = Spring.StiffnessLow)
                                                )
                                    )
                            },
                            label = "RightActionsContent"
                        ) { state ->
                            when (state) {
                                "user" -> {
                                    BadgedBox(
                                        modifier = Modifier.padding(end = 12.dp),
                                        badge = {
                                            if (!loggedIn) {
                                                Badge(
                                                    modifier = Modifier.size(8.dp),
                                                    containerColor = Color.Red
                                                )
                                            }
                                        }
                                    ) {
                                        IconButton(
                                            onClick = { navController.navigate("account") },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.AccountCircle,
                                                contentDescription = "User Profile",
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }
                                "close" -> {
                                    IconButton(
                                        onClick = { showWebView = false },
                                        modifier = Modifier.padding(end = 12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Close web view"
                                        )
                                    }
                                }

                                "filter" -> {
                                    IconButton(
                                        onClick = { showPeriodMenu = true },
                                        modifier = Modifier.padding(end = 12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.FilterAlt,
                                            contentDescription = "Filter grades"
                                        )
                                    }
                                }

                                "none" -> Unit
                            }
                        }
                        DropdownMenu(
                            expanded = showPeriodMenu,
                            onDismissRequest = { showPeriodMenu = false },
                            containerColor = Color.Transparent,
                            shadowElevation = 0.dp,
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.all)) },
                                onClick = {
                                    selectedPeriod = null
                                    showPeriodMenu = false
                                },
                                modifier = Modifier
                                    .padding(vertical = 2.dp)
                                    .clip(RoundedCornerShape(16.dp, 16.dp, 6.dp, 6.dp))
                                    .background(
                                        if (selectedPeriod == null) {
                                            MaterialTheme.colorScheme.surfaceContainerHighest
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHigh
                                        }
                                    )
                            )

                            periods.forEach { period ->
                                DropdownMenuItem(
                                    text = { Text(period) },
                                    onClick = {
                                        selectedPeriod = period
                                        showPeriodMenu = false
                                    },
                                    modifier = Modifier
                                        .padding(vertical = 2.dp)
                                        .clip(RoundedCornerShape(6.dp, 6.dp, 6.dp, 6.dp))
                                        .background(
                                            if (selectedPeriod == period) {
                                                MaterialTheme.colorScheme.surfaceContainerHighest
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerHigh
                                            }
                                        )
                                )
                            }
                        }
                        IconButton(
                            onClick = {viewModel.loadSampleGrades()},
                            modifier = Modifier.padding(end = 48.dp)
                        ) {                                             // this is for testing
                            Icon(
                                imageVector = Icons.Outlined.DeveloperMode,
                                contentDescription = ""
                            )
                        }
                    }
                },
                navigationIcon = {
                    AnimatedContent(
                        targetState = currentRoute,
                        transitionSpec = {
                            (fadeIn(animationSpec = spring(stiffness = Spring.StiffnessLow)) +
                                    scaleIn(
                                        initialScale = 0.92f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                            stiffness = Spring.StiffnessLow
                                        )
                                    ) +
                                    slideInHorizontally(
                                        initialOffsetX = { -it / 2 },
                                        animationSpec = spring(stiffness = Spring.StiffnessLow)
                                    ))
                                .togetherWith(
                                    fadeOut(animationSpec = spring(stiffness = Spring.StiffnessLow)) +
                                            scaleOut(targetScale = 0.92f) +
                                            slideOutHorizontally(
                                                targetOffsetX = { -it / 2 },
                                                animationSpec = spring(stiffness = Spring.StiffnessLow)
                                            )
                                )
                        },
                        label = "LeftActionsContent"
                    ) { route ->
                        when (route) {
                            "home" -> {
                                IconButton(
                                    onClick = { showDatePicker = true },
                                    modifier = Modifier.padding(start = 12.dp)
                                ) {
                                    Icon(Icons.Default.Event, contentDescription = "Open menu")
                                }
                            }
                            "school" -> {
                                IconButton(
                                    onClick = { isEditMode = !isEditMode },
                                    modifier = Modifier.padding(start = 12.dp)
                                ) {
                                    Icon(if(isEditMode) {Icons.Default.Check} else {Icons.Default.Edit}, contentDescription = "Open menu")
                                }
                            }
                        }
                    }
                },
                userName = viewModel.user?.nome
                    ?.lowercase()
                    ?.replaceFirstChar { it.uppercase() }
                    ?: stringResource(R.string.user)
            )
        },
        bottomBar = {
            AppBottomBar(
                showBottomBar = currentRoute != "account" && currentRoute != "grades/{state}",
                navController = navController,
                navBackStackEntry = navBackStackEntry,
                activeTabRoute = currentRoute,
                navItems = navItems
            )
        }
    ) { contentPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.fillMaxSize(),
            enterTransition = {
                val initialRoute = initialState.destination.route
                val targetRoute = targetState.destination.route

                val isTargetDeep = targetRoute == "account" || targetRoute == "grades/{state}"

                val animationSpec = spring<IntOffset>(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )

                if (isTargetDeep) {
                    slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = animationSpec
                    ) + fadeIn()
                } else {
                    val initialIndex = navItems.indexOfFirst { it.route == initialRoute }
                    val targetIndex = navItems.indexOfFirst { it.route == targetRoute }

                    if (targetIndex > initialIndex && initialIndex != -1) {
                        slideInHorizontally(
                            initialOffsetX = { it },
                            animationSpec = animationSpec
                        ) + fadeIn()
                    } else {
                        slideInHorizontally(
                            initialOffsetX = { -it },
                            animationSpec = animationSpec
                        ) + fadeIn()
                    }
                }
            },
            exitTransition = {
                val initialRoute = initialState.destination.route
                val targetRoute = targetState.destination.route

                val isTargetDeep = targetRoute == "account" || targetRoute == "grades/{state}"
                val isInitialDeep = initialRoute == "account" || initialRoute == "grades/{state}"

                val animationSpec = spring<IntOffset>(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessLow
                )

                if (isTargetDeep) {
                    slideOutHorizontally(
                        targetOffsetX = { -it / 3 },
                        animationSpec = animationSpec
                    ) + fadeOut()
                } else if (isInitialDeep) {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = animationSpec
                    ) + fadeOut()
                } else {
                    val initialIndex = navItems.indexOfFirst { it.route == initialRoute }
                    val targetIndex = navItems.indexOfFirst { it.route == targetRoute }

                    if (targetIndex > initialIndex) {
                        slideOutHorizontally(
                            targetOffsetX = { -it / 3 },
                            animationSpec = animationSpec
                        ) + fadeOut()
                    } else {
                        slideOutHorizontally(
                            targetOffsetX = { it / 3 },
                            animationSpec = animationSpec
                        ) + fadeOut()
                    }
                }
            },
            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -it / 3 },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ) + fadeIn()
            },
            popExitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ) + fadeOut()
            }
        ) {
            composable("home") {
                LaunchedEffect(notificationDate) {
                    notificationDate?.let { date ->
                        selectedDate = date
                        onNotificationDateConsumed()
                    }
                }
                LaunchedEffect(selectedDate) {
                    scrollBehavior.state.heightOffset = 0f
                    scrollBehavior.state.contentOffset = 0f
                }
                HomeScreen(
                    contentPadding = contentPadding,
                    onCanScrollChange = { screenCanScroll = it },
                    viewModel = viewModel,
                    selectedDate = selectedDate,
                    onSelectedDateChange = { selectedDate = it }
                )
            }
            composable("school") {
                SchoolScreen(
                    contentPadding = contentPadding,
                    navController = navController,
                    viewModel = viewModel,
                    isEditMode = isEditMode,
                    onCanScrollChange = {screenCanScroll = it}
                )
            }
            composable("settings") {
                SettingsScreen(
                    contentPadding = contentPadding,
                    navController = navController,
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    pureBlack = pureBlack,
                    onPureBlackChange = onPureBlackChange,
                    onCanScrollChange = {screenCanScroll = it},
                    themeChoice = themeChoice,
                    onThemeChoiceChange = onThemeChoiceChange,
                    customSeed = customSeed,
                    onCustomSeedChange = onCustomSeedChange,
                    paletteStyleName = paletteStyleName,
                    onPaletteStyleChange = onPaletteStyleChange
                )
            }
            composable("account") {
                AccountScreen(
                    contentPadding = contentPadding,
                    onLoggedIn = {loggedIn = true},
                    showWebView = showWebView,
                    onShowWebViewChange = { showWebView = it }
                )
            }
            composable(
                route = "grades/{state}",
                deepLinks = listOf(
                    navDeepLink { uriPattern = "schoolapp://grades/{state}" }
                )
            ) { backStackEntry ->
                val state = backStackEntry.arguments?.getString("state") ?: "Grades"

                GradesScreen(
                    viewModel = viewModel,
                    contentPadding = contentPadding,
                    state = state,
                    selectedPeriod = selectedPeriod
                )
            }
        }
    }
}

@Composable
fun AccountScreen(
    contentPadding: PaddingValues,
    onLoggedIn: () -> Unit,
    showWebView: Boolean,
    onShowWebViewChange: (Boolean) -> Unit
) {
    val cipher = remember { CredentialCipher() }
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences(
            "user_prefs",
            Context.MODE_PRIVATE
        )
    }
    var username by remember {
        mutableStateOf(
            prefs.getString("saved_username", "")
                ?.takeIf { it.isNotBlank() }
                ?.let { runCatching { cipher.decrypt(it) }.getOrDefault(it) }
                ?: ""
        )
    }
    var password by remember {
        mutableStateOf(
            prefs.getString("saved_password", "")
                ?.takeIf { it.isNotBlank() }
                ?.let { runCatching { cipher.decrypt(it) }.getOrDefault("") }
                ?: ""
        )
    }
    var message by remember { mutableStateOf<String?>("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    if (showWebView) {
        Column(modifier = Modifier.padding(top = contentPadding.calculateTopPadding())) {
            PortalWebView(
                url = "https://web.spaggiari.eu/home/app/default/loginsp.php?act=spidLogin",
                headers = mapOf(
                    "Referer" to "https://web.spaggiari.eu/home/app/default/login.php"
                )
            )
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            var passwordVisible by remember { mutableStateOf(false) }

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Outlined.VisibilityOff
                            } else {
                                Icons.Outlined.Visibility
                            },
                            contentDescription = if (passwordVisible) {
                                "Hide password"
                            } else {
                                "Show password"
                            }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            val loginSuccessful = stringResource(R.string.login_successful)
            val loginFailed = stringResource(R.string.login_failed)

            ZenithGroupedButton(size = ZenithButtonSize.ExtraLarge) {
                ZenithButtonWeighted(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            try {
                                login(username, password)
                                message = loginSuccessful
                                onLoggedIn
                                prefs.edit()
                                    .putString("saved_username", cipher.encrypt(username))
                                    .putString("saved_password", cipher.encrypt(password))
                                    .apply()
                            } catch (_: Exception) {
                                message = loginFailed
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    weight = 1f,
                    text = if (isLoading) stringResource(R.string.logging_in)
                    else stringResource(R.string.log_in),
                    type = ZenithButtonType.Filled,
                    size = ZenithButtonSize.ExtraLarge,
                    isFirst = true,
                    isLast = false,
                    enabled = username.isNotBlank() &&
                            password.isNotBlank() &&
                            !isLoading,
                )

                ZenithButtonWeighted(
                    onClick = { onShowWebViewChange(true) },
                    weight = 1.5f,
                    text = stringResource(R.string.login_cie),
                    icon = Icons.Outlined.Login,
                    type = ZenithButtonType.Filled,
                    size = ZenithButtonSize.ExtraLarge,
                    isFirst = false,
                    isLast = true,
                    containerColor = Color(0xFF0066CC),
                    contentColor = Color.White
                )
            }
            Text(message.toString())
        }
    }
}
@Composable
fun PortalWebView(
    url: String,
    headers: Map<String, String> = emptyMap(),
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = true
                Cookies.setAcceptCookie(true)
                loadUrl(url, headers)
            }
        }
    )
}