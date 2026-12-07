package com.tarun.istay.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class RentStatusCalculatorTest {

    @Test
    fun `before due date and unpaid shows days left`() {
        val status = RentStatusCalculator.calculate(dueDay = 5, today = LocalDate.of(2026, 12, 2), isCurrentMonthPaid = false)
        assertEquals(RentStatus.DueIn(YearMonth.of(2026, 12), LocalDate.of(2026, 12, 5), 3), status)
    }

    @Test
    fun `on due date shows due today`() {
        val status = RentStatusCalculator.calculate(dueDay = 5, today = LocalDate.of(2026, 12, 5), isCurrentMonthPaid = false)
        assertEquals(0L, (status as RentStatus.DueIn).days)
    }

    @Test
    fun `after due date and unpaid is overdue`() {
        val status = RentStatusCalculator.calculate(dueDay = 5, today = LocalDate.of(2026, 12, 9), isCurrentMonthPaid = false)
        assertEquals(RentStatus.Overdue(YearMonth.of(2026, 12), LocalDate.of(2026, 12, 5), 4), status)
    }

    @Test
    fun `paid shows next month's due date`() {
        val status = RentStatusCalculator.calculate(dueDay = 5, today = LocalDate.of(2026, 12, 9), isCurrentMonthPaid = true)
        assertEquals(RentStatus.Paid(YearMonth.of(2026, 12), LocalDate.of(2027, 1, 5), 27), status)
    }

    @Test
    fun `paid in December rolls over to January of next year`() {
        val status = RentStatusCalculator.calculate(dueDay = 1, today = LocalDate.of(2026, 12, 31), isCurrentMonthPaid = true)
        assertEquals(LocalDate.of(2027, 1, 1), (status as RentStatus.Paid).nextDueDate)
        assertEquals(1L, status.daysUntilNext)
    }

    @Test
    fun `due day is clamped to the month length`() {
        assertEquals(LocalDate.of(2027, 2, 28), RentStatusCalculator.dueDateFor(YearMonth.of(2027, 2), 31))
    }
}
