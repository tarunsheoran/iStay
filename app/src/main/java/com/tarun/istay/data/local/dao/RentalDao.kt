package com.tarun.istay.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.tarun.istay.data.local.entity.Rental
import kotlinx.coroutines.flow.Flow

/**
 * DAO = Data Access Object: the list of database operations for one table.
 * Room writes the actual SQL code for us at compile time (via KSP).
 *
 * Functions returning Flow are "live": the UI updates automatically
 * whenever the data changes. `suspend` functions run once, off the main thread.
 */
@Dao
interface RentalDao {

    @Query("SELECT * FROM rentals WHERE isActive = 1 ORDER BY id DESC LIMIT 1")
    fun observeActiveRental(): Flow<Rental?>

    @Query("SELECT * FROM rentals ORDER BY agreementStart DESC")
    fun observeAllRentals(): Flow<List<Rental>>

    @Query("SELECT * FROM rentals WHERE id = :id")
    suspend fun getById(id: Long): Rental?

    @Insert
    suspend fun insert(rental: Rental): Long

    @Update
    suspend fun update(rental: Rental)

    @Delete
    suspend fun delete(rental: Rental)
}
