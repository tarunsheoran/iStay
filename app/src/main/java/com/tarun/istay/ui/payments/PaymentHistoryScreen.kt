package com.tarun.istay.ui.payments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.data.local.entity.Payment
import com.tarun.istay.ui.components.AnimatedRupees
import com.tarun.istay.ui.components.BouncyCard
import com.tarun.istay.ui.components.ConfirmDeleteDialog
import com.tarun.istay.ui.components.EmptyState
import com.tarun.istay.ui.components.IStayScaffold
import com.tarun.istay.ui.components.LoadingBox
import com.tarun.istay.ui.components.SectionHeader
import com.tarun.istay.ui.components.StaggeredItem
import com.tarun.istay.ui.theme.Gradients
import com.tarun.istay.util.formatMonth
import com.tarun.istay.util.formatRupees

@Composable
fun PaymentHistoryScreen(
    onLogPayment: (rentalId: Long) -> Unit,
    onOpenReceipts: () -> Unit,
    viewModel: PaymentHistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var paymentToDelete by remember { mutableStateOf<Payment?>(null) }

    IStayScaffold(
        title = "Payments",
        actions = { TextButton(onClick = onOpenReceipts) { Text("Receipts") } },
        floatingActionButton = {
            (state as? PaymentHistoryUiState.Ready)?.let { ready ->
                ExtendedFloatingActionButton(
                    onClick = { onLogPayment(ready.rentalId) },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Log payment") },
                    shape = RoundedCornerShape(20.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { innerPadding ->
        when (val s = state) {
            PaymentHistoryUiState.Loading -> LoadingBox(Modifier.padding(innerPadding))

            is PaymentHistoryUiState.Ready -> if (s.payments.isEmpty()) {
                EmptyState(
                    icon = Icons.AutoMirrored.Filled.List,
                    title = "No payments yet",
                    message = "Every rent payment you log shows up here, ready for receipts and proof.",
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
                // Group by year, newest first, like the iOS Photos timeline.
                val byYear = s.payments.groupBy { it.forMonth.year }.toSortedMap(compareByDescending { it })

                LazyColumn(
                    modifier = Modifier.padding(innerPadding),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "summary") {
                        StaggeredItem(0) {
                            BouncyCard(brush = Gradients.brand, modifier = Modifier.fillMaxWidth()) {
                                Text("TOTAL LOGGED", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                                AnimatedRupees(s.payments.sumOf { it.amount }, style = MaterialTheme.typography.displaySmall, color = Color.White)
                                Text(
                                    "${s.payments.size} payments · long-press one to delete",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    var offset = 1   // position in the cascade, so rows animate in one after another
                    byYear.forEach { (year, payments) ->
                        val start = offset
                        item(key = "year-$year") { SectionHeader(year.toString()) }
                        itemsIndexed(payments, key = { _, payment -> payment.id }) { i, payment ->
                            // animateItem: rows glide into place when one is deleted.
                            StaggeredItem(start + i, Modifier.animateItem()) {
                                PaymentRow(payment = payment, onLongClick = { paymentToDelete = payment })
                            }
                        }
                        offset += payments.size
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
