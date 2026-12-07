package com.tarun.istay.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tarun.istay.ui.components.DateField
import com.tarun.istay.ui.components.FormTextField

/**
 * All rental form fields in one composable, shared by Onboarding and Edit rental.
 * Write once, reuse everywhere: a fix here fixes both screens.
 */
@Composable
fun RentalFormFields(
    form: RentalForm,
    errors: Map<FormField, String>,
    onFormChange: (RentalForm) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FormSectionTitle("You")
        FormTextField(
            value = form.tenantName,
            onValueChange = { onFormChange(form.copy(tenantName = it)) },
            label = "Your full name",
            error = errors[FormField.TENANT_NAME],
            hint = "Printed on your rent receipts",
            capitalization = KeyboardCapitalization.Words
        )

        FormSectionTitle("Your home")
        FormTextField(
            value = form.address,
            onValueChange = { onFormChange(form.copy(address = it)) },
            label = "Address",
            error = errors[FormField.ADDRESS],
            singleLine = false
        )

        FormSectionTitle("Landlord")
        FormTextField(
            value = form.landlordName,
            onValueChange = { onFormChange(form.copy(landlordName = it)) },
            label = "Landlord name",
            error = errors[FormField.LANDLORD_NAME],
            capitalization = KeyboardCapitalization.Words
        )
        FormTextField(
            value = form.landlordPhone,
            onValueChange = { onFormChange(form.copy(landlordPhone = it.filter(Char::isDigit).take(10))) },
            label = "Phone (optional)",
            error = errors[FormField.PHONE],
            keyboardType = KeyboardType.Phone
        )
        FormTextField(
            value = form.landlordPan,
            onValueChange = { onFormChange(form.copy(landlordPan = it.uppercase().take(10))) },
            label = "Landlord PAN (optional)",
            error = errors[FormField.PAN],
            hint = "Needed on HRA receipts if yearly rent is over ₹1 lakh",
            capitalization = KeyboardCapitalization.Characters
        )

        FormSectionTitle("Rent")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FormTextField(
                value = form.monthlyRent,
                onValueChange = { onFormChange(form.copy(monthlyRent = it.filter(Char::isDigit).take(7))) },
                label = "Monthly rent",
                prefix = "₹ ",
                error = errors[FormField.RENT],
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1.4f)
            )
            FormTextField(
                value = form.dueDay,
                onValueChange = { onFormChange(form.copy(dueDay = it.filter(Char::isDigit).take(2))) },
                label = "Due day",
                error = errors[FormField.DUE_DAY],
                hint = "1–28",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
        }
        FormTextField(
            value = form.securityDeposit,
            onValueChange = { onFormChange(form.copy(securityDeposit = it.filter(Char::isDigit).take(8))) },
            label = "Security deposit (optional)",
            prefix = "₹ ",
            error = errors[FormField.DEPOSIT],
            keyboardType = KeyboardType.Number
        )

        FormSectionTitle("Agreement")
        DateField(
            label = "Start date",
            date = form.agreementStart,
            onDateSelected = { onFormChange(form.copy(agreementStart = it)) }
        )
        DateField(
            label = "End date (optional)",
            date = form.agreementEnd,
            onDateSelected = { onFormChange(form.copy(agreementEnd = it)) },
            onClear = { onFormChange(form.copy(agreementEnd = null)) },
            error = errors[FormField.AGREEMENT_END],
            hint = "We'll remind you before it expires"
        )
    }
}

@Composable
private fun FormSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
    )
}
