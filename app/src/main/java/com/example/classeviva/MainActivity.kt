package com.example.classeviva

import androidx.compose.foundation.rememberScrollState
import com.example.classeviva.ui.settings.SettingScreen
import android.accounts.Account
import android.annotation.SuppressLint
import com.example.classeviva.api.*
import android.os.Bundle
import android.provider.Settings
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.classeviva.data.loaduser
import com.example.classeviva.ui.homework.HomeworkScreen
import com.example.classeviva.ui.navigation.AppBottomBar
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


private data class Tab(
    val route: String,
    val label: String,
    val icon: ImageVector
)
@Composable
fun SchoolApp() {
    val navController = rememberNavController()

    // Recupera l'entry corrente e la rotta attiva
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            AppBottomBar(
                showBottomBar = true, // Metti a false se vuoi nasconderla condizionatamente
                navController = navController,
                navBackStackEntry = navBackStackEntry,
                activeTabRoute = currentRoute,
                navItems = navItems // Assicurati di importare o definire navItems nel file principale
            )
        }
    ) { contentPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(top = contentPadding.calculateTopPadding())
        ) {
            composable("home") {
                HomeScreen(
                    Account = { navController.navigate("account") }
                )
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
//@Composable
//fun SchoolApp() {
//    val navController = rememberNavController()
//
//    val tabs = listOf(
//        Tab("home", "Home", Icons.Default.Home),
//        Tab("school", "School", Icons.Default.School),
//        Tab("settings", "Settings", Icons.Default.Settings)
//    )
//
//
//    Scaffold(
//        bottomBar = {
//            val backStackEntry by navController.currentBackStackEntryAsState()
//            val currentRoute = backStackEntry?.destination?.route
//
//            NavigationBar(
//                modifier = Modifier
//                    .padding(horizontal = 24.dp, vertical = 12.dp)
//                    .clip(RoundedCornerShape(28.dp)),
//                containerColor = MaterialTheme.colorScheme.surfaceContainer
//            ) {
//                tabs.forEach { tab ->
//                    NavigationBarItem(
//                        selected = currentRoute == tab.route,
//                        onClick = {
//                            navController.navigate(tab.route) {
//                                popUpTo(navController.graph.findStartDestination().id) {
//                                    saveState = true
//                                }
//                                launchSingleTop = true
//                                restoreState = true
//                            }
//                        },
//                        icon = {
//                            Icon(
//                                imageVector = tab.icon,
//                                contentDescription = tab.label
//                            )
//                        },
//                        label = { Text(tab.label) }
//                    )
//                }
//            }
//        }
//    ) { contentPadding ->
//        NavHost(
//            navController = navController,
//            startDestination = "home",
//            modifier = Modifier.padding(top=contentPadding.calculateTopPadding())
//        ) {
//            composable("home") {
//                HomeScreen(
//                    Account = { navController.navigate("account") }
//                )
//            }
//            composable("school") {
//                SchoolScreen()
//            }
//            composable("settings") {
//                SettingsScreen()
//            }
//            composable("account") {
//                AccountScreen()
//            }
//        }
//    }
//}

@Composable
fun HomeScreen(Account: () -> Unit,viewModel: AgendaViewModel = viewModel()) {

        var output by remember { mutableStateOf("") }
        var studentId by remember { mutableStateOf("") }
        val scope = rememberCoroutineScope()
        var isRefreshing by remember { mutableStateOf(false) }
        val scrollState = rememberScrollState()

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                scope.launch {
                    isRefreshing = true
                    try {
                        login("S13082477W", "Classequinta1.").toString()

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
            agenda = viewModel.agenda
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
    //Text("Settings screen")
}
@Composable
fun AccountScreen() {
    Text("hello")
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

