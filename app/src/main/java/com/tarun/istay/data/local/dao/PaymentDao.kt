package com.tarun.istay.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.tarun.istay.data.local.entity.Payment
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

@Dao
interface PaymentDao {

    @Query("SELECT * FROM payments WHERE rentalId = :rentalId ORDER BY forMonth DESC, paidOn DESC")
    fun observePayments(rentalId: Long): Flow<List<Payment>>

    /** Used by the dashboard to show "This month: Paid ✓" or "Due in 3 days". */
    @Query("SELECT * FROM payments WHERE rentalId = :rentalId AND forMonth = :month LIMIT 1")
    fun observePaymentForMonth(rentalId: Long, month: YearMonth): Flow<Payment?>

    /** Used by the receipt generator and the reminder worker (no live updates needed). */
    @Query(
        "SELECT * FROM payments WHERE rentalId = :rentalId " +
            "AND forMonth BETWEEN :from AND :to ORDER BY forMonth"
    )
    suspend fun getPaymentsBetween(rentalId: Long, from: YearMonth, to: YearMonth): List<Payment>

    /** Total rent paid in a period, e.g. one financial year for HRA. */
    @Query(
        "SELECT COALESCE(SUM(amount), 0) FROM payments WHERE rentalId = :rentalId " +
            "AND forMonth BETWEEN :from AND :to"
    )
    fun observeTotalPaid(rentalId: Long, from: YearMonth, to: YearMonth): Flow<Long>

    @Query("SELECT * FROM payments WHERE id = :id")
    suspend fun getById(id: Long): Payment?

    @Insert
    suspend fun insert(payment: Payment): Long

    @Update
    suspend fun update(payment: Payment)

    @Delete
    suspend fun delete(payment: Payment)
}
