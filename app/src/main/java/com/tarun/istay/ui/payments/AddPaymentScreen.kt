package com.tarun.istay.ui.payments

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.data.local.entity.PaymentMode
import com.tarun.istay.ui.components.BackButton
import com.tarun.istay.ui.components.DateField
import com.tarun.istay.ui.components.FormTextField
import com.tarun.istay.ui.components.LoadingBox
import com.tarun.istay.ui.components.MonthSelector
import com.tarun.istay.ui.onboarding.SaveButton
import com.tarun.istay.util.formatMonth
import com.tarun.istay.util.label

@Composable
fun AddPaymentScreen(
    onDone: () -> Unit,
    viewModel: AddPaymentViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) {
        if (state.saved) onDone()
    }

    AddPaymentContent(
        state = state,
        onFormChange = viewModel::onFormChange,
        onSave = viewModel::save,
        onBack = onDone
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddPaymentContent(
    state: AddPaymentUiState,
    onFormChange: (PaymentForm) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log payment") },
                navigationIcon = { BackButton(onClick = onBack) }
            )
        }
    ) { innerPadding ->
        val form = state.form
        if (form == null) {
            LoadingBox(Modifier.padding(innerPadding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Rent for", style = MaterialTheme.typography.labelLarge)
            MonthSelector(month = form.month, onMonthChange = { onFormChange(form.copy(month = it)) })

            if (state.alreadyLoggedForMonth) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                ) {
                    Text(
                        "You've already logged a payment for ${formatMonth(form.month)}. " +
                            "Save only if this is an extra or partial payment.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            FormTextField(
                value = form.amount,
                onValueChange = { onFormChange(form.copy(amount = it.filter(Char::isDigit).take(7))) },
                label = "Amount paid",
                prefix = "₹ ",
                error = state.errors[PaymentField.AMOUNT],
                keyboardType = KeyboardType.Number
            )

            DateField(
                label = "Paid on",
                date = form.paidOn,
                onDateSelected = { onFormChange(form.copy(paidOn = it)) },
                error = state.errors[PaymentField.PAID_ON]
            )

            Text("Paid via", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaymentMode.entries.forEach { mode ->
                    FilterChip(
                        selected = form.mode == mode,
                        onClick = { onFormChange(form.copy(mode = mode)) },
                        label = { Text(mode.label) }
                    )
                }
            }

            // The reference label changes with the payment mode; cash has none.
            val referenceLabel = when (form.mode) {
                PaymentMode.UPI -> "UPI transaction ID (optional)"
                PaymentMode.BANK_TRANSFER -> "Bank reference / UTR (optional)"
                PaymentMode.CHEQUE -> "Cheque number (optional)"
                PaymentMode.CASH -> null
            }
            if (referenceLabel != null) {
                FormTextField(
                    value = form.referenceNo,
                    onValueChange = { onFormChange(form.copy(referenceNo = it.take(40))) },
                    label = referenceLabel,
                    hint = "Useful proof if there's ever a dispute"
                )
            }

            FormTextField(
                value = form.note,
                onValueChange = { onFormChange(form.copy(note = it.take(200))) },
                label = "Note (optional)",
                singleLine = false
            )

            Spacer(Modifier.height(8.dp))
            SaveButton(text = "Save payment", isSaving = state.isSaving, onClick = onSave)
            Spacer(Modifier.height(24.dp))
        }
    }
}
