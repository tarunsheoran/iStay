package com.tarun.istay.ui.rental

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tarun.istay.data.local.entity.DocumentType
import com.tarun.istay.data.local.entity.Rental
import com.tarun.istay.data.local.entity.RentalDocument
import com.tarun.istay.data.repository.RentalRepository
import com.tarun.istay.worker.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

sealed interface RentalDetailsUiState {
    data object Loading : RentalDetailsUiState

    data class Ready(
        val rental: Rental,
        val documents: List<RentalDocument>,
        val agreementDaysLeft: Long?      // null = no end date; negative = expired
    ) : RentalDetailsUiState
}

@HiltViewModel
class RentalDetailsViewModel @Inject constructor(
    private val rentalRepository: RentalRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<RentalDetailsUiState> = rentalRepository.observeActiveRental()
        .filterNotNull()
        .flatMapLatest { rental ->
            rentalRepository.observeDocuments(rental.id).map { documents ->
                RentalDetailsUiState.Ready(
                    rental = rental,
                    documents = documents,
                    agreementDaysLeft = rental.agreementEnd?.let { ChronoUnit.DAYS.between(LocalDate.now(), it) }
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RentalDetailsUiState.Loading)

    fun addDocument(fileUri: String, type: DocumentType, title: String) {
        val rental = (uiState.value as? RentalDetailsUiState.Ready)?.rental ?: return
        viewModelScope.launch {
            rentalRepository.addDocument(
                RentalDocument(rentalId = rental.id, type = type, title = title.trim(), fileUri = fileUri)
            )
        }
    }

    fun deleteDocument(document: RentalDocument) {
        viewModelScope.launch { rentalRepository.deleteDocument(document) }
    }

    /** Shows a notification with the current rent status right away (for testing and demos). */
    fun sendTestReminder() = reminderScheduler.sendTestReminder()
}
