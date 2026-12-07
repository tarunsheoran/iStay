package com.tarun.istay.domain

import com.tarun.istay.data.local.entity.Payment
import com.tarun.istay.data.local.entity.PaymentMode
import java.time.LocalDate
import java.time.YearMonth

/** One rent receipt = one month. Several payments for the same month are combined. */
data class ReceiptEntry(
    val month: YearMonth,
    val amount: Long,
    val paidOn: LocalDate,            // latest payment date for that month
    val modes: List<PaymentMode>,
    val references: List<String>
) {
    /** Indian Stamp Act: cash receipts above ₹5,000 need a revenue stamp. */
    val needsRevenueStamp: Boolean
        get() = PaymentMode.CASH in modes && amount > 5_000
}

object ReceiptBuilder {

    /** Landlord PAN is mandatory for HRA when yearly rent is above ₹1,00,000. */
    const val PAN_REQUIRED_ABOVE = 100_000L

    fun entries(payments: List<Payment>, from: YearMonth, to: YearMonth): List<ReceiptEntry> =
        payments
            .filter { it.forMonth in from..to }
            .groupBy { it.forMonth }
            .toSortedMap()
            .map { (month, list) ->
                ReceiptEntry(
                    month = month,
                    amount = list.sumOf { it.amount },
                    paidOn = list.maxOf { it.paidOn },
                    modes = list.map { it.mode }.distinct(),
                    references = list.mapNotNull { it.referenceNo }
                )
            }

    fun isPanRequired(yearTotal: Long): Boolean = yearTotal > PAN_REQUIRED_ABOVE
}
