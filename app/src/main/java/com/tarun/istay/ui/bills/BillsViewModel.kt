package com.tarun.istay.ui.bills

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tarun.istay.data.local.entity.Bill
import com.tarun.istay.data.repository.BillRepository
import com.tarun.istay.data.repository.RentalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject

sealed interface BillsUiState {
    data object Loading : BillsUiState

    data class Ready(
        val rentalId: Long,
        val monthlyRent: Long,
        val currentMonth: YearMonth,
        val unpaid: List<Bill>,
        val paid: List<Bill>,
        val currentMonthBillsTotal: Long
    ) : BillsUiState {
        /** Rent + this month's bills = what living here really costs. */
        val currentMonthHousingCost: Long get() = monthlyRent + currentMonthBillsTotal
    }
}

@HiltViewModel
class BillsViewModel @Inject constructor(
    rentalRepository: RentalRepository,
    private val billRepository: BillRepository
) : ViewModel() {

    private val currentMonth = YearMonth.now()

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<BillsUiState> = rentalRepository.observeActiveRental()
        .filterNotNull()
        .flatMapLatest { rental ->
            billRepository.observeBills(rental.id).map { bills ->
                val (paid, unpaid) = bills.partition { it.isPaid }
                BillsUiState.Ready(
                    rentalId = rental.id,
                    monthlyRent = rental.monthlyRent,
                    currentMonth = currentMonth,
                    unpaid = unpaid.sortedBy { it.dueDate ?: it.forMonth.atEndOfMonth() },
                    paid = paid,
                    currentMonthBillsTotal = bills.filter { it.forMonth == currentMonth }.sumOf { it.amount }
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BillsUiState.Loading)

    fun markPaid(bill: Bill) {
        viewModelScope.launch { billRepository.markPaid(bill) }
    }

    fun delete(bill: Bill) {
        viewModelScope.launch { billRepository.deleteBill(bill) }
    }
}
