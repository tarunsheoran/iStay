package com.tarun.istay.domain

import com.tarun.istay.data.local.entity.Bill
import com.tarun.istay.data.local.entity.Payment
import java.time.YearMonth

/** Housing cost for one month: rent paid + bills for that month. */
data class MonthSpend(val month: YearMonth, val rent: Long, val bills: Long) {
    val total: Long get() = rent + bills
}

/** Pure Kotlin, so the numbers behind the dashboard chart are unit tested. */
object SpendingCalculator {

    /** The last [count] months ending with [current], oldest first (chart order). */
    fun lastMonths(
        payments: List<Payment>,
        bills: List<Bill>,
        current: YearMonth,
        count: Int = 6
    ): List<MonthSpend> {
        val rentByMonth = payments.groupBy { it.forMonth }.mapValues { (_, list) -> list.sumOf { it.amount } }
        val billsByMonth = bills.groupBy { it.forMonth }.mapValues { (_, list) -> list.sumOf { it.amount } }
        return (count - 1 downTo 0).map { back ->
            val month = current.minusMonths(back.toLong())
            MonthSpend(month, rentByMonth[month] ?: 0, billsByMonth[month] ?: 0)
        }
    }
}
