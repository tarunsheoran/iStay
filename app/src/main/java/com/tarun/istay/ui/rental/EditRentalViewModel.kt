package com.tarun.istay.ui.rental

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.tarun.istay.data.local.entity.Rental
import com.tarun.istay.data.repository.RentalRepository
import com.tarun.istay.ui.navigation.EditRental
import com.tarun.istay.ui.onboarding.FormField
import com.tarun.istay.ui.onboarding.RentalForm
import com.tarun.istay.ui.onboarding.RentalFormValidator
import com.tarun.istay.ui.onboarding.toForm
import com.tarun.istay.ui.onboarding.toRental
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditRentalUiState(
    val form: RentalForm? = null,            // null while loading
    val errors: Map<FormField, String> = emptyMap(),
    val isSaving: Boolean = false,
    val saved: Boolean = false
)

/** Same form and validator as onboarding, but it UPDATES an existing rental. */
@HiltViewModel
class EditRentalViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val rentalRepository: RentalRepository
) : ViewModel() {

    private val rentalId: Long = savedStateHandle.toRoute<EditRental>().rentalId
    private var original: Rental? = null

    private val _uiState = MutableStateFlow(EditRentalUiState())
    val uiState: StateFlow<EditRentalUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val rental = rentalRepository.getRental(rentalId) ?: return@launch
            original = rental
            _uiState.update { it.copy(form = rental.toForm()) }
        }
    }

    fun onFormChange(form: RentalForm) {
        _uiState.update { state ->
            val errors = if (state.errors.isEmpty()) emptyMap() else RentalFormValidator.validate(form)
            state.copy(form = form, errors = errors)
        }
    }

    fun save() {
        val state = _uiState.value
        val form = state.form ?: return
        val existing = original ?: return
        if (state.isSaving) return

        val errors = RentalFormValidator.validate(form)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            // Keep the same id (so payments stay linked) and the same active flag.
            rentalRepository.updateRental(form.toRental().copy(id = existing.id, isActive = existing.isActive))
            _uiState.update { it.copy(isSaving = false, saved = true) }
        }
    }
}
