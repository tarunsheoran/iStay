package com.tarun.istay.ui.bills

import com.tarun.istay.data.local.entity.Bill
import com.tarun.istay.data.local.entity.BillType
import java.time.LocalDate
import java.time.YearMonth

data class BillForm(
    val type: BillType = BillType.ELECTRICITY,
    val amount: String = "",
    val month: YearMonth = YearMonth.now(),
    val dueDate: LocalDate? = null,
    val isPaid: Boolean = false,
    val paidOn: LocalDate = LocalDate.now(),
    val note: String = ""
)

enum class BillField { AMOUNT, PAID_ON }

/** Pure Kotlin, so it's tested with plain JUnit (BillFormValidatorTest). */
object BillFormValidator {

    fun validate(form: BillForm, today: LocalDate = LocalDate.now()): Map<BillField, String> {
        val errors = mutableMapOf<BillField, String>()

        val amount = form.amount.toLongOrNull()
        if (amount == null || amount <= 0) errors[BillField.AMOUNT] = "Enter the bill amount"

        if (form.isPaid && form.paidOn.isAfter(today)) {
            errors[BillField.PAID_ON] = "Payment date can't be in the future"
        }
        return errors
    }
}

/** Call only after validate() returns no errors. */
fun BillForm.toBill(rentalId: Long): Bill = Bill(
    rentalId = rentalId,
    type = type,
    amount = amount.toLong(),
    forMonth = month,
    dueDate = dueDate,
    isPaid = isPaid,
    paidOn = if (isPaid) paidOn else null,
    note = note.trim().ifBlank { null }
)
