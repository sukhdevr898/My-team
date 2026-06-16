package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.ui.about.AboutScreen
import com.example.ui.addmember.AddMemberScreen
import com.example.ui.details.MemberDetailsScreen
import com.example.ui.home.HomeScreen
import com.example.ui.splash.SplashScreen
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryLight
import com.example.viewmodel.MemberViewModel

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object AddMember : Screen("add_member")
    object About : Screen("about")
    object EditMember : Screen("edit_member/{memberId}") {
        fun createRoute(memberId: Int) = "edit_member/$memberId"
    }
    object Details : Screen("details/{memberId}") {
        fun createRoute(memberId: Int) = "details/$memberId"
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    viewModel: MemberViewModel,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val bottomBarScreens = listOf(Screen.Home.route, Screen.AddMember.route, Screen.About.route)
    val showBottomBar = currentRoute in bottomBarScreens

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showBottomBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp, start = 48.dp, end = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .shadow(24.dp, CircleShape, spotColor = androidx.compose.material3.MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                            .clip(CircleShape)
                            .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IslandBottomNavItem(
                            icon = Icons.Filled.Home,
                            label = "Home",
                            selected = currentDestination?.hierarchy?.any { it.route == Screen.Home.route } == true,
                            onClick = {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                        IslandBottomNavItem(
                            icon = Icons.Filled.Add,
                            label = "Add",
                            selected = currentDestination?.hierarchy?.any { it.route == Screen.AddMember.route } == true,
                            onClick = {
                                navController.navigate(Screen.AddMember.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                        IslandBottomNavItem(
                            icon = Icons.Filled.Info,
                            label = "About",
                            selected = currentDestination?.hierarchy?.any { it.route == Screen.About.route } == true,
                            onClick = {
                                navController.navigate(Screen.About.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(bottom = if (showBottomBar) 80.dp else 0.dp) // Avoid overlap
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(
                    onSplashFinished = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToAddMember = { navController.navigate(Screen.AddMember.route) },
                    onNavigateToDetails = { id -> navController.navigate(Screen.Details.createRoute(id)) },
                    onNavigateToEdit = { id -> navController.navigate(Screen.EditMember.createRoute(id)) }
                )
            }
            composable(Screen.AddMember.route) {
                AddMemberScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onMemberAdded = { 
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.About.route) {
                AboutScreen()
            }
            composable(
                route = Screen.EditMember.route,
                arguments = listOf(navArgument("memberId") { type = NavType.IntType })
            ) { backStackEntry ->
                val memberId = backStackEntry.arguments?.getInt("memberId") ?: return@composable
                AddMemberScreen(
                    viewModel = viewModel,
                    memberIdToEdit = memberId,
                    onNavigateBack = { navController.popBackStack() },
                    onMemberAdded = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.Details.route,
                arguments = listOf(navArgument("memberId") { type = NavType.IntType })
            ) { backStackEntry ->
                val memberId = backStackEntry.arguments?.getInt("memberId") ?: return@composable
                MemberDetailsScreen(
                    viewModel = viewModel,
                    memberId = memberId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEdit = { id -> navController.navigate(Screen.EditMember.createRoute(id)) }
                )
            }
        }
    }
}

@Composable
fun IslandBottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (selected) androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }
        if (selected) {
            Spacer(modifier = Modifier.height(4.dp))
            Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(androidx.compose.material3.MaterialTheme.colorScheme.primary))
        }
    }
}
