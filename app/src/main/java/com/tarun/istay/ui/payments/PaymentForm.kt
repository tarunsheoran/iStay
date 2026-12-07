package com.tarun.istay.ui.payments

import com.tarun.istay.data.local.entity.Payment
import com.tarun.istay.data.local.entity.PaymentMode
import java.time.LocalDate
import java.time.YearMonth

data class PaymentForm(
    val month: YearMonth,
    val amount: String,
    val paidOn: LocalDate,
    val mode: PaymentMode = PaymentMode.UPI,
    val referenceNo: String = "",
    val note: String = ""
)

enum class PaymentField { AMOUNT, PAID_ON }

/** Pure Kotlin, so it's tested with plain JUnit (PaymentFormValidatorTest). */
object PaymentFormValidator {

    fun validate(form: PaymentForm, today: LocalDate = LocalDate.now()): Map<PaymentField, String> {
        val errors = mutableMapOf<PaymentField, String>()

        val amount = form.amount.toLongOrNull()
        if (amount == null || amount <= 0) errors[PaymentField.AMOUNT] = "Enter the amount paid"

        if (form.paidOn.isAfter(today)) errors[PaymentField.PAID_ON] = "Payment date can't be in the future"

        return errors
    }
}

/** Call only after validate() returns no errors. */
fun PaymentForm.toPayment(rentalId: Long): Payment = Payment(
    rentalId = rentalId,
    forMonth = month,
    amount = amount.toLong(),
    paidOn = paidOn,
    mode = mode,
    // Cash has no reference number, so drop anything typed before switching to Cash.
    referenceNo = referenceNo.trim().ifBlank { null }.takeIf { mode != PaymentMode.CASH },
    note = note.trim().ifBlank { null }
)
