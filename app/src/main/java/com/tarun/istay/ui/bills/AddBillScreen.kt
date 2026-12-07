package com.tarun.istay.ui.bills

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.data.local.entity.BillType
import com.tarun.istay.ui.components.BackButton
import com.tarun.istay.ui.components.DateField
import com.tarun.istay.ui.components.FormTextField
import com.tarun.istay.ui.components.MonthSelector
import com.tarun.istay.ui.onboarding.SaveButton
import com.tarun.istay.util.label

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBillScreen(
    onDone: () -> Unit,
    viewModel: AddBillViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val form = state.form

    LaunchedEffect(state.saved) {
        if (state.saved) onDone()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Add bill") }, navigationIcon = { BackButton(onClick = onDone) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Type", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BillType.entries.forEach { type ->
                    FilterChip(
                        selected = form.type == type,
                        onClick = { viewModel.onFormChange(form.copy(type = type)) },
                        label = { Text(type.label) }
                    )
                }
            }

            Text("Bill for", style = MaterialTheme.typography.labelLarge)
            MonthSelector(month = form.month, onMonthChange = { viewModel.onFormChange(form.copy(month = it)) })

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
                onClear = { viewModel.onFormChange(form.copy(dueDate = null)) }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Already paid", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = form.isPaid,
                    onCheckedChange = { viewModel.onFormChange(form.copy(isPaid = it)) }
                )
            }
            if (form.isPaid) {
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
            SaveButton(text = "Save bill", isSaving = state.isSaving, onClick = viewModel::save)
            Spacer(Modifier.height(24.dp))
        }
    }
}
