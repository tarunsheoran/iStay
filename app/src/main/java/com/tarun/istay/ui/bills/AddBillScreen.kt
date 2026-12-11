package com.tarun.istay.ui.bills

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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.tarun.istay.data.local.entity.BillType
import com.tarun.istay.ui.components.BackButton
import com.tarun.istay.ui.components.BouncyCard
import com.tarun.istay.ui.components.ChipOption
import com.tarun.istay.ui.components.ChoiceChips
import com.tarun.istay.ui.components.DateField
import com.tarun.istay.ui.components.FormTextField
import com.tarun.istay.ui.components.IStayScaffold
import com.tarun.istay.ui.components.MonthSelector
import com.tarun.istay.ui.components.PrimaryButton
import com.tarun.istay.ui.components.SectionHeader
import com.tarun.istay.ui.components.SuccessOverlay
import com.tarun.istay.util.label
import kotlinx.coroutines.delay

private val typeOptions = BillType.entries.map { ChipOption(it, it.label, it.emoji) }

@Composable
fun AddBillScreen(
    onDone: () -> Unit,
    viewModel: AddBillViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val form = state.form
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(state.saved) {
        if (state.saved) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(1100)
            onDone()
        }
    }

    Box(Modifier.fillMaxSize()) {
        IStayScaffold(title = "Add bill", navigationIcon = { BackButton(onClick = onDone) }) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader("Type")
                ChoiceChips(
                    options = typeOptions,
                    selected = form.type,
                    onSelect = { viewModel.onFormChange(form.copy(type = it)) }
                )

                SectionHeader("Bill for")
                MonthSelector(month = form.month, onMonthChange = { viewModel.onFormChange(form.copy(month = it)) })

                SectionHeader("Details")
                FormTextField(
                    value = form.amount,
                    onValueChange = { viewModel.onFormChange(form.copy(amount = it.filter(Char::isDigit).take(7))) },
                    label = "Amount",
                    prefix = "₹ ",
                    error = state.errors[BillField.AMOUNT],
                    keyboardType = KeyboardType.Number
                )
                DateField(
                    label = "Due date (optional)",
                    date = form.dueDate,
                    onDateSelected = { viewModel.onFormChange(form.copy(dueDate = it)) },
                    onClear = { viewModel.onFormChange(form.copy(dueDate = null)) },
                    hint = "We'll remind you the day before"
                )

                // iOS-style switch row inside a card
                BouncyCard(elevation = 4.dp, contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Already paid", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Turn on if you've paid this bill",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = form.isPaid,
                            onCheckedChange = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.onFormChange(form.copy(isPaid = it))
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                        )
                    }
                }
                AnimatedVisibility(
                    visible = form.isPaid,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    DateField(
                        label = "Paid on",
                        date = form.paidOn,
                        onDateSelected = { viewModel.onFormChange(form.copy(paidOn = it)) },
                        error = state.errors[BillField.PAID_ON]
                    )
                }

                FormTextField(
                    value = form.note,
                    onValueChange = { viewModel.onFormChange(form.copy(note = it.take(200))) },
                    label = "Note (optional)",
                    hint = "e.g. meter reading 4521",
                    singleLine = false
                )

                Spacer(Modifier.height(8.dp))
                PrimaryButton(text = "Save bill", onClick = viewModel::save, isLoading = state.isSaving)
                Spacer(Modifier.height(32.dp))
            }
        }

        SuccessOverlay(visible = state.saved, message = "Bill saved")
    }
}
