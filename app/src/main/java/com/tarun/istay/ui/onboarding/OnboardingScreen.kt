package com.tarun.istay.ui.onboarding

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.ui.theme.IStayTheme

/**
 * Stateful wrapper: gets the ViewModel and passes plain data down.
 * The actual UI (OnboardingContent) takes no ViewModel, so it can be previewed.
 */
@Composable
fun OnboardingScreen(
    onSaved: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Navigate once, when saving finishes.
    LaunchedEffect(state.saved) {
        if (state.saved) onSaved()
    }

    OnboardingContent(
        state = state,
        onFormChange = viewModel::onFormChange,
        onSave = viewModel::save
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingContent(
    state: OnboardingUiState,
    onFormChange: (RentalForm) -> Unit,
    onSave: () -> Unit
) {
    Scaffold(
        topBar = { LargeTopAppBar(title = { Text("Welcome to iStay") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()                       // keeps fields above the keyboard
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Text(
                "Add your rental once. iStay will track rent, remind you before it's due, " +
                    "and generate rent receipts for HRA.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            RentalFormFields(form = state.form, errors = state.errors, onFormChange = onFormChange)

            Spacer(Modifier.height(20.dp))
            SaveButton(text = "Save and continue", isSaving = state.isSaving, onClick = onSave)
            Spacer(Modifier.height(24.dp))
        }
    }
}

/** Full-width button that shows a spinner while saving. Also used by Edit rental. */
@Composable
fun SaveButton(text: String, isSaving: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !isSaving,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (isSaving) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        } else {
            Text(text)
        }
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun OnboardingPreview() {
    IStayTheme {
        OnboardingContent(state = OnboardingUiState(), onFormChange = {}, onSave = {})
    }
}
