package com.tarun.istay.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tarun.istay.data.local.entity.Bill
import com.tarun.istay.data.local.entity.Payment
import com.tarun.istay.data.local.entity.Rental
import com.tarun.istay.data.repository.BillRepository
import com.tarun.istay.data.repository.PaymentRepository
import com.tarun.istay.data.repository.RentalRepository
import com.tarun.istay.domain.RentStatus
import com.tarun.istay.domain.RentStatusCalculator
import com.tarun.istay.util.financialYearLabel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

sealed interface DashboardUiState {
    data object Loading : DashboardUiState

    data class Ready(
        val rental: Rental,
        val status: RentStatus,
        val recentPayments: List<Payment>,
        val financialYearTotal: Long,
        val financialYearLabel: String,
        val unpaidBills: List<Bill>
    ) : DashboardUiState
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    rentalRepository: RentalRepository,
    paymentRepository: PaymentRepository,
    billRepository: BillRepository
) : ViewModel() {

    private val today = LocalDate.now()
    private val currentMonth = YearMonth.from(today)
    private val fyStart = PaymentRepository.currentFinancialYearStart(today)

    /**
     * How the data flows:
     * 1. Watch the active rental.
     * 2. flatMapLatest: once we know the rental, start watching ITS data
     *    (and switch automatically if the rental ever changes).
     * 3. combine: merge four live database queries into one UI state.
     *    Any change (e.g. a new payment) re-runs this and the screen updates.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<DashboardUiState> = rentalRepository.observeActiveRental()
        .filterNotNull()
        .flatMapLatest { rental ->
            combine(
                paymentRepository.observePaymentForMonth(rental.id, currentMonth),
                paymentRepository.observePayments(rental.id),
                paymentRepository.observeTotalForFinancialYear(rental.id, fyStart),
                billRepository.observeUnpaidBills(rental.id)
            ) { thisMonthPayment, allPayments, fyTotal, unpaidBills ->
                DashboardUiState.Ready(
                    rental = rental,
                    status = RentStatusCalculator.calculate(
                        dueDay = rental.dueDay,
                        today = today,
                        isCurrentMonthPaid = thisMonthPayment != null
                    ),
                    recentPayments = allPayments.take(3),
                    financialYearTotal = fyTotal,
                    financialYearLabel = financialYearLabel(fyStart),
                    unpaidBills = unpaidBills
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState.Loading)
}
