package com.tarun.istay.di

import android.content.Context
import androidx.room.Room
import com.tarun.istay.data.local.IStayDatabase
import com.tarun.istay.data.local.dao.BillDao
import com.tarun.istay.data.local.dao.DocumentDao
import com.tarun.istay.data.local.dao.PaymentDao
import com.tarun.istay.data.local.dao.RentalDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Tells Hilt HOW to create the database and DAOs.
 * Any class that needs a DAO just asks for it in its constructor, and Hilt
 * hands it over. That's dependency injection: classes don't build their own
 * dependencies, which makes them easy to swap out in tests.
 *
 * @Singleton = only ONE database instance exists for the whole app.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): IStayDatabase =
        Room.databaseBuilder(context, IStayDatabase::class.java, "istay.db")
            .addMigrations(IStayDatabase.MIGRATION_1_2)
            .build()

    @Provides
    fun provideRentalDao(db: IStayDatabase): RentalDao = db.rentalDao()

    @Provides
    fun providePaymentDao(db: IStayDatabase): PaymentDao = db.paymentDao()

    @Provides
    fun provideBillDao(db: IStayDatabase): BillDao = db.billDao()

    @Provides
    fun provideDocumentDao(db: IStayDatabase): DocumentDao = db.documentDao()
}
