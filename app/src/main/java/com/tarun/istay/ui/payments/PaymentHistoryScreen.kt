package com.tarun.istay.ui.payments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.data.local.entity.Payment
import com.tarun.istay.ui.components.ConfirmDeleteDialog
import com.tarun.istay.ui.components.LoadingBox
import com.tarun.istay.util.formatMonth
import com.tarun.istay.util.formatRupees

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentHistoryScreen(
    onLogPayment: (rentalId: Long) -> Unit,
    onOpenReceipts: () -> Unit,
    viewModel: PaymentHistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var paymentToDelete by remember { mutableStateOf<Payment?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payments") },
                actions = { TextButton(onClick = onOpenReceipts) { Text("Receipts") } }
            )
        },
        floatingActionButton = {
            (state as? PaymentHistoryUiState.Ready)?.let { ready ->
                ExtendedFloatingActionButton(
                    onClick = { onLogPayment(ready.rentalId) },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Log payment") }
                )
            }
        }
    ) { innerPadding ->
        when (val s = state) {
            PaymentHistoryUiState.Loading -> LoadingBox(Modifier.padding(innerPadding))

            is PaymentHistoryUiState.Ready -> if (s.payments.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Text("No payments logged yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    // LazyColumn only draws the rows on screen, so it stays fast
                    // even with years of payments (unlike a scrolling Column).
                    modifier = Modifier.padding(innerPadding),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text(
                            "${s.payments.size} payments · ${formatRupees(s.payments.sumOf { it.amount })} total",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // key = id helps Compose reuse rows correctly when one is deleted.
                    items(s.payments, key = { it.id }) { payment ->
                        PaymentRow(payment = payment, onDelete = { paymentToDelete = payment })
                    }
                }
            }
        }
    }

    // Confirm before deleting, because a deleted payment can't be recovered.
    paymentToDelete?.let { payment ->
        ConfirmDeleteDialog(
            title = "Delete payment?",
            message = "${formatMonth(payment.forMonth)} · ${formatRupees(payment.amount)} will be removed.",
            onConfirm = {
                viewModel.delete(payment)
                paymentToDelete = null
            },
            onDismiss = { paymentToDelete = null }
        )
    }
}
