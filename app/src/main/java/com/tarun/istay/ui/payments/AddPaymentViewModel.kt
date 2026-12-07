package com.tarun.istay.ui.payments

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.tarun.istay.data.repository.PaymentRepository
import com.tarun.istay.data.repository.RentalRepository
import com.tarun.istay.ui.navigation.AddPayment
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class AddPaymentUiState(
    val form: PaymentForm? = null,                 // null while defaults are loading
    val errors: Map<PaymentField, String> = emptyMap(),
    val alreadyLoggedForMonth: Boolean = false,    // warn about a possible duplicate
    val isSaving: Boolean = false,
    val saved: Boolean = false
)

@HiltViewModel
class AddPaymentViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val rentalRepository: RentalRepository,
    private val paymentRepository: PaymentRepository
) : ViewModel() {

    // The rentalId passed in AddPayment(rentalId) arrives through SavedStateHandle,
    // which also survives the app being killed in the background.
    private val rentalId: Long = savedStateHandle.toRoute<AddPayment>().rentalId

    private val _uiState = MutableStateFlow(AddPaymentUiState())
    val uiState: StateFlow<AddPaymentUiState> = _uiState.asStateFlow()

    init {
        // Smart defaults so most users just tap Save:
        // amount = monthly rent; month = this month, or next month if this one is already paid.
        viewModelScope.launch {
            val rental = rentalRepository.getRental(rentalId) ?: return@launch
            val current = YearMonth.now()
            val currentPaid = paymentRepository.observePaymentForMonth(rentalId, current).first() != null
            val month = if (currentPaid) current.plusMonths(1) else current

            _uiState.update {
                it.copy(
                    form = PaymentForm(
                        month = month,
                        amount = rental.monthlyRent.toString(),
                        paidOn = LocalDate.now()
                    )
                )
            }
            checkAlreadyLogged(month)
        }
    }

    fun onFormChange(form: PaymentForm) {
        val oldMonth = _uiState.value.form?.month
        _uiState.update { state ->
            val errors = if (state.errors.isEmpty()) emptyMap() else PaymentFormValidator.validate(form)
            state.copy(form = form, errors = errors)
        }
        if (form.month != oldMonth) checkAlreadyLogged(form.month)
    }

    private fun checkAlreadyLogged(month: YearMonth) {
        viewModelScope.launch {
            val exists = paymentRepository.observePaymentForMonth(rentalId, month).first() != null
            // Only apply if the user hasn't switched to another month meanwhile.
            _uiState.update { if (it.form?.month == month) it.copy(alreadyLoggedForMonth = exists) else it }
        }
    }

    fun save() {
        val state = _uiState.value
        val form = state.form ?: return
        if (state.isSaving) return

        val errors = PaymentFormValidator.validate(form)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            paymentRepository.addPayment(form.toPayment(rentalId))
            _uiState.update { it.copy(isSaving = false, saved = true) }
        }
    }
}
