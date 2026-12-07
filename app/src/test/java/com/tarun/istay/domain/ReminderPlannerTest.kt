package com.tarun.istay.domain

import com.tarun.istay.data.local.entity.Bill
import com.tarun.istay.data.local.entity.BillType
import com.tarun.istay.data.local.entity.Rental
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class ReminderPlannerTest {

    private val rental = Rental(
        id = 1,
        address = "Flat 302, Pune",
        landlordName = "Suresh",
        monthlyRent = 15_000,
        dueDay = 5,
        agreementStart = LocalDate.of(2026, 1, 1),
        agreementEnd = LocalDate.of(2027, 6, 30)
    )

    private fun plan(today: LocalDate, paid: Boolean = false, bills: List<Bill> = emptyList()) =
        ReminderPlanner.plan(rental, today, paid, bills)

    @Test
    fun `rent reminder 3 days before, 1 day before and on the due day`() {
        assertEquals("Rent due in 3 days", plan(LocalDate.of(2026, 12, 2)).single().title)
        assertEquals("Rent due tomorrow", plan(LocalDate.of(2026, 12, 4)).single().title)
        assertEquals("Rent due today", plan(LocalDate.of(2026, 12, 5)).single().title)
    }

    @Test
    fun `no rent reminder on other days`() {
        assertTrue(plan(LocalDate.of(2026, 12, 1)).isEmpty())   // 4 days before
        assertTrue(plan(LocalDate.of(2026, 12, 7)).isEmpty())   // 2 days late
    }

    @Test
    fun `no rent reminder once this month is paid`() {
        assertTrue(plan(LocalDate.of(2026, 12, 5), paid = true).isEmpty())
    }

    @Test
    fun `overdue reminders on day 1, 3 and 7`() {
        assertEquals("Rent overdue by 1 day", plan(LocalDate.of(2026, 12, 6)).single().title)
        assertEquals("Rent overdue by 3 days", plan(LocalDate.of(2026, 12, 8)).single().title)
        assertEquals("Rent overdue by 7 days", plan(LocalDate.of(2026, 12, 12)).single().title)
    }

    @Test
    fun `agreement reminder 30 days before it ends`() {
        val reminders = plan(LocalDate.of(2027, 5, 31), paid = true)
        assertEquals("Rent agreement expires in 30 days", reminders.single().title)
        assertEquals(ReminderPlanner.AGREEMENT_ID, reminders.single().id)
    }

    @Test
    fun `bill reminder the day before its due date, with a unique id`() {
        val bill = Bill(
            id = 42, rentalId = 1, type = BillType.ELECTRICITY, amount = 1_850,
            forMonth = YearMonth.of(2026, 11), dueDate = LocalDate.of(2026, 12, 11)
        )
        val reminder = plan(LocalDate.of(2026, 12, 10), paid = true, bills = listOf(bill)).single()
        assertEquals("Electricity bill due tomorrow", reminder.title)
        assertEquals(1_042, reminder.id)
    }

    @Test
    fun `test reminder always returns the current status`() {
        val paid = ReminderPlanner.statusSummary(rental, LocalDate.of(2026, 12, 9), isCurrentMonthPaid = true)
        assertEquals("December rent paid ✓", paid.title)
        val overdue = ReminderPlanner.statusSummary(rental, LocalDate.of(2026, 12, 9), isCurrentMonthPaid = false)
        assertEquals("Rent overdue by 4 days", overdue.title)
    }
}
