package com.tarun.istay.ui.receipts

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.domain.ReceiptBuilder
import com.tarun.istay.domain.ReceiptEntry
import com.tarun.istay.ui.components.BackButton
import com.tarun.istay.ui.components.LoadingBox
import com.tarun.istay.ui.components.PeriodSelector
import com.tarun.istay.ui.onboarding.SaveButton
import com.tarun.istay.util.formatDate
import com.tarun.istay.util.formatMonth
import com.tarun.istay.util.formatRupees
import com.tarun.istay.util.label

@OptIn(ExperimentalMaterial3Api::class)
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
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)   // lets the other app read just this file
        }
        context.startActivity(Intent.createChooser(send, "Share rent receipts"))
        viewModel.onShareHandled()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Rent receipts") }, navigationIcon = { BackButton(onClick = onBack) })
        }
    ) { innerPadding ->
        when (val s = state) {
            ReceiptsUiState.Loading -> LoadingBox(Modifier.padding(innerPadding))

            is ReceiptsUiState.Ready -> LazyColumn(
                modifier = Modifier.padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        PeriodSelector(
                            text = s.fyLabel,
                            onPrevious = viewModel::previousYear,
                            onNext = viewModel::nextYear
                        )
                        Text(
                            "April ${s.fyStart} – March ${s.fyStart + 1}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }

                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Total rent paid", style = MaterialTheme.typography.labelLarge)
                            Text(formatRupees(s.total), style = MaterialTheme.typography.headlineMedium)
                            Text(
                                "${s.entries.size} monthly " + if (s.entries.size == 1) "receipt" else "receipts",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                // Warnings that stop or affect the HRA claim
                if (s.missingTenantName) {
                    item {
                        WarningCard(
                            text = "Your name is needed on receipts. Add it in your rental details.",
                            actionText = "Add name",
                            onAction = { onEditRental(s.rental.id) },
                            isError = true
                        )
                    }
                }
                if (s.missingPan) {
                    item {
                        WarningCard(
                            text = "Yearly rent is over ${formatRupees(ReceiptBuilder.PAN_REQUIRED_ABOVE)}, " +
                                "so your employer will need the landlord's PAN for HRA.",
                            actionText = "Add PAN",
                            onAction = { onEditRental(s.rental.id) },
                            isError = false
                        )
                    }
                }
                s.generation.error?.let { error ->
                    item { WarningCard(text = error, actionText = null, onAction = {}, isError = true) }
                }

                if (s.entries.isEmpty()) {
                    item {
                        Text(
                            "No rent payments logged in ${s.fyLabel}.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }
                } else {
                    item {
                        SaveButton(
                            text = "Generate & share PDF",
                            isSaving = s.generation.isGenerating,
                            onClick = viewModel::generatePdf
                        )
                    }
                    item {
                        Text(
                            "Months included",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                    items(s.entries, key = { it.month.toString() }) { entry -> ReceiptEntryRow(entry) }
                }
            }
        }
    }
}

@Composable
private fun ReceiptEntryRow(entry: ReceiptEntry) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(formatMonth(entry.month), style = MaterialTheme.typography.titleSmall)
                Text(
                    "Paid ${formatDate(entry.paidOn)} · ${entry.modes.joinToString { it.label }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (entry.needsRevenueStamp) {
                    Text(
                        "Cash over ₹5,000: needs a revenue stamp",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
            Text(formatRupees(entry.amount), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun WarningCard(text: String, actionText: String?, onAction: () -> Unit, isError: Boolean) {
    val colors = MaterialTheme.colorScheme
    val (container: Color, content: Color) =
        if (isError) colors.errorContainer to colors.onErrorContainer
        else colors.tertiaryContainer to colors.onTertiaryContainer

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container, contentColor = content)
    ) {
        Row(Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            if (actionText != null) {
                TextButton(onClick = onAction) { Text(actionText, color = content) }
            }
        }
    }
}
