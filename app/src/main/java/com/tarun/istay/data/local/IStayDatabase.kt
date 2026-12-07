package com.tarun.istay.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.tarun.istay.data.local.dao.BillDao
import com.tarun.istay.data.local.dao.DocumentDao
import com.tarun.istay.data.local.dao.PaymentDao
import com.tarun.istay.data.local.dao.RentalDao
import com.tarun.istay.data.local.entity.Bill
import com.tarun.istay.data.local.entity.Payment
import com.tarun.istay.data.local.entity.Rental
import com.tarun.istay.data.local.entity.RentalDocument

/**
 * The app's single SQLite database. Lists every table (entity) and gives
 * access to each DAO.
 *
 * Version history:
 *  1 – first release
 *  2 – added rentals.tenantName (needed on rent receipts)
 */
@Database(
    entities = [Rental::class, Payment::class, Bill::class, RentalDocument::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class IStayDatabase : RoomDatabase() {
    abstract fun rentalDao(): RentalDao
    abstract fun paymentDao(): PaymentDao
    abstract fun billDao(): BillDao
    abstract fun documentDao(): DocumentDao

    companion object {
        /**
         * A migration upgrades an existing database WITHOUT deleting the user's data.
         * Without it, Room would crash on launch for anyone who had version 1 installed.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE rentals ADD COLUMN tenantName TEXT")
            }
        }
    }
}
