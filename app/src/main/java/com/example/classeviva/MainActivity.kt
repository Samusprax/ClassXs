package com.example.classeviva

import androidx.compose.foundation.rememberScrollState
import com.example.classeviva.ui.settings.SettingScreen
import android.accounts.Account
import android.annotation.SuppressLint
import com.example.classeviva.api.*
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.classeviva.ui.theme.ClassevivaTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.*
import androidx.compose.material3.Surface
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import com.example.classeviva.api.whoAmI
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape

import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer

import androidx.compose.ui.unit.dp
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable

import androidx.compose.foundation.interaction.collectIsPressedAsState

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon


import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple

import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember


import androidx.compose.ui.draw.clip

import androidx.compose.ui.graphics.graphicsLayer


import androidx.compose.ui.unit.dp
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import com.example.classeviva.data.AgendaViewModel
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.Text

import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.getValue
import kotlinx.serialization.Serializable

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.classeviva.data.Homework


import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.wear.compose.foundation.lazy.verticalNegativePadding
import com.example.classeviva.data.loaduser
import com.example.classeviva.ui.homework.HomeworkScreen
import com.example.classeviva.ui.navigation.AppBottomBar
import com.example.classeviva.ui.navigation.TopBar
import com.example.classeviva.ui.navigation.navItems
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ClassevivaTheme(
                darkTheme = isSystemInDarkTheme()){
                SchoolApp()
            }
        }
    }
}

@Composable
fun SchoolApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
        val savedUser = prefs.getString("saved_username", null)
        val savedPass = prefs.getString("saved_password", null)

        if (!savedUser.isNullOrEmpty() && !savedPass.isNullOrEmpty()) {
            try {
                login(savedUser, savedPass)
            } catch (e: Exception) {
            }
        }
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
                                    IconButton(
                                        onClick = { navController.navigate("account") },
                                        modifier = Modifier.padding(end = 12.dp).size(48.dp).clip(CircleShape)
                                    ) { Icon(
                                                imageVector = Icons.Outlined.AccountCircle,
                                                contentDescription = "User Profile",
                                                modifier = Modifier.size(24.dp)
                                            )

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
            modifier = Modifier.fillMaxSize()
        ) {
            composable("home") {
                HomeScreen(contentPadding = contentPadding)
            }
            composable("school") {
                SchoolScreen()
            }
            composable("settings") {
                SettingsScreen()
            }
            composable("account") {
                AccountScreen()
            }
        }
    }
}

@Composable
fun HomeScreen(contentPadding: PaddingValues,viewModel: AgendaViewModel = viewModel()) {

        var studentId by remember { mutableStateOf("") }
        val scope = rememberCoroutineScope()
        var isRefreshing by remember { mutableStateOf(false) }

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            modifier = Modifier.fillMaxSize(),
            onRefresh = {
                scope.launch {
                    isRefreshing = true
                    try {

                        val id = loaduser().toString()
                        studentId = id

                        val formatter = DateTimeFormatter.ofPattern("yyyyMMdd")
                        val today = LocalDate.now()
                        val dateFrom = today.minusDays(30).format(formatter)
                        val dateTo = today.plusDays(30).format(formatter)

                        viewModel.refreshAgenda(
                            studentId = id,
                            dateFrom = dateFrom,
                            dateTo = dateTo
                        )
                    } catch (e: Exception) {
                    } finally {
                        isRefreshing = false
                    }
                }
            }
        ) {
        HomeworkScreen(
            viewModel = viewModel,
            agenda = viewModel.agenda,
            contentPadding = contentPadding
        )
    }

}

@Composable
fun SchoolScreen() {
    Text("School screen")
}

@Composable
fun SettingsScreen() {
    SettingScreen()
}
@Composable
fun AccountScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE) }
    var username by remember {
        mutableStateOf(prefs.getString("saved_username", "") ?: "")
    }
    var password by remember {
        mutableStateOf(prefs.getString("saved_password", "") ?: "")
    }

    var message by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalNegativePadding(-50.dp)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Account", style = MaterialTheme.typography.headlineSmall)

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

        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    message = null
                    try {
                        login(username, password)

                        prefs.edit().apply {
                            putString("saved_username", username)
                            putString("saved_password", password)
                            putBoolean("is_logged", true)
                            apply()
                        }

                        message = "Login riuscito"
                    } catch (e: Exception) {
                        message = "Login fallito. Riprova."
                    } finally {
                        isLoading = false
                    }
                }
            },
            enabled = username.isNotBlank() && password.isNotBlank() && !isLoading
        ) {
            Text("Accedi")
        }

        message?.let { Text(it) }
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

@Preview(showBackground = true)
@Composable
fun HomeworkScreenPreview() {
    ClassevivaTheme {

        SchoolApp()
    }
}

