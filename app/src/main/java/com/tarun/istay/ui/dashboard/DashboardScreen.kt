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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.ui.components.BadgeCircle
import com.tarun.istay.ui.components.BouncyCard
import com.tarun.istay.ui.components.IStayScaffold
import com.tarun.istay.ui.components.LoadingBox
import com.tarun.istay.ui.components.NotificationPermissionCard
import com.tarun.istay.ui.components.SectionHeader
import com.tarun.istay.ui.components.StaggeredItem
import com.tarun.istay.ui.payments.PaymentRow
import com.tarun.istay.ui.theme.Gradients
import com.tarun.istay.util.formatRupees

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

@Composable
private fun DashboardContent(
    state: DashboardUiState.Ready,
    onLogPayment: () -> Unit,
    onOpenPayments: () -> Unit,
    onOpenBills: () -> Unit,
    onOpenReceipts: () -> Unit
) {
    val firstName = state.rental.tenantName?.substringBefore(' ')?.takeIf { it.isNotBlank() }

    IStayScaffold(title = if (firstName != null) "Hi, $firstName" else "Home") { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Each block cascades in, one after another.
            StaggeredItem(0) { HeroRentCard(status = state.status, monthlyRent = state.rental.monthlyRent) }

            StaggeredItem(1) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickAction(
                        emoji = "＋",
                        title = "Log payment",
                        subtitle = "Paid rent? Add it",
                        brush = Gradients.brand,
                        onClick = onLogPayment,
                        modifier = Modifier.weight(1f)
                    )
                    QuickAction(
                        emoji = "🧾",
                        title = "Receipts",
                        subtitle = "${state.financialYearLabel} · ${formatRupees(state.financialYearTotal)}",
                        brush = Gradients.receipts,
                        onClick = onOpenReceipts,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            StaggeredItem(2) { NotificationPermissionCard() }

            if (state.unpaidBills.isNotEmpty()) {
                StaggeredItem(3) {
                    BouncyCard(onClick = onOpenBills, color = MaterialTheme.colorScheme.tertiaryContainer, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BadgeCircle("⚡", background = Color.White.copy(alpha = 0.6f))
                            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                                val count = state.unpaidBills.size
                                Text(
                                    "$count unpaid " + if (count == 1) "bill" else "bills",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    formatRupees(state.unpaidBills.sumOf { it.amount }) + " pending · tap to view",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }

            StaggeredItem(4) { SpendingChart(state.spending) }

            StaggeredItem(5) {
                SectionHeader("Recent payments") {
                    if (state.recentPayments.isNotEmpty()) {
                        TextButton(onClick = onOpenPayments) { Text("See all") }
                    }
                }
            }
            if (state.recentPayments.isEmpty()) {
                StaggeredItem(6) {
                    Text(
                        "No payments yet. Tap \"Log payment\" after you pay rent.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                state.recentPayments.forEachIndexed { i, payment ->
                    StaggeredItem(6 + i) { PaymentRow(payment = payment) }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun QuickAction(
    emoji: String,
    title: String,
    subtitle: String,
    brush: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BouncyCard(onClick = onClick, brush = brush, modifier = modifier, contentPadding = 18.dp) {
        BadgeCircle(emoji, background = Color.White.copy(alpha = 0.2f), contentColor = Color.White, size = 40)
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier.padding(top = 14.dp)
        )
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f), maxLines = 1)
    }
}
