package com.tarun.istay.ui.bills

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.data.local.entity.Bill
import com.tarun.istay.data.local.entity.BillType
import com.tarun.istay.ui.components.AnimatedRupees
import com.tarun.istay.ui.components.BadgeCircle
import com.tarun.istay.ui.components.BouncyCard
import com.tarun.istay.ui.components.ConfirmDeleteDialog
import com.tarun.istay.ui.components.EmptyState
import com.tarun.istay.ui.components.IStayScaffold
import com.tarun.istay.ui.components.LoadingBox
import com.tarun.istay.ui.components.SectionHeader
import com.tarun.istay.ui.components.StaggeredItem
import com.tarun.istay.ui.components.StatusPill
import com.tarun.istay.ui.theme.Amber
import com.tarun.istay.ui.theme.Gradients
import com.tarun.istay.util.formatMonth
import com.tarun.istay.util.formatRupees
import com.tarun.istay.util.formatShortDate
import com.tarun.istay.util.label
import com.tarun.istay.util.monthName
import java.time.LocalDate

val BillType.emoji: String
    get() = when (this) {
        BillType.ELECTRICITY -> "⚡"
        BillType.WATER -> "💧"
        BillType.MAINTENANCE -> "🛠️"
        BillType.INTERNET -> "📶"
        BillType.GAS -> "🔥"
        BillType.OTHER -> "🧾"
    }

@Composable
fun BillsScreen(
    onAddBill: (rentalId: Long) -> Unit,
    viewModel: BillsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var billToDelete by remember { mutableStateOf<Bill?>(null) }
    val haptics = LocalHapticFeedback.current

    IStayScaffold(
        title = "Bills",
        floatingActionButton = {
            (state as? BillsUiState.Ready)?.let { ready ->
                ExtendedFloatingActionButton(
                    onClick = { onAddBill(ready.rentalId) },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Add bill") },
                    shape = RoundedCornerShape(20.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { innerPadding ->
        when (val s = state) {
            BillsUiState.Loading -> LoadingBox(Modifier.padding(innerPadding))

            is BillsUiState.Ready -> LazyColumn(
                modifier = Modifier.padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "cost") { StaggeredItem(0) { HousingCostCard(s) } }

                if (s.unpaid.isEmpty() && s.paid.isEmpty()) {
                    item(key = "empty") {
                        EmptyState(
                            icon = Icons.Filled.DateRange,
                            title = "No bills yet",
                            message = "Add electricity, water or maintenance bills to see what your home really costs.",
                            modifier = Modifier.height(360.dp)
                        )
                    }
                }

                if (s.unpaid.isNotEmpty()) {
                    item(key = "unpaid-header") { SectionHeader("To pay") }
                    itemsIndexed(s.unpaid, key = { _, bill -> bill.id }) { i, bill ->
                        StaggeredItem(1 + i, Modifier.animateItem()) {
                            BillRow(
                                bill = bill,
                                onMarkPaid = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.markPaid(bill)
                                },
                                onLongClick = { billToDelete = bill }
                            )
                        }
                    }
                }

                if (s.paid.isNotEmpty()) {
                    item(key = "paid-header") { SectionHeader("Paid") }
                    itemsIndexed(s.paid, key = { _, bill -> bill.id }) { i, bill ->
                        // When you tap "Mark paid", the row glides from "To pay" into "Paid".
                        StaggeredItem(1 + s.unpaid.size + i, Modifier.animateItem()) {
                            BillRow(bill = bill, onMarkPaid = null, onLongClick = { billToDelete = bill })
                        }
                    }
                }
            }
        }
    }

    billToDelete?.let { bill ->
        ConfirmDeleteDialog(
            title = "Delete bill?",
            message = "${bill.type.label} · ${formatMonth(bill.forMonth)} · ${formatRupees(bill.amount)} will be removed.",
            onConfirm = {
                viewModel.delete(bill)
                billToDelete = null
            },
            onDismiss = { billToDelete = null }
        )
    }
}

/** Rent + this month's bills, with a bar showing how the total splits. */
@Composable
private fun HousingCostCard(state: BillsUiState.Ready) {
    val total = state.currentMonthHousingCost.coerceAtLeast(1)
    val rentShare = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(state.monthlyRent, total) {
        rentShare.animateTo(state.monthlyRent.toFloat() / total, tween(900))
    }

    BouncyCard(brush = Gradients.brand, modifier = Modifier.fillMaxWidth()) {
        Text(
            "${monthName(state.currentMonth).uppercase()} HOUSING COST",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.75f)
        )
        AnimatedRupees(state.currentMonthHousingCost, style = MaterialTheme.typography.displaySmall, color = Color.White)

        // Split bar: rent (white) vs bills (amber)
        Row(
            Modifier
                .padding(top = 14.dp, bottom = 10.dp)
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(Amber)
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(rentShare.value.coerceIn(0f, 1f))
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Rent ${formatRupees(state.monthlyRent)}", style = MaterialTheme.typography.bodySmall, color = Color.White)
            Text("Bills ${formatRupees(state.currentMonthBillsTotal)}", style = MaterialTheme.typography.bodySmall, color = Color.White)
        }
    }
}

@Composable
private fun BillRow(bill: Bill, onMarkPaid: (() -> Unit)?, onLongClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val today = LocalDate.now()
    val overdue = !bill.isPaid && bill.dueDate != null && bill.dueDate.isBefore(today)

    BouncyCard(
        onClick = {},
        onLongClick = onLongClick,
        contentPadding = 14.dp,
        elevation = 6.dp,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BadgeCircle(bill.type.emoji, background = colors.surfaceVariant, size = 48)
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp)
            ) {
                Text(bill.type.label, style = MaterialTheme.typography.titleMedium)
                Text(formatMonth(bill.forMonth), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formatRupees(bill.amount), style = MaterialTheme.typography.titleMedium)
                when {
                    bill.isPaid -> StatusPill("Paid", colors.primaryContainer, colors.onPrimaryContainer)
                    overdue -> StatusPill("Overdue", colors.errorContainer, colors.onErrorContainer)
                    bill.dueDate != null -> StatusPill("Due ${formatShortDate(bill.dueDate)}", colors.tertiaryContainer, colors.onTertiaryContainer)
                }
            }
        }
        if (onMarkPaid != null) {
            FilledTonalButton(
                onClick = onMarkPaid,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) { Text("Mark as paid") }
        }
        bill.note?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
        }
    }
}
