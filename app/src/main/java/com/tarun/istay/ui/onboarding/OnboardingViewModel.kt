package com.tarun.istay.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tarun.istay.data.repository.RentalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Everything the onboarding screen needs to draw itself, in one object. */
data class OnboardingUiState(
    val form: RentalForm = RentalForm(),
    val errors: Map<FormField, String> = emptyMap(),
    val isSaving: Boolean = false,
    val saved: Boolean = false
)

/**
 * Holds the form state and survives screen rotation (an Activity doesn't).
 * The screen only SHOWS uiState and SENDS events (onFormChange, save);
 * all logic lives here. This is "unidirectional data flow".
 */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val rentalRepository: RentalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onFormChange(form: RentalForm) {
        _uiState.update { state ->
            // Errors appear only after the first Save tap; after that they
            // update live as the user fixes each field.
            val errors = if (state.errors.isEmpty()) emptyMap() else RentalFormValidator.validate(form)
            state.copy(form = form, errors = errors)
        }
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving) return   // ignore double taps

        val errors = RentalFormValidator.validate(state.form)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            rentalRepository.addRental(state.form.toRental())
            _uiState.update { it.copy(isSaving = false, saved = true) }
        }
    }
}
