package com.tarun.istay.data.repository

import com.tarun.istay.data.local.dao.PaymentDao
import com.tarun.istay.data.local.entity.Payment
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentRepository @Inject constructor(
    private val paymentDao: PaymentDao
) {
    fun observePayments(rentalId: Long): Flow<List<Payment>> =
        paymentDao.observePayments(rentalId)

    fun observePaymentForMonth(rentalId: Long, month: YearMonth): Flow<Payment?> =
        paymentDao.observePaymentForMonth(rentalId, month)

    suspend fun getPaymentsBetween(rentalId: Long, from: YearMonth, to: YearMonth): List<Payment> =
        paymentDao.getPaymentsBetween(rentalId, from, to)

    /** Total rent paid in an Indian financial year (April to March), for HRA claims. */
    fun observeTotalForFinancialYear(rentalId: Long, fyStartYear: Int): Flow<Long> {
        val (from, to) = financialYear(fyStartYear)
        return paymentDao.observeTotalPaid(rentalId, from, to)
    }

    suspend fun getPayment(id: Long): Payment? = paymentDao.getById(id)

    suspend fun addPayment(payment: Payment): Long = paymentDao.insert(payment)

    suspend fun updatePayment(payment: Payment) = paymentDao.update(payment)

    suspend fun deletePayment(payment: Payment) = paymentDao.delete(payment)

    companion object {
        /** FY 2026-27 → April 2026 to March 2027. */
        fun financialYear(startYear: Int): Pair<YearMonth, YearMonth> =
            YearMonth.of(startYear, 4) to YearMonth.of(startYear + 1, 3)

        /** The FY that today falls in, e.g. Dec 2026 → 2026, Feb 2027 → 2026. */
        fun currentFinancialYearStart(today: LocalDate = LocalDate.now()): Int =
            if (today.monthValue >= 4) today.year else today.year - 1
    }
}
