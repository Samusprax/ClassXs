package com.samusprax.classeviva


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.samusprax.classeviva.api.login
import com.samusprax.classeviva.api.whoAmI
import com.samusprax.classeviva.ui.navigation.AppBottomBar
import com.samusprax.classeviva.ui.navigation.TopBar
import com.samusprax.classeviva.ui.navigation.navItems
import com.samusprax.classeviva.ui.settings.SettingsScreen
import com.samusprax.classeviva.ui.theme.ClassevivaTheme
import com.samusprax.classeviva.ui.home.*
import kotlinx.coroutines.launch
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.ui.res.stringResource
import androidx.appcompat.app.AppCompatActivity
import com.samusprax.classeviva.data.AgendaViewModel
import com.samusprax.classeviva.data.loaduser
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.activity.viewModels
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.draw.scale
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavController
import kotlin.text.compareTo
import com.samusprax.classeviva.ui.school.SchoolScreen
import kotlinx.coroutines.flow.distinctUntilChanged

enum class ThemeMode { System, Light, Dark }
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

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

            LaunchedEffect(themeMode, pureBlack) {
                prefs.edit()
                    .putString("theme_mode", themeMode.name)
                    .putBoolean("pure_black", pureBlack)
                    .apply()
            }

            val darkTheme = when (themeMode) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }

            ClassevivaTheme(
                darkTheme = darkTheme,
                pureBlack = pureBlack && darkTheme
            ) {
                SchoolApp(
                    themeMode = themeMode,
                    onThemeModeChange = { themeMode = it },
                    pureBlack = pureBlack,
                    onPureBlackChange = { pureBlack = it }
                )
            }
        }
    }
    }

@Composable
fun SchoolApp(viewModel: AgendaViewModel = viewModel(),
              themeMode: ThemeMode,
              onThemeModeChange: (ThemeMode) -> Unit,
              pureBlack: Boolean,
              onPureBlackChange: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    var contentCanScroll by remember(currentRoute) {
        mutableStateOf(false)
    }

    val enterAlwaysBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val pinnedBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val scrollBehavior =
        if (contentCanScroll) enterAlwaysBehavior else pinnedBehavior


    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
        val savedUser = prefs.getString("saved_username", null)
        val savedPass = prefs.getString("saved_password", null)

        if (!savedUser.isNullOrEmpty() && !savedPass.isNullOrEmpty()) {
            try {
                login(savedUser, savedPass)
                val formatter = DateTimeFormatter.ofPattern("yyyyMMdd")
                val today = LocalDate.now()
                viewModel.refreshAgenda(
                    dateFrom = today.minusDays(30).format(formatter),
                    dateTo = today.plusDays(30).format(formatter))
                viewModel.refreshGrades()
            } catch (e: Exception) {
            }
        }
    }
    var hasSavedPassword by remember { mutableStateOf(false) }

    LaunchedEffect(currentRoute) {
        val prefs = context.getSharedPreferences(
            "user_prefs",
            android.content.Context.MODE_PRIVATE
        )
        hasSavedPassword =
            !prefs.getString("saved_password", null).isNullOrBlank()
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopBar(
                currentRoute = currentRoute,
                scrollBehavior = scrollBehavior,
                onBack = { navController.popBackStack() },
                actions = {
                    Box(contentAlignment = Alignment.CenterEnd) {

                        AnimatedContent(
                            targetState = when {

                                currentRoute=="home" || currentRoute=="settings"||currentRoute=="school" -> "user"
                                else -> "none"
                            },
                            transitionSpec = {
                                (fadeIn(animationSpec = spring(stiffness = Spring.StiffnessLow)) +
                                        scaleIn(initialScale = 0.92f, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow)) +
                                        slideInHorizontally(initialOffsetX = { it / 2 }, animationSpec = spring(stiffness = Spring.StiffnessLow)))
                                    .togetherWith(
                                        fadeOut(animationSpec = spring(stiffness = Spring.StiffnessLow)) +
                                                scaleOut(targetScale = 0.92f) +
                                                slideOutHorizontally(targetOffsetX = { it / 2 }, animationSpec = spring(stiffness = Spring.StiffnessLow))
                                    )
                            },
                            label = "RightActionsContent"
                        ) { state ->
                            when (state) {
                                "user" -> {
                                    BadgedBox(
                                        modifier = Modifier.padding(end = 12.dp),
                                        badge = {
                                            if (!hasSavedPassword) {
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
                                                //.padding(end = 12.dp)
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

                            }
                        }    }        }
            )
        },
        bottomBar = {
            AppBottomBar(
                showBottomBar = currentRoute!="account",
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

                val isTargetDeep =
                    targetRoute == "account"
                val isInitialDeep =
                    initialRoute == "account"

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

                val isTargetDeep =
                    targetRoute == "account"

                val isInitialDeep =
                    initialRoute == "account"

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
                HomeScreen(
                    contentPadding = contentPadding,
                    viewModel=viewModel,
                    onCanScrollChange = { route, canScroll ->
                        if (route == currentRoute) {
                            contentCanScroll = canScroll
                        }
                    }
                )
            }
            composable("school") {
                SchoolScreen(
                    contentPadding = contentPadding,
                    navController = navController,
                    viewModel=viewModel,
                    onCanScrollChange = { route, canScroll ->
                        if (route == currentRoute) {
                            contentCanScroll = canScroll
                        }
                    }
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
                    onCanScrollChange = { route, canScroll ->
                        if (route == currentRoute) {
                            contentCanScroll = canScroll
                        }
                    }
                )
            }
            composable("account") {
                AccountScreen(
                    contentPadding = contentPadding,
                    viewModel=viewModel,
                    onCanScrollChange = { route, canScroll ->
                        if (route == currentRoute) {
                            contentCanScroll = canScroll
                        }
                    }
                )
            }
        }
    }
}


@Composable
fun AccountScreen(contentPadding: PaddingValues,
                  viewModel: AgendaViewModel,
                  onCanScrollChange: (String, Boolean) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE) }
    var username by remember { mutableStateOf(prefs.getString("saved_username", "") ?: "") }
    var password by remember { mutableStateOf(prefs.getString("saved_password", "") ?: "") }
    var message by remember { mutableStateOf<String?>("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.canScrollForward || listState.canScrollBackward
        }
            .distinctUntilChanged()
            .collect { canScroll ->
            onCanScrollChange("account", canScroll)
        }
    }
    LazyColumn(state = listState) {
        item{Column(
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

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            val loginSuccessful = stringResource(R.string.login_successful)
            val loginFailed = stringResource(R.string.login_failed)

            Button(
                onClick = {
                    scope.launch {
                        isLoading = true
                        try {
                            login(username, password)
                            val formatter = DateTimeFormatter.ofPattern("yyyyMMdd")
                            val today = LocalDate.now()
                            viewModel.refreshAgenda(
                                dateFrom = today.minusDays(30).format(formatter),
                                dateTo = today.plusDays(30).format(formatter)
                            )
                            message = loginSuccessful

                            prefs.edit()
                                .putString("saved_username", username)
                                .putString("saved_password", password)
                                .putBoolean("is_logged", true)
                                .apply()
                        } catch (e: Exception) {
                            message = loginFailed
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = username.isNotBlank() &&
                        password.isNotBlank() &&
                        !isLoading
            ) {
                Text(
                    if (isLoading) stringResource(R.string.logging_in)
                    else stringResource(R.string.log_in)
                )
            }
            Text(message.toString())

        }}
        }
    }








@Composable
fun TestScreen() {
    var output by remember { mutableStateOf("") }
    var output2 by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp)
    ) {
        Button(
            onClick = {
                scope.launch {
                    output = try {
                        login("redacted", "redacted").toString()
                    } catch (e: Exception) {
                        e.message ?: "Login failed"
                    }
                }
            }
        ) {
            Text("Log in")
        }

        Text(output)

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                scope.launch {
                    output2 = try {
                        whoAmI().toString()
                    } catch (e: Exception) {
                        e.message ?: "whoami request failed"
                    }
                }
            }
        ) {
            Text("Who am I?")
        }

        Text(output2)
    }
}

