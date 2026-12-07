package com.tarun.istay.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.YearMonth

enum class BillType { ELECTRICITY, WATER, MAINTENANCE, INTERNET, GAS, OTHER }

/** A utility or maintenance bill, so the user sees their true monthly housing cost. */
@Entity(
    tableName = "bills",
    foreignKeys = [
        ForeignKey(
            entity = Rental::class,
            parentColumns = ["id"],
            childColumns = ["rentalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("rentalId")]
)
data class Bill(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rentalId: Long,
    val type: BillType,
    val amount: Long,
    val forMonth: YearMonth,
    val dueDate: LocalDate? = null,
    val isPaid: Boolean = false,
    val paidOn: LocalDate? = null,
    val note: String? = null
)
