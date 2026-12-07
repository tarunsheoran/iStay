package com.tarun.istay.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.tarun.istay.data.repository.BillRepository
import com.tarun.istay.data.repository.PaymentRepository
import com.tarun.istay.data.repository.RentalRepository
import com.tarun.istay.domain.ReminderPlanner
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.YearMonth

/**
 * Runs in the background once a day (scheduled by ReminderScheduler), even if
 * the app is closed. WorkManager guarantees it runs eventually, even after a
 * phone restart, while respecting battery-saving rules.
 *
 * @HiltWorker + @AssistedInject: Android creates the Worker, so Hilt can't use
 * a normal constructor. "Assisted" means WorkManager supplies context/params
 * and Hilt supplies the repositories.
 */
@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val rentalRepository: RentalRepository,
    private val paymentRepository: PaymentRepository,
    private val billRepository: BillRepository,
    private val notifier: ReminderNotifier
) : CoroutineWorker(context, params) {

    companion object {
        const val KEY_FORCE = "force"     // true = "Send test reminder" button
    }

    override suspend fun doWork(): Result {
        // first() reads the current value once; a worker doesn't need live updates.
        val rental = rentalRepository.observeActiveRental().first() ?: return Result.success()
        val today = LocalDate.now()
        val isPaid = paymentRepository.observePaymentForMonth(rental.id, YearMonth.from(today)).first() != null

        val reminders = if (inputData.getBoolean(KEY_FORCE, false)) {
            listOf(ReminderPlanner.statusSummary(rental, today, isPaid))
        } else {
            val unpaidBills = billRepository.observeUnpaidBills(rental.id).first()
            ReminderPlanner.plan(rental, today, isPaid, unpaidBills)
        }

        reminders.forEach(notifier::show)
        return Result.success()
    }
}
