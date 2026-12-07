package com.tarun.istay.ui.payments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tarun.istay.data.local.entity.Payment
import com.tarun.istay.util.formatDate
import com.tarun.istay.util.formatMonth
import com.tarun.istay.util.formatRupees
import com.tarun.istay.util.label

/** One payment in a list. Used on the dashboard and in history; Delete shows only if onDelete is given. */
@Composable
fun PaymentRow(
    payment: Payment,
    modifier: Modifier = Modifier,
    onDelete: (() -> Unit)? = null
) {
    Card(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(formatMonth(payment.forMonth), style = MaterialTheme.typography.titleSmall)
                Text(
                    "Paid ${formatDate(payment.paidOn)} · ${payment.mode.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                payment.referenceNo?.let {
                    Text(
                        "Ref: $it",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formatRupees(payment.amount), fontWeight = FontWeight.SemiBold)
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
