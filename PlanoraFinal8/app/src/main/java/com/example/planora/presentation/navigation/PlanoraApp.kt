package com.example.planora.presentation.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.planora.R
import com.example.planora.presentation.calendarview.CalendarRoute
import com.example.planora.presentation.home.HomeRoute
import com.example.planora.presentation.insights.InsightsRoute
import com.example.planora.presentation.plandetail.PlanDetailRoute
import com.example.planora.presentation.planform.PlanFormRoute
import com.example.planora.presentation.plans.PlanListRoute
import com.example.planora.presentation.progress.PlanProgressRoute
import com.example.planora.presentation.search.SearchRoute
import com.example.planora.presentation.settings.SettingsRoute
import com.example.planora.presentation.tools.ToolsRoute

private data class BottomItem(
    @StringRes val label: Int,
    val route: String,
    val icon: ImageVector,
)

@Composable
fun PlanoraApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val bottomItems = listOf(
        BottomItem(R.string.home, Destination.Home.route, Icons.Default.Home),
        BottomItem(R.string.plans, Destination.Plans.route, Icons.Default.List),
        BottomItem(R.string.calendar, Destination.Calendar.route, Icons.Default.DateRange),
        BottomItem(R.string.insights, Destination.Insights.route, Icons.Default.ShowChart),
        BottomItem(R.string.search, Destination.Search.route, Icons.Default.Search),
        BottomItem(R.string.tools, Destination.Tools.route, Icons.Default.Build),
        BottomItem(R.string.settings, Destination.Settings.route, Icons.Default.Settings),
    )
    val showBottomBar = bottomItems.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = backStackEntry?.destination?.hierarchy?.any {
                                it.route == item.route
                            } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(Destination.Home.route) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(stringResource(item.label)) },
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (currentRoute == Destination.Home.route || currentRoute == Destination.Plans.route) {
                FloatingActionButton(
                    onClick = { navController.navigate(Destination.CreatePlan.route) },
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = stringResource(R.string.create_plan_content_description),
                    )
                }
            }
        },
    ) { contentPadding ->
        NavHost(
            navController = navController,
            startDestination = Destination.Home.route,
        ) {
            composable(Destination.Home.route) {
                HomeRoute(
                    contentPadding = contentPadding,
                    onOpenPlans = { navController.navigate(Destination.Plans.route) },
                    onOpenPlan = { planId ->
                        navController.navigate(Destination.PlanDetail.route(planId))
                    },
                )
            }
            composable(Destination.Plans.route) {
                PlanListRoute(
                    contentPadding = contentPadding,
                    onOpenPlan = { planId ->
                        navController.navigate(Destination.PlanDetail.route(planId))
                    },
                )
            }
            composable(Destination.Calendar.route) {
                CalendarRoute(
                    contentPadding = contentPadding,
                    onPlanClick = { planId ->
                        navController.navigate(Destination.PlanDetail.route(planId))
                    },
                )
            }
            composable(Destination.Insights.route) {
                InsightsRoute(
                    padding = contentPadding,
                    onPlan = { planId ->
                        navController.navigate(Destination.PlanProgress.route(planId))
                    },
                )
            }
            composable(Destination.Search.route) {
                SearchRoute(
                    contentPadding = contentPadding,
                    onPlanClick = { planId ->
                        navController.navigate(Destination.PlanDetail.route(planId))
                    },
                )
            }
            composable(Destination.Tools.route) {
                ToolsRoute(padding = contentPadding)
            }
            composable(Destination.Settings.route) {
                SettingsRoute(contentPadding = contentPadding)
            }
            composable(Destination.CreatePlan.route) {
                PlanFormRoute(
                    onBack = navController::popBackStack,
                    onSaved = { planId ->
                        navController.navigate(Destination.PlanDetail.route(planId)) {
                            popUpTo(Destination.CreatePlan.route) { inclusive = true }
                        }
                    },
                )
            }
            composable(Destination.EditPlan.route) {
                PlanFormRoute(
                    onBack = navController::popBackStack,
                    onSaved = { navController.popBackStack() },
                )
            }
            composable(Destination.PlanProgress.route) {
                PlanProgressRoute(onBack = navController::popBackStack)
            }
            composable(Destination.PlanDetail.route) {
                PlanDetailRoute(
                    onBack = navController::popBackStack,
                    onEdit = { planId ->
                        navController.navigate(Destination.EditPlan.route(planId))
                    },
                    onDeleted = {
                        navController.popBackStack(Destination.Plans.route, false)
                    },
                    onProgress = { planId ->
                        navController.navigate(Destination.PlanProgress.route(planId))
                    },
                )
            }
        }
    }
}
