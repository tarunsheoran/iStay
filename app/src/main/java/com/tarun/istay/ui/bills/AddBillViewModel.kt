package com.tarun.istay.ui.bills

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.tarun.istay.data.repository.BillRepository
import com.tarun.istay.ui.navigation.AddBill
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddBillUiState(
    val form: BillForm = BillForm(),
    val errors: Map<BillField, String> = emptyMap(),
    val isSaving: Boolean = false,
    val saved: Boolean = false
)

@HiltViewModel
class AddBillViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val billRepository: BillRepository
) : ViewModel() {

    private val rentalId: Long = savedStateHandle.toRoute<AddBill>().rentalId

    private val _uiState = MutableStateFlow(AddBillUiState())
    val uiState: StateFlow<AddBillUiState> = _uiState.asStateFlow()

    fun onFormChange(form: BillForm) {
        _uiState.update { state ->
            val errors = if (state.errors.isEmpty()) emptyMap() else BillFormValidator.validate(form)
            state.copy(form = form, errors = errors)
        }
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving) return

        val errors = BillFormValidator.validate(state.form)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            billRepository.addBill(state.form.toBill(rentalId))
            _uiState.update { it.copy(isSaving = false, saved = true) }
        }
    }
}
