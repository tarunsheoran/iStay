package com.tarun.istay.domain

import com.tarun.istay.data.local.entity.Bill
import com.tarun.istay.data.local.entity.BillType
import com.tarun.istay.data.local.entity.Payment
import com.tarun.istay.data.local.entity.PaymentMode
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.YearMonth

class SpendingCalculatorTest {

    private fun payment(month: YearMonth, amount: Long) =
        Payment(rentalId = 1, forMonth = month, amount = amount, paidOn = month.atDay(3), mode = PaymentMode.UPI)

    private fun bill(month: YearMonth, amount: Long) =
        Bill(rentalId = 1, type = BillType.ELECTRICITY, amount = amount, forMonth = month)

    @Test
    fun `returns the last 6 months oldest first, including empty months`() {
        val dec = YearMonth.of(2026, 12)
        val result = SpendingCalculator.lastMonths(emptyList(), emptyList(), dec)
        assertEquals(6, result.size)
        assertEquals(YearMonth.of(2026, 7), result.first().month)
        assertEquals(dec, result.last().month)
        assertEquals(0L, result.sumOf { it.total })
    }

    @Test
    fun `adds rent and bills per month and ignores older months`() {
        val dec = YearMonth.of(2026, 12)
        val nov = YearMonth.of(2026, 11)
        val result = SpendingCalculator.lastMonths(
            payments = listOf(payment(dec, 15_000), payment(nov, 10_000), payment(nov, 5_000), payment(YearMonth.of(2025, 1), 9_999)),
            bills = listOf(bill(dec, 1_800), bill(dec, 500)),
            current = dec
        )
        assertEquals(MonthSpend(nov, 15_000, 0), result[4])
        assertEquals(MonthSpend(dec, 15_000, 2_300), result[5])
        assertEquals(17_300L, result[5].total)
    }

    @Test
    fun `year boundary works`() {
        val result = SpendingCalculator.lastMonths(emptyList(), emptyList(), YearMonth.of(2027, 2), count = 3)
        assertEquals(listOf(YearMonth.of(2026, 12), YearMonth.of(2027, 1), YearMonth.of(2027, 2)), result.map { it.month })
    }
}
