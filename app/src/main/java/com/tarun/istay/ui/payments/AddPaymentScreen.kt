package com.tarun.istay.ui.payments

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.data.local.entity.PaymentMode
import com.tarun.istay.ui.components.BackButton
import com.tarun.istay.ui.components.BadgeCircle
import com.tarun.istay.ui.components.BouncyCard
import com.tarun.istay.ui.components.ChipOption
import com.tarun.istay.ui.components.ChoiceChips
import com.tarun.istay.ui.components.DateField
import com.tarun.istay.ui.components.FormTextField
import com.tarun.istay.ui.components.IStayScaffold
import com.tarun.istay.ui.components.LoadingBox
import com.tarun.istay.ui.components.MonthSelector
import com.tarun.istay.ui.components.PrimaryButton
import com.tarun.istay.ui.components.SectionHeader
import com.tarun.istay.ui.components.SuccessOverlay
import com.tarun.istay.util.formatMonth
import com.tarun.istay.util.label
import kotlinx.coroutines.delay

private val modeOptions = PaymentMode.entries.map { ChipOption(it, it.label, it.emoji) }

@Composable
fun AddPaymentScreen(
    onDone: () -> Unit,
    viewModel: AddPaymentViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    // Saved → haptic buzz → tick animation → go back.
    LaunchedEffect(state.saved) {
        if (state.saved) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(1100)
            onDone()
        }
    }

    Box(Modifier.fillMaxSize()) {
        IStayScaffold(title = "Log payment", navigationIcon = { BackButton(onClick = onDone) }) { innerPadding ->
            val form = state.form
            if (form == null) {
                LoadingBox(Modifier.padding(innerPadding))
                return@IStayScaffold
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader("Rent for")
                MonthSelector(month = form.month, onMonthChange = { viewModel.onFormChange(form.copy(month = it)) })

                // Duplicate warning slides in/out smoothly.
                AnimatedVisibility(
                    visible = state.alreadyLoggedForMonth,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    BouncyCard(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        elevation = 0.dp,
                        contentPadding = 14.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BadgeCircle("⚠️", background = MaterialTheme.colorScheme.surface, size = 36)
                            Text(
                                "Already logged for ${formatMonth(form.month)}. Save only if this is an extra or partial payment.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                    }
                }

                SectionHeader("Payment")
                FormTextField(
                    value = form.amount,
                    onValueChange = { viewModel.onFormChange(form.copy(amount = it.filter(Char::isDigit).take(7))) },
                    label = "Amount paid",
                    prefix = "₹ ",
                    error = state.errors[PaymentField.AMOUNT],
                    keyboardType = KeyboardType.Number
                )
                DateField(
                    label = "Paid on",
                    date = form.paidOn,
                    onDateSelected = { viewModel.onFormChange(form.copy(paidOn = it)) },
                    error = state.errors[PaymentField.PAID_ON]
                )

                SectionHeader("Paid via")
                ChoiceChips(
                    options = modeOptions,
                    selected = form.mode,
                    onSelect = { viewModel.onFormChange(form.copy(mode = it)) }
                )

                // The reference field changes with the mode; cash has none (animated away).
                val referenceLabel = when (form.mode) {
                    PaymentMode.UPI -> "UPI transaction ID (optional)"
                    PaymentMode.BANK_TRANSFER -> "Bank reference / UTR (optional)"
                    PaymentMode.CHEQUE -> "Cheque number (optional)"
                    PaymentMode.CASH -> null
                }
                AnimatedVisibility(
                    visible = referenceLabel != null,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    FormTextField(
                        value = form.referenceNo,
                        onValueChange = { viewModel.onFormChange(form.copy(referenceNo = it.take(40))) },
                        label = referenceLabel ?: "Reference",
                        hint = "Useful proof if there's ever a dispute",
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                FormTextField(
                    value = form.note,
                    onValueChange = { viewModel.onFormChange(form.copy(note = it.take(200))) },
                    label = "Note (optional)",
                    singleLine = false
                )

                Spacer(Modifier.height(8.dp))
                PrimaryButton(text = "Save payment", onClick = viewModel::save, isLoading = state.isSaving)
                Spacer(Modifier.height(32.dp))
            }
        }

        SuccessOverlay(visible = state.saved, message = "Payment saved")
    }
}
