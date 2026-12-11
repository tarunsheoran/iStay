package com.tarun.istay.ui.payments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.tarun.istay.data.local.entity.Payment
import com.tarun.istay.data.local.entity.PaymentMode
import com.tarun.istay.ui.components.BouncyCard
import com.tarun.istay.util.formatMonth
import com.tarun.istay.util.formatRupees
import com.tarun.istay.util.formatShortDate
import com.tarun.istay.util.label
import java.time.YearMonth
import java.time.format.DateTimeFormatter

val PaymentMode.emoji: String
    get() = when (this) {
        PaymentMode.UPI -> "📱"
        PaymentMode.CASH -> "💵"
        PaymentMode.BANK_TRANSFER -> "🏦"
        PaymentMode.CHEQUE -> "🧾"
    }

/** One payment, styled like a calendar-badge row. Long-press opens delete (when allowed). */
@Composable
fun PaymentRow(
    payment: Payment,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null
) {
    BouncyCard(
        modifier = modifier.fillMaxWidth(),
        onClick = if (onLongClick != null) ({}) else null,
        onLongClick = onLongClick,
        contentPadding = 14.dp,
        elevation = 6.dp,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MonthBadge(payment.forMonth)
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp)
            ) {
                Text(formatMonth(payment.forMonth), style = MaterialTheme.typography.titleMedium)
                Text(
                    "${payment.mode.emoji} ${payment.mode.label} · paid ${formatShortDate(payment.paidOn)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                payment.referenceNo?.let {
                    Text(
                        "Ref $it",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            Text(formatRupees(payment.amount), style = MaterialTheme.typography.titleMedium)
        }
    }
}

private val badgeMonth = DateTimeFormatter.ofPattern("MMM")

/** Little calendar tile: "DEC" over "'26". */
@Composable
fun MonthBadge(month: YearMonth) {
    Box(
        Modifier
            .size(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                month.format(badgeMonth).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "'" + (month.year % 100).toString().padStart(2, '0'),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}
