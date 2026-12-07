package com.tarun.istay.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.tarun.istay.data.local.entity.RentalDocument
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {

    @Query("SELECT * FROM documents WHERE rentalId = :rentalId ORDER BY addedOn DESC")
    fun observeDocuments(rentalId: Long): Flow<List<RentalDocument>>

    @Insert
    suspend fun insert(document: RentalDocument): Long

    @Delete
    suspend fun delete(document: RentalDocument)
}
