package com.tarun.istay.data.repository

import com.tarun.istay.data.local.dao.BillDao
import com.tarun.istay.data.local.entity.Bill
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BillRepository @Inject constructor(
    private val billDao: BillDao
) {
    fun observeBills(rentalId: Long): Flow<List<Bill>> = billDao.observeBills(rentalId)

    fun observeBillsForMonth(rentalId: Long, month: YearMonth): Flow<List<Bill>> =
        billDao.observeBillsForMonth(rentalId, month)

    fun observeUnpaidBills(rentalId: Long): Flow<List<Bill>> = billDao.observeUnpaidBills(rentalId)

    suspend fun addBill(bill: Bill): Long = billDao.insert(bill)

    suspend fun updateBill(bill: Bill) = billDao.update(bill)

    suspend fun markPaid(bill: Bill, paidOn: LocalDate = LocalDate.now()) =
        billDao.update(bill.copy(isPaid = true, paidOn = paidOn))

    suspend fun deleteBill(bill: Bill) = billDao.delete(bill)
}
