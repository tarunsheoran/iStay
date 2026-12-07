package com.tarun.istay.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.domain.RentStatus
import com.tarun.istay.ui.components.LoadingBox
import com.tarun.istay.ui.components.NotificationPermissionCard
import com.tarun.istay.ui.components.SectionHeader
import com.tarun.istay.ui.payments.PaymentRow
import com.tarun.istay.util.days
import com.tarun.istay.util.formatRupees
import com.tarun.istay.util.formatShortDate
import com.tarun.istay.util.monthName

@Composable
fun DashboardScreen(
    onLogPayment: (rentalId: Long) -> Unit,
    onOpenPayments: () -> Unit,
    onOpenBills: () -> Unit,
    onOpenReceipts: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    when (val s = state) {
        DashboardUiState.Loading -> LoadingBox()
        is DashboardUiState.Ready -> DashboardContent(
            state = s,
            onLogPayment = { onLogPayment(s.rental.id) },
            onOpenPayments = onOpenPayments,
            onOpenBills = onOpenBills,
            onOpenReceipts = onOpenReceipts
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardContent(
    state: DashboardUiState.Ready,
    onLogPayment: () -> Unit,
    onOpenPayments: () -> Unit,
    onOpenBills: () -> Unit,
    onOpenReceipts: () -> Unit
) {
    val firstName = state.rental.tenantName?.substringBefore(' ')?.takeIf { it.isNotBlank() }

    Scaffold(
        topBar = { TopAppBar(title = { Text(if (firstName != null) "Hi, $firstName" else "iStay") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onLogPayment,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Log payment") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RentStatusCard(status = state.status, monthlyRent = state.rental.monthlyRent)

            NotificationPermissionCard()   // hides itself once notifications are on

            if (state.unpaidBills.isNotEmpty()) {
                ShortcutCard(
                    title = "${state.unpaidBills.size} unpaid " + if (state.unpaidBills.size == 1) "bill" else "bills",
                    subtitle = formatRupees(state.unpaidBills.sumOf { it.amount }) + " pending",
                    onClick = onOpenBills,
                    container = MaterialTheme.colorScheme.tertiaryContainer,
                    content = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }

            ShortcutCard(
                title = "Rent paid in ${state.financialYearLabel}: ${formatRupees(state.financialYearTotal)}",
                subtitle = "Generate HRA rent receipts (PDF)",
                onClick = onOpenReceipts
            )

            SectionHeader("Recent payments") {
                if (state.recentPayments.isNotEmpty()) {
                    TextButton(onClick = onOpenPayments) { Text("View all") }
                }
            }
            if (state.recentPayments.isEmpty()) {
                Text(
                    "No payments yet. Tap \"Log payment\" after you pay rent.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                state.recentPayments.forEach { payment -> PaymentRow(payment = payment) }
            }

            Spacer(Modifier.height(72.dp))   // room so the button doesn't cover the last card
        }
    }
}

/** The big card at the top: green when paid, neutral when due, red when overdue. */
@Composable
private fun RentStatusCard(status: RentStatus, monthlyRent: Long) {
    val colors = MaterialTheme.colorScheme
    val (container: Color, content: Color) = when (status) {
        is RentStatus.Paid -> colors.primaryContainer to colors.onPrimaryContainer
        is RentStatus.DueIn -> colors.secondaryContainer to colors.onSecondaryContainer
        is RentStatus.Overdue -> colors.errorContainer to colors.onErrorContainer
    }

    val headline = when (status) {
        is RentStatus.Paid -> "${monthName(status.month)} rent paid ✓"
        is RentStatus.DueIn -> when (status.days) {
            0L -> "Rent due today"
            1L -> "Rent due tomorrow"
            else -> "Rent due in ${days(status.days)}"
        }
        is RentStatus.Overdue -> "Rent overdue by ${days(status.daysLate)}"
    }

    val detail = when (status) {
        is RentStatus.Paid -> "Next due ${formatShortDate(status.nextDueDate)} (in ${days(status.daysUntilNext)})"
        is RentStatus.DueIn -> "${monthName(status.month)} rent · due ${formatShortDate(status.dueDate)}"
        is RentStatus.Overdue -> "${monthName(status.month)} rent was due ${formatShortDate(status.dueDate)}"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container, contentColor = content)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(headline, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text(detail, style = MaterialTheme.typography.bodyMedium)
            Text(
                formatRupees(monthlyRent),
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

/** A tappable card with a title, subtitle and an arrow. */
@Composable
private fun ShortcutCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    container: Color = MaterialTheme.colorScheme.surfaceVariant,
    content: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container, contentColor = content)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}
