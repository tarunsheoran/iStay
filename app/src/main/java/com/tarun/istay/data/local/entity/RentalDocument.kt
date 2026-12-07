package com.tarun.istay.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

enum class DocumentType { AGREEMENT, ID_PROOF, MOVE_IN_PHOTO, OTHER }

/**
 * A saved file (rent agreement PDF, ID proof, move-in photo).
 * We store only the file's location (URI), not the file itself, which keeps
 * the database small and fast.
 */
@Entity(
    tableName = "documents",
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
data class RentalDocument(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rentalId: Long,
    val type: DocumentType,
    val title: String,
    val fileUri: String,
    val addedOn: LocalDate = LocalDate.now()
)
