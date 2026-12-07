package com.tarun.istay.ui.payments

import com.tarun.istay.data.local.entity.PaymentMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class PaymentFormValidatorTest {

    private val today = LocalDate.of(2026, 12, 5)
    private val validForm = PaymentForm(
        month = YearMonth.of(2026, 12),
        amount = "15000",
        paidOn = today,
        mode = PaymentMode.UPI,
        referenceNo = "634512987654"
    )

    @Test
    fun `valid form has no errors`() {
        assertTrue(PaymentFormValidator.validate(validForm, today).isEmpty())
    }

    @Test
    fun `amount must be positive`() {
        assertTrue(PaymentField.AMOUNT in PaymentFormValidator.validate(validForm.copy(amount = ""), today))
        assertTrue(PaymentField.AMOUNT in PaymentFormValidator.validate(validForm.copy(amount = "0"), today))
    }

    @Test
    fun `payment date cannot be in the future`() {
        val errors = PaymentFormValidator.validate(validForm.copy(paidOn = today.plusDays(1)), today)
        assertTrue(PaymentField.PAID_ON in errors)
    }

    @Test
    fun `toPayment converts amount and keeps reference for UPI`() {
        val payment = validForm.toPayment(rentalId = 7)
        assertEquals(7L, payment.rentalId)
        assertEquals(15000L, payment.amount)
        assertEquals("634512987654", payment.referenceNo)
    }

    @Test
    fun `cash payments drop the reference number`() {
        val payment = validForm.copy(mode = PaymentMode.CASH).toPayment(rentalId = 1)
        assertNull(payment.referenceNo)
    }
}
