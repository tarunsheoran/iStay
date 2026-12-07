package com.tarun.istay.ui.payments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tarun.istay.data.local.entity.Payment
import com.tarun.istay.data.repository.PaymentRepository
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
import javax.inject.Inject

sealed interface PaymentHistoryUiState {
    data object Loading : PaymentHistoryUiState
    data class Ready(val rentalId: Long, val payments: List<Payment>) : PaymentHistoryUiState
}

@HiltViewModel
class PaymentHistoryViewModel @Inject constructor(
    rentalRepository: RentalRepository,
    private val paymentRepository: PaymentRepository
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<PaymentHistoryUiState> = rentalRepository.observeActiveRental()
        .filterNotNull()
        .flatMapLatest { rental ->
            paymentRepository.observePayments(rental.id).map { PaymentHistoryUiState.Ready(rental.id, it) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PaymentHistoryUiState.Loading)

    fun delete(payment: Payment) {
        viewModelScope.launch { paymentRepository.deletePayment(payment) }
    }
}
