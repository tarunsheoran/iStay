package com.tarun.istay.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.tarun.istay.util.formatDate
import com.tarun.istay.util.toUtcMillis
import com.tarun.istay.util.utcMillisToLocalDate
import java.time.LocalDate

/**
 * A text field that shows an error message under itself.
 * Reused by every form in the app, so all forms look and behave the same.
 */
@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    hint: String? = null,
    prefix: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        prefix = if (prefix != null) { { Text(prefix) } } else null,
        isError = error != null,
        supportingText = supportingTextOrNull(error ?: hint),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            capitalization = capitalization
        ),
        singleLine = singleLine,
        modifier = modifier.fillMaxWidth()
    )
}

/**
 * A read-only field that opens a calendar when tapped.
 * If `onClear` is given, the dialog also offers a "Clear" button (for optional dates).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateField(
    label: String,
    date: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    hint: String? = null,
    onClear: (() -> Unit)? = null
) {
    var showDialog by remember { mutableStateOf(false) }

    // A read-only text field doesn't fire onClick, so we listen for taps directly.
    val interactionSource = remember { MutableInteractionSource() }
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect {
            if (it is PressInteraction.Release) showDialog = true
        }
    }

    OutlinedTextField(
        value = date?.let(::formatDate) ?: "",
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        placeholder = { Text("Tap to choose") },
        isError = error != null,
        supportingText = supportingTextOrNull(error ?: hint),
        interactionSource = interactionSource,
        modifier = modifier.fillMaxWidth()
    )

    if (showDialog) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = date?.toUtcMillis())
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { onDateSelected(it.utcMillisToLocalDate()) }
                    showDialog = false
                }) { Text("OK") }
            },
            dismissButton = {
                if (onClear != null) {
                    TextButton(onClick = { onClear(); showDialog = false }) { Text("Clear") }
                } else {
                    TextButton(onClick = { showDialog = false }) { Text("Cancel") }
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

/** Returns a small composable showing `message`, or null so no space is reserved. */
private fun supportingTextOrNull(message: String?): (@Composable () -> Unit)? =
    if (message != null) { { Text(message) } } else null
