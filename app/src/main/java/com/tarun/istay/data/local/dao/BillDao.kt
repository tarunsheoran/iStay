package com.tarun.istay.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.tarun.istay.data.local.entity.Bill
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

@Dao
interface BillDao {

    @Query("SELECT * FROM bills WHERE rentalId = :rentalId ORDER BY forMonth DESC, type")
    fun observeBills(rentalId: Long): Flow<List<Bill>>

    @Query("SELECT * FROM bills WHERE rentalId = :rentalId AND forMonth = :month ORDER BY type")
    fun observeBillsForMonth(rentalId: Long, month: YearMonth): Flow<List<Bill>>

    @Query("SELECT * FROM bills WHERE rentalId = :rentalId AND isPaid = 0 ORDER BY dueDate")
    fun observeUnpaidBills(rentalId: Long): Flow<List<Bill>>

    @Insert
    suspend fun insert(bill: Bill): Long

    @Update
    suspend fun update(bill: Bill)

    @Delete
    suspend fun delete(bill: Bill)
}
