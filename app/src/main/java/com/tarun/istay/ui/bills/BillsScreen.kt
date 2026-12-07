package com.tarun.istay.ui.bills

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.data.local.entity.Bill
import com.tarun.istay.ui.components.ConfirmDeleteDialog
import com.tarun.istay.ui.components.LoadingBox
import com.tarun.istay.ui.components.SectionHeader
import com.tarun.istay.util.formatDate
import com.tarun.istay.util.formatMonth
import com.tarun.istay.util.formatRupees
import com.tarun.istay.util.formatShortDate
import com.tarun.istay.util.label
import com.tarun.istay.util.monthName

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillsScreen(
    onAddBill: (rentalId: Long) -> Unit,
    viewModel: BillsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var billToDelete by remember { mutableStateOf<Bill?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Bills") }) },
        floatingActionButton = {
            (state as? BillsUiState.Ready)?.let { ready ->
                ExtendedFloatingActionButton(
                    onClick = { onAddBill(ready.rentalId) },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Add bill") }
                )
            }
        }
    ) { innerPadding ->
        when (val s = state) {
            BillsUiState.Loading -> LoadingBox(Modifier.padding(innerPadding))

            is BillsUiState.Ready -> LazyColumn(
                modifier = Modifier.padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { HousingCostCard(s) }

                if (s.unpaid.isEmpty() && s.paid.isEmpty()) {
                    item {
                        Text(
                            "No bills yet. Add electricity, water or maintenance bills to see " +
                                "what your home really costs each month.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                }

                if (s.unpaid.isNotEmpty()) {
                    item { SectionHeader("Unpaid") }
                    items(s.unpaid, key = { it.id }) { bill ->
                        BillRow(bill, onMarkPaid = { viewModel.markPaid(bill) }, onDelete = { billToDelete = bill })
                    }
                }

                if (s.paid.isNotEmpty()) {
                    item { SectionHeader("Paid") }
                    items(s.paid, key = { it.id }) { bill ->
                        BillRow(bill, onMarkPaid = null, onDelete = { billToDelete = bill })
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

@Composable
private fun HousingCostCard(state: BillsUiState.Ready) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("${monthName(state.currentMonth)} housing cost", style = MaterialTheme.typography.labelLarge)
            Text(formatRupees(state.currentMonthHousingCost), style = MaterialTheme.typography.headlineMedium)
            Text(
                "Rent ${formatRupees(state.monthlyRent)} + bills ${formatRupees(state.currentMonthBillsTotal)}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun BillRow(bill: Bill, onMarkPaid: (() -> Unit)?, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("${bill.type.label} · ${formatMonth(bill.forMonth)}", style = MaterialTheme.typography.titleSmall)
                    val detail = when {
                        bill.isPaid && bill.paidOn != null -> "Paid ${formatDate(bill.paidOn)}"
                        bill.dueDate != null -> "Due ${formatShortDate(bill.dueDate)}"
                        else -> "Not paid yet"
                    }
                    Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    bill.note?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(
                    formatRupees(bill.amount),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                if (onMarkPaid != null) {
                    FilledTonalButton(onClick = onMarkPaid) { Text("Mark paid") }
                }
            }
        }
    }
}
