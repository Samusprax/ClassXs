package com.example.classeviva.ui.navigation


import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

// Modello dati per le voci della barra (puoi posizionarlo fuori o dentro il file)
data class ScreenItem(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

// La lista degli item corrispondente alle tue tab (Home, School, Settings)
val navItems = listOf(
    ScreenItem(
        route = "home",
        title = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    ScreenItem(
        route = "school",
        title = "School",
        selectedIcon = Icons.Filled.School,
        unselectedIcon = Icons.Outlined.School
    ),
    ScreenItem(
        route = "settings",
        title = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppBottomBar(
    showBottomBar: Boolean,
    navController: NavController,
    navBackStackEntry: androidx.navigation.NavBackStackEntry?,
    activeTabRoute: String?,
    navItems: List<ScreenItem>
) {
    AnimatedVisibility(
        visible = showBottomBar,
        modifier = Modifier.fillMaxWidth(),
        enter = slideInVertically(initialOffsetY = { it }) + expandVertically(expandFrom = Alignment.Top),
        exit = slideOutVertically(targetOffsetY = { it }) + shrinkVertically(shrinkTowards = Alignment.Top)
    ) {
        val currentDestination = navBackStackEntry?.destination
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 36.dp),
            contentAlignment = Alignment.Center
        ) {
            HorizontalFloatingToolbar(
                expanded = true,
                modifier = Modifier
                    .animateContentSize()
                    .height(68.dp),
                shape = RoundedCornerShape(100),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                    toolbarContainerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                navItems.forEach { screen ->
                    val selected = activeTabRoute == screen.route
                    ShortNavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (currentDestination?.route != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            val extraHeight by animateDpAsState(
                                targetValue = if (selected) 16.dp else 0.dp,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessLow
                                ),
                                label = "indicatorHeight"
                            )
                            Box(
                                modifier = Modifier.height(26.dp + extraHeight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                                    contentDescription = screen.title,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        },
                        label = {
                            AnimatedVisibility(
                                visible = selected,
                                enter = fadeIn() + slideInHorizontally(
                                    initialOffsetX = { -15 },
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessLow
                                    )
                                ) + expandHorizontally(expandFrom = Alignment.Start),
                                exit = fadeOut() + slideOutHorizontally(
                                    targetOffsetX = { -15 }) + shrinkHorizontally(
                                    shrinkTowards = Alignment.Start
                                )
                            ) {
                                Text(
                                    text = screen.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(start = 2.dp, end = 4.dp)
                                )
                            }
                        },
                        iconPosition = NavigationItemIconPosition.Start,
                        colors = ShortNavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTextColor = MaterialTheme.colorScheme.onPrimary,
                            selectedIndicatorColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            unselectedTextColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}