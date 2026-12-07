package com.tarun.istay.data.repository

import com.tarun.istay.data.local.dao.DocumentDao
import com.tarun.istay.data.local.dao.RentalDao
import com.tarun.istay.data.local.entity.Rental
import com.tarun.istay.data.local.entity.RentalDocument
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The Repository is the ONLY place ViewModels get data from.
 * Today it reads from Room; in v2 it could also sync with Firebase, and
 * no ViewModel or screen would need to change.
 */
@Singleton
class RentalRepository @Inject constructor(
    private val rentalDao: RentalDao,
    private val documentDao: DocumentDao
) {
    fun observeActiveRental(): Flow<Rental?> = rentalDao.observeActiveRental()

    fun observeAllRentals(): Flow<List<Rental>> = rentalDao.observeAllRentals()

    suspend fun getRental(id: Long): Rental? = rentalDao.getById(id)

    suspend fun addRental(rental: Rental): Long = rentalDao.insert(rental)

    suspend fun updateRental(rental: Rental) = rentalDao.update(rental)

    /** Moving out: keep the history, just mark the rental inactive. */
    suspend fun endRental(rental: Rental) = rentalDao.update(rental.copy(isActive = false))

    fun observeDocuments(rentalId: Long): Flow<List<RentalDocument>> =
        documentDao.observeDocuments(rentalId)

    suspend fun addDocument(document: RentalDocument): Long = documentDao.insert(document)

    suspend fun deleteDocument(document: RentalDocument) = documentDao.delete(document)
}
