package com.tarun.istay.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * Where this month's rent stands. A "sealed interface" means these are the ONLY
 * three possibilities, so a `when` on it must handle all three. The compiler
 * won't let us forget a case.
 */
sealed interface RentStatus {
    val month: YearMonth

    data class Paid(
        override val month: YearMonth,
        val nextDueDate: LocalDate,
        val daysUntilNext: Long
    ) : RentStatus

    /** days = 0 means due today. */
    data class DueIn(
        override val month: YearMonth,
        val dueDate: LocalDate,
        val days: Long
    ) : RentStatus

    data class Overdue(
        override val month: YearMonth,
        val dueDate: LocalDate,
        val daysLate: Long
    ) : RentStatus
}

/**
 * Business logic lives in the "domain" package: plain Kotlin with no Android
 * and no database, so it's easy to unit test (see RentStatusCalculatorTest).
 * `today` is a parameter instead of LocalDate.now() so tests can pick any date.
 */
object RentStatusCalculator {

    fun dueDateFor(month: YearMonth, dueDay: Int): LocalDate =
        month.atDay(dueDay.coerceIn(1, month.lengthOfMonth()))

    fun calculate(dueDay: Int, today: LocalDate, isCurrentMonthPaid: Boolean): RentStatus {
        val month = YearMonth.from(today)
        val dueDate = dueDateFor(month, dueDay)

        return when {
            isCurrentMonthPaid -> {
                val nextDue = dueDateFor(month.plusMonths(1), dueDay)
                RentStatus.Paid(month, nextDue, ChronoUnit.DAYS.between(today, nextDue))
            }
            !today.isAfter(dueDate) ->
                RentStatus.DueIn(month, dueDate, ChronoUnit.DAYS.between(today, dueDate))
            else ->
                RentStatus.Overdue(month, dueDate, ChronoUnit.DAYS.between(dueDate, today))
        }
    }
}
