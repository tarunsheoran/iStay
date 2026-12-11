package com.tarun.istay.ui.receipts

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.data.local.entity.Rental
import com.tarun.istay.domain.AmountInWords
import com.tarun.istay.domain.ReceiptBuilder
import com.tarun.istay.domain.ReceiptEntry
import com.tarun.istay.ui.components.AnimatedRupees
import com.tarun.istay.ui.components.BackButton
import com.tarun.istay.ui.components.BadgeCircle
import com.tarun.istay.ui.components.BouncyCard
import com.tarun.istay.ui.components.EmptyState
import com.tarun.istay.ui.components.IStayScaffold
import com.tarun.istay.ui.components.LoadingBox
import com.tarun.istay.ui.components.PeriodSelector
import com.tarun.istay.ui.components.PrimaryButton
import com.tarun.istay.ui.components.SectionHeader
import com.tarun.istay.ui.components.StaggeredItem
import com.tarun.istay.ui.payments.MonthBadge
import com.tarun.istay.ui.theme.Gradients
import com.tarun.istay.util.formatDate
import com.tarun.istay.util.formatMonth
import com.tarun.istay.util.formatRupees
import com.tarun.istay.util.label

@Composable
fun ReceiptsScreen(
    onBack: () -> Unit,
    onEditRental: (rentalId: Long) -> Unit,
    viewModel: ReceiptsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // When the PDF is ready, open Android's share sheet (WhatsApp, Gmail, Drive...).
    val readyFile = (state as? ReceiptsUiState.Ready)?.generation?.file
    LaunchedEffect(readyFile) {
        val file = readyFile ?: return@LaunchedEffect
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Rent receipts")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, "Share rent receipts"))
        viewModel.onShareHandled()
    }

    IStayScaffold(title = "Rent receipts", navigationIcon = { BackButton(onClick = onBack) }) { innerPadding ->
        when (val s = state) {
            ReceiptsUiState.Loading -> LoadingBox(Modifier.padding(innerPadding))

            is ReceiptsUiState.Ready -> LazyColumn(
                modifier = Modifier.padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "period") {
                    PeriodSelector(text = s.fyLabel, onPrevious = viewModel::previousYear, onNext = viewModel::nextYear)
                }

                item(key = "hero") {
                    StaggeredItem(0) {
                        BouncyCard(brush = Gradients.receipts, modifier = Modifier.fillMaxWidth()) {
                            Text("TOTAL RENT PAID", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                            AnimatedRupees(s.total, style = MaterialTheme.typography.displaySmall, color = Color.White)
                            Text(
                                "${s.entries.size} monthly " + (if (s.entries.size == 1) "receipt" else "receipts") +
                                    " · April ${s.fyStart} – March ${s.fyStart + 1}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                if (s.missingTenantName) {
                    item(key = "warn-name") {
                        WarningRow(
                            emoji = "✍️",
                            text = "Your name is needed on receipts.",
                            action = "Add name",
                            onAction = { onEditRental(s.rental.id) },
                            error = true
                        )
                    }
                }
                if (s.missingPan) {
                    item(key = "warn-pan") {
                        WarningRow(
                            emoji = "🪪",
                            text = "Rent is over ${formatRupees(ReceiptBuilder.PAN_REQUIRED_ABOVE)} this year, so HRA needs the landlord's PAN.",
                            action = "Add PAN",
                            onAction = { onEditRental(s.rental.id) },
                            error = false
                        )
                    }
                }
                s.generation.error?.let { error ->
                    item(key = "warn-error") { WarningRow("⚠️", error, null, {}, error = true) }
                }

                if (s.entries.isEmpty()) {
                    item(key = "empty") {
                        EmptyState(
                            icon = Icons.Filled.Info,
                            title = "No rent logged in ${s.fyLabel}",
                            message = "Log your rent payments and your receipts will appear here.",
                            modifier = Modifier.padding(top = 24.dp)
                        )
                    }
                } else {
                    item(key = "preview-header") { SectionHeader("Preview") }
                    item(key = "preview") { ReceiptPreview(rental = s.rental, entry = s.entries.last()) }

                    item(key = "button") {
                        PrimaryButton(
                            text = "Generate & share PDF",
                            onClick = viewModel::generatePdf,
                            isLoading = s.generation.isGenerating,
                            enabled = s.canGenerate,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    item(key = "months-header") { SectionHeader("Months included") }
                    itemsIndexed(s.entries, key = { _, e -> e.month.toString() }) { i, entry ->
                        StaggeredItem(1 + i) { ReceiptEntryRow(entry) }
                    }
                }
            }
        }
    }
}

/** A paper-like preview of what one receipt in the PDF looks like. */
@Composable
private fun ReceiptPreview(rental: Rental, entry: ReceiptEntry) {
    val tenant = rental.tenantName?.takeIf { it.isNotBlank() } ?: "Your name"
    BouncyCard(
        color = Color(0xFFFFFDF7),
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, Color(0xFFE8E2D0)), RoundedCornerShape(24.dp))
    ) {
        val ink = Color(0xFF2B2B2B)
        Text(
            "RENT RECEIPT",
            style = MaterialTheme.typography.titleMedium,
            color = ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "Received with thanks from $tenant a sum of ${formatRupees(entry.amount)} " +
                "(${AmountInWords.rupees(entry.amount)}) towards rent for ${formatMonth(entry.month)}.",
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Serif),
            color = ink,
            modifier = Modifier.padding(top = 12.dp)
        )
        Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("Landlord: ${rental.landlordName}", style = MaterialTheme.typography.labelMedium, color = ink)
                Text("PAN: ${rental.landlordPan ?: "—"}", style = MaterialTheme.typography.labelMedium, color = ink)
            }
            Text("Signature ______", style = MaterialTheme.typography.labelMedium, color = Color(0xFF8A8A8A))
        }
    }
}

@Composable
private fun ReceiptEntryRow(entry: ReceiptEntry) {
    BouncyCard(contentPadding = 14.dp, elevation = 6.dp, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MonthBadge(entry.month)
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp)
            ) {
                Text(formatMonth(entry.month), style = MaterialTheme.typography.titleMedium)
                Text(
                    "Paid ${formatDate(entry.paidOn)} · ${entry.modes.joinToString { it.label }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (entry.needsRevenueStamp) {
                    Text("Cash over ₹5,000: add a revenue stamp", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                }
            }
            Text(formatRupees(entry.amount), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun WarningRow(emoji: String, text: String, action: String?, onAction: () -> Unit, error: Boolean) {
    val colors = MaterialTheme.colorScheme
    val container = if (error) colors.errorContainer else colors.tertiaryContainer
    val content = if (error) colors.onErrorContainer else colors.onTertiaryContainer

    BouncyCard(color = container, elevation = 0.dp, contentPadding = 12.dp, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BadgeCircle(emoji, background = colors.surface, size = 36)
            Text(text, style = MaterialTheme.typography.bodySmall, color = content, modifier = Modifier.weight(1f).padding(horizontal = 12.dp))
            if (action != null) TextButton(onClick = onAction) { Text(action, color = content) }
        }
    }
}
