package com.tarun.istay.ui.rental

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.ui.components.BackButton
import com.tarun.istay.ui.components.LoadingBox
import com.tarun.istay.ui.onboarding.RentalFormFields
import com.tarun.istay.ui.onboarding.SaveButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRentalScreen(
    onDone: () -> Unit,
    viewModel: EditRentalViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) {
        if (state.saved) onDone()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Edit rental") }, navigationIcon = { BackButton(onClick = onDone) })
        }
    ) { innerPadding ->
        val form = state.form
        if (form == null) {
            LoadingBox(Modifier.padding(innerPadding))
            return@Scaffold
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
            Spacer(Modifier.height(20.dp))
            SaveButton(text = "Save changes", isSaving = state.isSaving, onClick = viewModel::save)
            Spacer(Modifier.height(24.dp))
        }
    }
}
