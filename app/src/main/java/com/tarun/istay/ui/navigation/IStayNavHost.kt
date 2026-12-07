package com.tarun.istay.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tarun.istay.ui.bills.AddBillScreen
import com.tarun.istay.ui.bills.BillsScreen
import com.tarun.istay.ui.dashboard.DashboardScreen
import com.tarun.istay.ui.onboarding.OnboardingScreen
import com.tarun.istay.ui.payments.AddPaymentScreen
import com.tarun.istay.ui.payments.PaymentHistoryScreen
import com.tarun.istay.ui.receipts.ReceiptsScreen
import com.tarun.istay.ui.rental.EditRentalScreen
import com.tarun.istay.ui.rental.RentalDetailsScreen

private data class TopLevelTab<T : Any>(val route: T, val label: String, val icon: ImageVector)

private val tabs = listOf(
    TopLevelTab(Dashboard, "Home", Icons.Filled.Home),
    TopLevelTab(PaymentHistory, "Payments", Icons.AutoMirrored.Filled.List),
    TopLevelTab(Bills, "Bills", Icons.Filled.DateRange),
    TopLevelTab(RentalDetails, "My rental", Icons.Filled.LocationOn)
)

/**
 * Switches tabs the standard Material way:
 * - popUpTo Dashboard: the back stack never grows by hopping between tabs
 * - saveState / restoreState: each tab remembers its scroll position
 * - launchSingleTop: tapping the current tab again doesn't stack a copy
 */
private fun NavHostController.navigateToTab(route: Any) {
    navigate(route) {
        popUpTo<Dashboard> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** The app's map: which route shows which screen, and how screens move between each other. */
@Composable
fun IStayNavHost(startDestination: Any) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    // Show the bottom bar only on the 4 tab screens, not on forms or onboarding.
    val showBottomBar = tabs.any { tab ->
        currentDestination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true
    }

    Scaffold(
        // Each screen draws its own top bar and handles the status bar itself.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentDestination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true,
                            onClick = { navController.navigateToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            // consumeWindowInsets stops inner screens adding the same bottom space twice.
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable<Onboarding> {
                OnboardingScreen(
                    onSaved = {
                        navController.navigate(Dashboard) {
                            // Remove onboarding from the back stack, so pressing Back
                            // on the dashboard closes the app instead of reopening the form.
                            popUpTo<Onboarding> { inclusive = true }
                        }
                    }
                )
            }

            // ---- Tabs ----
            composable<Dashboard> {
                DashboardScreen(
                    onLogPayment = { rentalId -> navController.navigate(AddPayment(rentalId)) },
                    onOpenPayments = { navController.navigateToTab(PaymentHistory) },
                    onOpenBills = { navController.navigateToTab(Bills) },
                    onOpenReceipts = { navController.navigate(Receipts) }
                )
            }
            composable<PaymentHistory> {
                PaymentHistoryScreen(
                    onLogPayment = { rentalId -> navController.navigate(AddPayment(rentalId)) },
                    onOpenReceipts = { navController.navigate(Receipts) }
                )
            }
            composable<Bills> {
                BillsScreen(onAddBill = { rentalId -> navController.navigate(AddBill(rentalId)) })
            }
            composable<RentalDetails> {
                RentalDetailsScreen(onEdit = { rentalId -> navController.navigate(EditRental(rentalId)) })
            }

            // ---- Other screens ----
            composable<AddPayment> {
                AddPaymentScreen(onDone = { navController.popBackStack() })
            }
            composable<AddBill> {
                AddBillScreen(onDone = { navController.popBackStack() })
            }
            composable<Receipts> {
                ReceiptsScreen(
                    onBack = { navController.popBackStack() },
                    onEditRental = { rentalId -> navController.navigate(EditRental(rentalId)) }
                )
            }
            composable<EditRental> {
                EditRentalScreen(onDone = { navController.popBackStack() })
            }
        }
    }
}
