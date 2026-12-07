package com.tarun.istay.ui.bills

import com.tarun.istay.data.local.entity.BillType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class BillFormValidatorTest {

    private val today = LocalDate.of(2026, 12, 5)
    private val validForm = BillForm(
        type = BillType.ELECTRICITY,
        amount = "1850",
        month = YearMonth.of(2026, 11),
        dueDate = LocalDate.of(2026, 12, 10)
    )

    @Test
    fun `valid unpaid bill has no errors`() {
        assertTrue(BillFormValidator.validate(validForm, today).isEmpty())
    }

    @Test
    fun `amount is required`() {
        assertTrue(BillField.AMOUNT in BillFormValidator.validate(validForm.copy(amount = ""), today))
        assertTrue(BillField.AMOUNT in BillFormValidator.validate(validForm.copy(amount = "0"), today))
    }

    @Test
    fun `paid date cannot be in the future`() {
        val form = validForm.copy(isPaid = true, paidOn = today.plusDays(2))
        assertTrue(BillField.PAID_ON in BillFormValidator.validate(form, today))
    }

    @Test
    fun `paid date is ignored for unpaid bills`() {
        val form = validForm.copy(isPaid = false, paidOn = today.plusDays(2))
        assertTrue(BillFormValidator.validate(form, today).isEmpty())
        assertNull(form.toBill(rentalId = 1).paidOn)
    }

    @Test
    fun `toBill keeps paid date for paid bills`() {
        val bill = validForm.copy(isPaid = true, paidOn = today).toBill(rentalId = 3)
        assertEquals(3L, bill.rentalId)
        assertEquals(1850L, bill.amount)
        assertEquals(today, bill.paidOn)
    }
}
