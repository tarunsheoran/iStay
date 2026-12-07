package com.tarun.istay.ui.rental

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.data.local.entity.DocumentType
import com.tarun.istay.data.local.entity.Rental
import com.tarun.istay.data.local.entity.RentalDocument
import com.tarun.istay.ui.components.ConfirmDeleteDialog
import com.tarun.istay.ui.components.LoadingBox
import com.tarun.istay.ui.components.NotificationPermissionCard
import com.tarun.istay.ui.components.SectionHeader
import com.tarun.istay.util.days
import com.tarun.istay.util.formatDate
import com.tarun.istay.util.formatRupees
import com.tarun.istay.util.label
import com.tarun.istay.util.ordinal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentalDetailsScreen(
    onEdit: (rentalId: Long) -> Unit,
    viewModel: RentalDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var pickedFileUri by rememberSaveable { mutableStateOf<String?>(null) }
    var documentToDelete by remember { mutableStateOf<RentalDocument?>(null) }

    // Opens Android's file picker. OpenDocument lets us keep access to the file
    // after a restart (with takePersistableUriPermission), without storage permissions.
    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: SecurityException) {
                // Some file providers don't allow persistent access; the file still opens this session.
            }
            pickedFileUri = uri.toString()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My rental") },
                actions = {
                    (state as? RentalDetailsUiState.Ready)?.let { ready ->
                        IconButton(onClick = { onEdit(ready.rental.id) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit rental")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        when (val s = state) {
            RentalDetailsUiState.Loading -> LoadingBox(Modifier.padding(innerPadding))

            is RentalDetailsUiState.Ready -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AgreementCard(rental = s.rental, daysLeft = s.agreementDaysLeft)
                HomeCard(rental = s.rental)

                SectionHeader("Documents") {
                    TextButton(onClick = { pickFile.launch(arrayOf("application/pdf", "image/*")) }) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Text("Add")
                    }
                }
                if (s.documents.isEmpty()) {
                    Text(
                        "Keep your rent agreement, ID proofs and move-in photos here. " +
                            "Move-in photos are your proof if there's a deposit dispute later.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    s.documents.forEach { document ->
                        DocumentRow(
                            document = document,
                            onOpen = { openDocument(context, document.fileUri) },
                            onDelete = { documentToDelete = document }
                        )
                    }
                }
                SectionHeader("Reminders")
                Text(
                    "iStay checks every morning around 9 AM and reminds you about rent, bills " +
                        "and agreement expiry.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                NotificationPermissionCard()
                OutlinedButton(onClick = {
                    viewModel.sendTestReminder()
                    Toast.makeText(context, "Test reminder sent", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Send a test reminder")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    pickedFileUri?.let { uri ->
        AddDocumentDialog(
            onSave = { type, title ->
                viewModel.addDocument(uri, type, title)
                pickedFileUri = null
            },
            onDismiss = { pickedFileUri = null }
        )
    }

    documentToDelete?.let { document ->
        ConfirmDeleteDialog(
            title = "Remove document?",
            message = "\"${document.title}\" will be removed from iStay. The file itself stays on your phone.",
            onConfirm = {
                viewModel.deleteDocument(document)
                documentToDelete = null
            },
            onDismiss = { documentToDelete = null }
        )
    }
}

private fun openDocument(context: android.content.Context, fileUri: String) {
    val uri = Uri.parse(fileUri)
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, context.contentResolver.getType(uri))
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No app found to open this file", Toast.LENGTH_SHORT).show()
    } catch (e: SecurityException) {
        Toast.makeText(context, "This file can't be opened anymore. Please add it again.", Toast.LENGTH_LONG).show()
    }
}

@Composable
private fun AgreementCard(rental: Rental, daysLeft: Long?) {
    val colors = MaterialTheme.colorScheme
    val (container: Color, content: Color, status: String) = when {
        daysLeft == null -> Triple(colors.surfaceVariant, colors.onSurfaceVariant, "No end date set")
        daysLeft < 0 -> Triple(colors.errorContainer, colors.onErrorContainer, "Expired ${days(-daysLeft)} ago")
        daysLeft <= 30 -> Triple(colors.tertiaryContainer, colors.onTertiaryContainer, "Expires in ${days(daysLeft)}. Time to renew")
        else -> Triple(colors.primaryContainer, colors.onPrimaryContainer, "${days(daysLeft)} left")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container, contentColor = content)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Rent agreement", style = MaterialTheme.typography.labelLarge)
            Text(status, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(
                formatDate(rental.agreementStart) + (rental.agreementEnd?.let { " – ${formatDate(it)}" } ?: " onwards"),
                style = MaterialTheme.typography.bodyMedium
            )
            if (rental.securityDeposit > 0) {
                Text("Security deposit: ${formatRupees(rental.securityDeposit)}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun HomeCard(rental: Rental) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DetailLine("Address", rental.address)
            DetailLine("Rent", "${formatRupees(rental.monthlyRent)} · due on the ${ordinal(rental.dueDay)}")
            DetailLine("Tenant", rental.tenantName?.takeIf { it.isNotBlank() } ?: "Not added")
            DetailLine("Landlord", rental.landlordName)
            rental.landlordPhone?.let { DetailLine("Landlord phone", it) }
            DetailLine("Landlord PAN", rental.landlordPan ?: "Not added")
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun DocumentRow(document: RentalDocument, onOpen: () -> Unit, onDelete: () -> Unit) {
    Card(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(document.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    "${document.type.label} · added ${formatDate(document.addedOn)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onDelete) { Text("Remove", color = MaterialTheme.colorScheme.error) }
        }
    }
}

/** After picking a file: choose what kind of document it is and give it a name. */
@Composable
private fun AddDocumentDialog(onSave: (DocumentType, String) -> Unit, onDismiss: () -> Unit) {
    var type by rememberSaveable { mutableStateOf(DocumentType.AGREEMENT) }
    var title by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add document") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DocumentType.entries.forEach { option ->
                        FilterChip(
                            selected = type == option,
                            onClick = { type = option },
                            label = { Text(option.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(60) },
                    label = { Text("Name (optional)") },
                    placeholder = { Text(type.label) },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(type, title.ifBlank { type.label }) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
