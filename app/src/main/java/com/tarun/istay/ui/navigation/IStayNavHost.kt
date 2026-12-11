package com.tarun.istay.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.tarun.istay.ui.components.iosSpring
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
 * Switches tabs the standard way:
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

/** The app's map: which route shows which screen, and how screens animate between each other. */
@Composable
fun IStayNavHost(startDestination: Any) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val selectedTab = tabs.indexOfFirst { tab ->
        currentDestination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true
    }
    val showBottomBar = selectedTab >= 0

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        // Each screen draws its own top bar and handles the status bar itself.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            // The floating tab bar slides away on forms and slides back on tabs.
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(iosSpring()) { it } + fadeIn(),
                exit = slideOutVertically(tween(220)) { it } + fadeOut(tween(220))
            ) {
                FloatingNavBar(
                    items = tabs.map { NavItem(it.label, it.icon) },
                    selectedIndex = selectedTab.coerceAtLeast(0),
                    onSelect = { index -> navController.navigateToTab(tabs[index].route) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            // Apple-like transitions: new screens fade in while growing from 96% size;
            // going back, the screen fades out while shrinking slightly.
            enterTransition = { fadeIn(tween(280)) + scaleIn(tween(280), initialScale = 0.96f) },
            exitTransition = { fadeOut(tween(180)) },
            popEnterTransition = { fadeIn(tween(280)) },
            popExitTransition = { fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.96f) }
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
