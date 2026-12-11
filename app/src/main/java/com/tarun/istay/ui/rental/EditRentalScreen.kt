package com.tarun.istay.ui.rental

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.ui.components.BackButton
import com.tarun.istay.ui.components.IStayScaffold
import com.tarun.istay.ui.components.LoadingBox
import com.tarun.istay.ui.components.PrimaryButton
import com.tarun.istay.ui.components.SuccessOverlay
import com.tarun.istay.ui.onboarding.RentalFormFields
import kotlinx.coroutines.delay

@Composable
fun EditRentalScreen(
    onDone: () -> Unit,
    viewModel: EditRentalViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(state.saved) {
        if (state.saved) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(1000)
            onDone()
        }
    }

    Box(Modifier.fillMaxSize()) {
        IStayScaffold(title = "Edit rental", navigationIcon = { BackButton(onClick = onDone) }) { innerPadding ->
            val form = state.form
            if (form == null) {
                LoadingBox(Modifier.padding(innerPadding))
                return@IStayScaffold
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                RentalFormFields(form = form, errors = state.errors, onFormChange = viewModel::onFormChange)
                Spacer(Modifier.height(24.dp))
                PrimaryButton(text = "Save changes", onClick = viewModel::save, isLoading = state.isSaving)
                Spacer(Modifier.height(32.dp))
            }
        }

        SuccessOverlay(visible = state.saved, message = "Changes saved")
    }
}
