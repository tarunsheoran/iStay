package com.tarun.istay.domain

import com.tarun.istay.data.local.entity.Bill
import com.tarun.istay.data.local.entity.Rental
import com.tarun.istay.util.days
import com.tarun.istay.util.formatDate
import com.tarun.istay.util.formatMonth
import com.tarun.istay.util.formatRupees
import com.tarun.istay.util.formatShortDate
import com.tarun.istay.util.label
import com.tarun.istay.util.monthName
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** One notification to show. The same id replaces an older notification instead of stacking. */
data class Reminder(val id: Int, val title: String, val message: String)

/**
 * Decides WHICH reminders to send today. Pure Kotlin, so every rule is unit tested
 * (ReminderPlannerTest), with no phone and no waiting days for a notification.
 *
 * The worker runs once a day, so each rule fires on specific days only
 * (e.g. 3 days before, 1 day before, on the day). That way users get a few
 * useful nudges instead of a notification every single day.
 */
object ReminderPlanner {

    const val RENT_ID = 1
    const val AGREEMENT_ID = 2
    private const val BILL_ID_BASE = 1_000

    private val RENT_DUE_DAYS = setOf(3L, 1L, 0L)
    private val RENT_OVERDUE_DAYS = setOf(1L, 3L, 7L, 14L, 21L, 28L)
    private val AGREEMENT_DAYS = setOf(30L, 7L, 1L, 0L)
    private val BILL_DUE_DAYS = setOf(1L, 0L)

    fun plan(
        rental: Rental,
        today: LocalDate,
        isCurrentMonthPaid: Boolean,
        unpaidBills: List<Bill>
    ): List<Reminder> = buildList {
        rentReminder(rental, today, isCurrentMonthPaid)?.let(::add)
        agreementReminder(rental, today)?.let(::add)
        unpaidBills.mapNotNullTo(this) { billReminder(it, today) }
    }

    private fun rentReminder(rental: Rental, today: LocalDate, isPaid: Boolean): Reminder? {
        val rent = formatRupees(rental.monthlyRent)
        return when (val status = RentStatusCalculator.calculate(rental.dueDay, today, isPaid)) {
            is RentStatus.Paid -> null
            is RentStatus.DueIn -> if (status.days !in RENT_DUE_DAYS) null else Reminder(
                id = RENT_ID,
                title = when (status.days) {
                    0L -> "Rent due today"
                    1L -> "Rent due tomorrow"
                    else -> "Rent due in ${days(status.days)}"
                },
                message = "$rent for ${monthName(status.month)} is due on ${formatShortDate(status.dueDate)}. " +
                    "Log it in iStay after paying."
            )
            is RentStatus.Overdue -> if (status.daysLate !in RENT_OVERDUE_DAYS) null else Reminder(
                id = RENT_ID,
                title = "Rent overdue by ${days(status.daysLate)}",
                message = "${monthName(status.month)} rent ($rent) was due on ${formatShortDate(status.dueDate)}. " +
                    "Already paid? Log it in iStay."
            )
        }
    }

    private fun agreementReminder(rental: Rental, today: LocalDate): Reminder? {
        val end = rental.agreementEnd ?: return null
        val daysLeft = ChronoUnit.DAYS.between(today, end)
        if (daysLeft !in AGREEMENT_DAYS) return null
        return Reminder(
            id = AGREEMENT_ID,
            title = when (daysLeft) {
                0L -> "Rent agreement expires today"
                1L -> "Rent agreement expires tomorrow"
                else -> "Rent agreement expires in ${days(daysLeft)}"
            },
            message = "It ends on ${formatDate(end)}. Talk to your landlord about renewing it."
        )
    }

    private fun billReminder(bill: Bill, today: LocalDate): Reminder? {
        val due = bill.dueDate ?: return null
        val daysLeft = ChronoUnit.DAYS.between(today, due)
        if (daysLeft !in BILL_DUE_DAYS) return null
        return Reminder(
            id = BILL_ID_BASE + bill.id.toInt(),
            title = "${bill.type.label} bill due " + if (daysLeft == 0L) "today" else "tomorrow",
            message = "${formatRupees(bill.amount)} for ${formatMonth(bill.forMonth)}."
        )
    }

    /** For the "Send test reminder" button: always returns something, whatever the date. */
    fun statusSummary(rental: Rental, today: LocalDate, isCurrentMonthPaid: Boolean): Reminder {
        val rent = formatRupees(rental.monthlyRent)
        val (title, message) = when (val s = RentStatusCalculator.calculate(rental.dueDay, today, isCurrentMonthPaid)) {
            is RentStatus.Paid ->
                "${monthName(s.month)} rent paid ✓" to "Next rent of $rent is due on ${formatShortDate(s.nextDueDate)}."
            is RentStatus.DueIn ->
                "Rent due in ${days(s.days)}" to "$rent for ${monthName(s.month)} is due on ${formatShortDate(s.dueDate)}."
            is RentStatus.Overdue ->
                "Rent overdue by ${days(s.daysLate)}" to "${monthName(s.month)} rent ($rent) was due on ${formatShortDate(s.dueDate)}."
        }
        return Reminder(RENT_ID, title, message)
    }
}
