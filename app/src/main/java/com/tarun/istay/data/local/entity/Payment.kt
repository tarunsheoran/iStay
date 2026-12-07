package com.tarun.istay.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.YearMonth

enum class PaymentMode { UPI, CASH, BANK_TRANSFER, CHEQUE }

/**
 * One rent payment. `forMonth` is which month's rent this pays for, which can
 * differ from `paidOn` (e.g. December rent paid on 28 November).
 *
 * The foreign key links each payment to its rental; CASCADE means deleting a
 * rental also deletes its payments, so no orphan rows are left behind.
 */
@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = Rental::class,
            parentColumns = ["id"],
            childColumns = ["rentalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("rentalId")]   // makes "payments for this rental" queries fast
)
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rentalId: Long,
    val forMonth: YearMonth,
    val amount: Long,
    val paidOn: LocalDate,
    val mode: PaymentMode,
    val referenceNo: String? = null,      // UPI transaction ID, cheque number, etc.
    val screenshotUri: String? = null,    // proof of payment image
    val note: String? = null
)
