package com.tarun.istay.ui.onboarding

import com.tarun.istay.data.local.entity.Rental
import java.time.LocalDate

/**
 * What the user has typed so far. Number fields are kept as String while
 * typing (so the box can be empty), and only converted to numbers on save.
 * Used by both Onboarding and Edit rental.
 */
data class RentalForm(
    val tenantName: String = "",
    val address: String = "",
    val landlordName: String = "",
    val landlordPhone: String = "",
    val landlordPan: String = "",
    val monthlyRent: String = "",
    val dueDay: String = "1",
    val securityDeposit: String = "",
    val agreementStart: LocalDate = LocalDate.now(),
    val agreementEnd: LocalDate? = null
)

enum class FormField { TENANT_NAME, ADDRESS, LANDLORD_NAME, PHONE, PAN, RENT, DUE_DAY, DEPOSIT, AGREEMENT_END }

/**
 * Pure Kotlin, with no Android code, so it can be tested with a plain JUnit test
 * (see RentalFormValidatorTest). Returns a map of field → error message.
 * An empty map means the form is valid.
 */
object RentalFormValidator {

    private val PAN_REGEX = Regex("^[A-Z]{5}[0-9]{4}[A-Z]$")   // e.g. ABCDE1234F
    private val PHONE_REGEX = Regex("^[6-9][0-9]{9}$")          // Indian mobile numbers

    fun validate(form: RentalForm): Map<FormField, String> {
        val errors = mutableMapOf<FormField, String>()

        if (form.tenantName.isBlank()) errors[FormField.TENANT_NAME] = "Enter your name"
        if (form.address.isBlank()) errors[FormField.ADDRESS] = "Enter the address"
        if (form.landlordName.isBlank()) errors[FormField.LANDLORD_NAME] = "Enter the landlord's name"

        if (form.landlordPhone.isNotBlank() && !PHONE_REGEX.matches(form.landlordPhone)) {
            errors[FormField.PHONE] = "Enter a valid 10-digit mobile number"
        }
        if (form.landlordPan.isNotBlank() && !PAN_REGEX.matches(form.landlordPan)) {
            errors[FormField.PAN] = "PAN looks like ABCDE1234F"
        }

        val rent = form.monthlyRent.toLongOrNull()
        if (rent == null || rent <= 0) errors[FormField.RENT] = "Enter the monthly rent"

        // Capped at 28 so the due date exists in every month, February included.
        val dueDay = form.dueDay.toIntOrNull()
        if (dueDay == null || dueDay !in 1..28) errors[FormField.DUE_DAY] = "Choose a day from 1 to 28"

        if (form.securityDeposit.isNotBlank() && form.securityDeposit.toLongOrNull() == null) {
            errors[FormField.DEPOSIT] = "Enter a valid amount"
        }

        if (form.agreementEnd != null && !form.agreementEnd.isAfter(form.agreementStart)) {
            errors[FormField.AGREEMENT_END] = "End date must be after the start date"
        }

        return errors
    }
}

/** Converts a VALID form into a database row. Call only after validate() returns no errors. */
fun RentalForm.toRental(): Rental = Rental(
    tenantName = tenantName.trim(),
    address = address.trim(),
    landlordName = landlordName.trim(),
    landlordPhone = landlordPhone.ifBlank { null },
    landlordPan = landlordPan.ifBlank { null },
    monthlyRent = monthlyRent.toLong(),
    dueDay = dueDay.toInt(),
    securityDeposit = securityDeposit.toLongOrNull() ?: 0,
    agreementStart = agreementStart,
    agreementEnd = agreementEnd
)

/** The other direction, for the Edit rental screen. */
fun Rental.toForm(): RentalForm = RentalForm(
    tenantName = tenantName.orEmpty(),
    address = address,
    landlordName = landlordName,
    landlordPhone = landlordPhone.orEmpty(),
    landlordPan = landlordPan.orEmpty(),
    monthlyRent = monthlyRent.toString(),
    dueDay = dueDay.toString(),
    securityDeposit = if (securityDeposit > 0) securityDeposit.toString() else "",
    agreementStart = agreementStart,
    agreementEnd = agreementEnd
)
