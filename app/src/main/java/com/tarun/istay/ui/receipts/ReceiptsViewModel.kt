package com.tarun.istay.ui.receipts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tarun.istay.data.local.entity.Rental
import com.tarun.istay.data.repository.PaymentRepository
import com.tarun.istay.data.repository.RentalRepository
import com.tarun.istay.domain.ReceiptBuilder
import com.tarun.istay.domain.ReceiptEntry
import com.tarun.istay.util.ReceiptPdfGenerator
import com.tarun.istay.util.financialYearLabel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

/** State of the "make the PDF" action, kept separate from the data shown. */
data class GenerationState(
    val isGenerating: Boolean = false,
    val file: File? = null,         // set once the PDF is ready to share
    val error: String? = null
)

sealed interface ReceiptsUiState {
    data object Loading : ReceiptsUiState

    data class Ready(
        val rental: Rental,
        val fyStart: Int,
        val fyLabel: String,
        val entries: List<ReceiptEntry>,
        val generation: GenerationState
    ) : ReceiptsUiState {
        val total: Long get() = entries.sumOf { it.amount }
        val missingTenantName: Boolean get() = rental.tenantName.isNullOrBlank()
        val missingPan: Boolean get() = rental.landlordPan == null && ReceiptBuilder.isPanRequired(total)
        val canGenerate: Boolean get() = entries.isNotEmpty() && !missingTenantName && !generation.isGenerating
    }
}

@HiltViewModel
class ReceiptsViewModel @Inject constructor(
    rentalRepository: RentalRepository,
    paymentRepository: PaymentRepository,
    private val pdfGenerator: ReceiptPdfGenerator
) : ViewModel() {

    private val selectedFy = MutableStateFlow(PaymentRepository.currentFinancialYearStart())
    private val generation = MutableStateFlow(GenerationState())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val rentalWithPayments = rentalRepository.observeActiveRental()
        .filterNotNull()
        .flatMapLatest { rental -> paymentRepository.observePayments(rental.id).map { rental to it } }

    val uiState: StateFlow<ReceiptsUiState> =
        combine(rentalWithPayments, selectedFy, generation) { (rental, payments), fy, gen ->
            val (from, to) = PaymentRepository.financialYear(fy)
            ReceiptsUiState.Ready(
                rental = rental,
                fyStart = fy,
                fyLabel = financialYearLabel(fy),
                entries = ReceiptBuilder.entries(payments, from, to),
                generation = gen
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReceiptsUiState.Loading)

    fun previousYear() = changeYear(-1)
    fun nextYear() = changeYear(+1)

    private fun changeYear(delta: Int) {
        selectedFy.update { it + delta }
        generation.value = GenerationState()
    }

    fun generatePdf() {
        val state = uiState.value as? ReceiptsUiState.Ready ?: return
        if (!state.canGenerate) return

        generation.value = GenerationState(isGenerating = true)
        viewModelScope.launch {
            generation.value = try {
                // Drawing a PDF is slow work, so it runs off the main thread
                // to keep the UI smooth.
                val file = withContext(Dispatchers.IO) {
                    pdfGenerator.generate(
                        rental = state.rental,
                        tenantName = state.rental.tenantName.orEmpty(),
                        entries = state.entries,
                        fyLabel = state.fyLabel
                    )
                }
                GenerationState(file = file)
            } catch (e: Exception) {
                GenerationState(error = "Couldn't create the PDF. Please try again.")
            }
        }
    }

    /** Called after the share sheet opens, so it doesn't open again on rotation. */
    fun onShareHandled() {
        generation.update { it.copy(file = null) }
    }
}
