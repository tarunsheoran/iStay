package com.tarun.istay

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tarun.istay.data.repository.RentalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface StartState {
    data object Loading : StartState
    data object NeedsOnboarding : StartState
    data object Ready : StartState
}

/**
 * Decides the first screen: onboarding for new users, dashboard if a rental
 * is already saved. Checked ONCE at launch with first(); after that,
 * navigation takes over.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    rentalRepository: RentalRepository
) : ViewModel() {

    private val _startState = MutableStateFlow<StartState>(StartState.Loading)
    val startState: StateFlow<StartState> = _startState.asStateFlow()

    init {
        viewModelScope.launch {
            val rental = rentalRepository.observeActiveRental().first()
            _startState.value = if (rental == null) StartState.NeedsOnboarding else StartState.Ready
        }
    }
}
