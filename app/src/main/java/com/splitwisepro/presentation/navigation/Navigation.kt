package com.splitwisepro.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.splitwisepro.presentation.ui.screens.auth.AuthScreen
import com.splitwisepro.presentation.ui.screens.dashboard.DashboardScreen
import com.splitwisepro.presentation.ui.screens.expense.AddExpenseScreen
import com.splitwisepro.presentation.ui.screens.expense.ExpenseListScreen
import com.splitwisepro.presentation.ui.screens.groups.*
import com.splitwisepro.presentation.ui.screens.settings.*
import com.splitwisepro.presentation.viewmodel.*

sealed class Route(val route: String) {
    data object Auth : Route("auth")
    data object Main : Route("main")
    data object Dashboard : Route("dashboard")
    data object Expenses : Route("expenses")
    data object AddExpense : Route("add_expense")
    data object Groups : Route("groups")
    data object Friends : Route("friends")
    data object Settlements : Route("settlements")
    data object Analytics : Route("analytics")
    data object Settings : Route("settings")
    data object Search : Route("search")
}

@Composable
fun SplitWiseNavHost(
    isLoggedIn: Boolean,
    navController: NavHostController = rememberNavController()
) {
    val start = if (isLoggedIn) Route.Dashboard.route else Route.Auth.route

    NavHost(navController, startDestination = start) {
        composable(Route.Auth.route) {
            AuthScreen(hiltViewModel()) { navController.navigate(Route.Dashboard.route) { popUpTo(Route.Auth.route) { inclusive = true } } }
        }
        composable(Route.Dashboard.route) { MainScaffold(navController, Route.Dashboard.route) }
        composable(Route.Expenses.route) { MainScaffold(navController, Route.Expenses.route) }
        composable(Route.Groups.route) { MainScaffold(navController, Route.Groups.route) }
        composable(Route.Friends.route) { MainScaffold(navController, Route.Friends.route) }
        composable(Route.Settlements.route) { MainScaffold(navController, Route.Settlements.route) }
        composable(Route.Analytics.route) { AnalyticsScreen(hiltViewModel()) }
        composable(Route.Settings.route) { SettingsScreen(hiltViewModel()) { navController.navigate(Route.Auth.route) { popUpTo(0) { inclusive = true } } } }
        composable(Route.Search.route) { SearchScreen(hiltViewModel()) }
        composable(Route.AddExpense.route) { AddExpenseScreen(hiltViewModel(), onDone = { navController.popBackStack() }) }
    }
}

@Composable
private fun MainScaffold(navController: NavHostController, current: String) {
    val items = listOf(
        Triple(Route.Dashboard, Icons.Default.Home, "Home"),
        Triple(Route.Expenses, Icons.Default.Receipt, "Expenses"),
        Triple(Route.Groups, Icons.Default.Groups, "Groups"),
        Triple(Route.Friends, Icons.Default.People, "Friends"),
        Triple(Route.Settlements, Icons.Default.Payment, "Settle"),
        Triple(Route.Settings, Icons.Default.Settings, "Settings")
    )
    val backStack by navController.currentBackStackEntryAsState()
    val selected = backStack?.destination?.route ?: current

    Scaffold(
        bottomBar = {
            NavigationBar {
                items.take(5).forEach { (route, icon, label) ->
                    NavigationBarItem(
                        selected = selected == route.route,
                        onClick = { navController.navigate(route.route) { launchSingleTop = true } },
                        icon = { Icon(icon, label) },
                        label = { Text(label) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (current == Route.Dashboard.route || current == Route.Expenses.route) {
                SmallFloatingActionButton(onClick = { navController.navigate(Route.AddExpense.route) }) {
                    Icon(Icons.Default.Add, "Add")
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (current) {
                Route.Dashboard.route -> DashboardScreen(
                    hiltViewModel(),
                    onAddExpense = { navController.navigate(Route.AddExpense.route) },
                    onNavigateGroups = { navController.navigate(Route.Groups.route) },
                    onNavigateAnalytics = { navController.navigate(Route.Analytics.route) }
                )
                Route.Expenses.route -> ExpenseListScreen(hiltViewModel(), onAdd = { navController.navigate(Route.AddExpense.route) }, onEdit = { })
                Route.Groups.route -> GroupsScreen(hiltViewModel()) {}
                Route.Friends.route -> FriendsScreen(hiltViewModel())
                Route.Settlements.route -> SettlementsScreen(hiltViewModel())
            }
        }
    }
}
