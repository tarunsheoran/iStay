package com.tarun.istay.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * One rented home. Every payment, bill and document belongs to a Rental.
 * Keeping old rentals (isActive = false) means the user never loses history
 * when they move to a new place.
 *
 * Money is stored as Long (whole rupees), not Double, because floating-point
 * numbers can't represent money exactly (0.1 + 0.2 != 0.3).
 */
@Entity(tableName = "rentals")
data class Rental(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val address: String,
    val landlordName: String,
    val landlordPhone: String? = null,
    val landlordPan: String? = null,      // needed on HRA receipts if yearly rent > ₹1 lakh
    val monthlyRent: Long,
    val dueDay: Int,                      // day of month rent is due (1–28)
    val securityDeposit: Long = 0,
    val agreementStart: LocalDate,
    val agreementEnd: LocalDate? = null,
    val isActive: Boolean = true,
    // Added in database version 2 (see IStayDatabase.MIGRATION_1_2).
    // Nullable because rentals saved before the update don't have it yet.
    val tenantName: String? = null
)
