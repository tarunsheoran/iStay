package com.tarun.istay.domain

import com.tarun.istay.data.local.entity.Payment
import com.tarun.istay.data.local.entity.PaymentMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class ReceiptBuilderTest {

    private fun payment(month: YearMonth, amount: Long, paidOn: LocalDate, mode: PaymentMode = PaymentMode.UPI, ref: String? = null) =
        Payment(rentalId = 1, forMonth = month, amount = amount, paidOn = paidOn, mode = mode, referenceNo = ref)

    private val fyFrom = YearMonth.of(2026, 4)
    private val fyTo = YearMonth.of(2027, 3)

    @Test
    fun `only payments inside the financial year are included, sorted by month`() {
        val payments = listOf(
            payment(YearMonth.of(2026, 5), 15_000, LocalDate.of(2026, 5, 3)),
            payment(YearMonth.of(2026, 3), 15_000, LocalDate.of(2026, 3, 2)),   // previous FY
            payment(YearMonth.of(2026, 4), 15_000, LocalDate.of(2026, 4, 4)),
            payment(YearMonth.of(2027, 4), 15_000, LocalDate.of(2027, 4, 1))    // next FY
        )
        val entries = ReceiptBuilder.entries(payments, fyFrom, fyTo)
        assertEquals(listOf(YearMonth.of(2026, 4), YearMonth.of(2026, 5)), entries.map { it.month })
    }

    @Test
    fun `split payments for one month are combined into one receipt`() {
        val month = YearMonth.of(2026, 6)
        val payments = listOf(
            payment(month, 10_000, LocalDate.of(2026, 6, 2), PaymentMode.UPI, "111"),
            payment(month, 5_000, LocalDate.of(2026, 6, 9), PaymentMode.CASH)
        )
        val entry = ReceiptBuilder.entries(payments, fyFrom, fyTo).single()
        assertEquals(15_000L, entry.amount)
        assertEquals(LocalDate.of(2026, 6, 9), entry.paidOn)
        assertEquals(listOf(PaymentMode.UPI, PaymentMode.CASH), entry.modes)
        assertEquals(listOf("111"), entry.references)
    }

    @Test
    fun `revenue stamp only for cash above 5000`() {
        val month = YearMonth.of(2026, 7)
        val cashBig = ReceiptBuilder.entries(listOf(payment(month, 6_000, LocalDate.of(2026, 7, 1), PaymentMode.CASH)), fyFrom, fyTo).single()
        val cashSmall = ReceiptBuilder.entries(listOf(payment(month, 5_000, LocalDate.of(2026, 7, 1), PaymentMode.CASH)), fyFrom, fyTo).single()
        val upiBig = ReceiptBuilder.entries(listOf(payment(month, 20_000, LocalDate.of(2026, 7, 1))), fyFrom, fyTo).single()
        assertTrue(cashBig.needsRevenueStamp)
        assertFalse(cashSmall.needsRevenueStamp)
        assertFalse(upiBig.needsRevenueStamp)
    }

    @Test
    fun `PAN required only above one lakh per year`() {
        assertFalse(ReceiptBuilder.isPanRequired(100_000))
        assertTrue(ReceiptBuilder.isPanRequired(100_001))
    }
}
