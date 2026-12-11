package com.tarun.istay.ui.rental

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.data.local.entity.DocumentType
import com.tarun.istay.data.local.entity.Rental
import com.tarun.istay.data.local.entity.RentalDocument
import com.tarun.istay.ui.components.BadgeCircle
import com.tarun.istay.ui.components.BouncyCard
import com.tarun.istay.ui.components.ChipOption
import com.tarun.istay.ui.components.ChoiceChips
import com.tarun.istay.ui.components.ConfirmDeleteDialog
import com.tarun.istay.ui.components.IStayScaffold
import com.tarun.istay.ui.components.ListGroup
import com.tarun.istay.ui.components.ListRow
import com.tarun.istay.ui.components.LoadingBox
import com.tarun.istay.ui.components.NotificationPermissionCard
import com.tarun.istay.ui.components.SectionHeader
import com.tarun.istay.ui.components.StaggeredItem
import com.tarun.istay.ui.theme.Gradients
import com.tarun.istay.util.days
import com.tarun.istay.util.formatDate
import com.tarun.istay.util.formatRupees
import com.tarun.istay.util.label
import com.tarun.istay.util.ordinal
import java.time.LocalDate
import java.time.temporal.ChronoUnit

val DocumentType.emoji: String
    get() = when (this) {
        DocumentType.AGREEMENT -> "📄"
        DocumentType.ID_PROOF -> "🪪"
        DocumentType.MOVE_IN_PHOTO -> "📷"
        DocumentType.OTHER -> "📎"
    }

private val documentOptions = DocumentType.entries.map { ChipOption(it, it.label, it.emoji) }

@Composable
fun RentalDetailsScreen(
    onEdit: (rentalId: Long) -> Unit,
    viewModel: RentalDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var pickedFileUri by rememberSaveable { mutableStateOf<String?>(null) }
    var documentToDelete by remember { mutableStateOf<RentalDocument?>(null) }

    // Android's file picker. OpenDocument + takePersistableUriPermission keeps access
    // after a restart, without needing any storage permission.
    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: SecurityException) {
                // Some providers don't allow persistent access; the file still opens this session.
            }
            pickedFileUri = uri.toString()
        }
    }

    IStayScaffold(
        title = "My rental",
        actions = {
            (state as? RentalDetailsUiState.Ready)?.let { ready ->
                IconButton(onClick = { onEdit(ready.rental.id) }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit rental")
                }
            }
        }
    ) { innerPadding ->
        when (val s = state) {
            RentalDetailsUiState.Loading -> LoadingBox(Modifier.padding(innerPadding))

            is RentalDetailsUiState.Ready -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StaggeredItem(0) { AgreementCard(rental = s.rental, daysLeft = s.agreementDaysLeft) }

                StaggeredItem(1) {
                    Column {
                        SectionHeader("Home")
                        ListGroup {
                            ListRow("Address", s.rental.address)
                            ListRow("Rent", formatRupees(s.rental.monthlyRent))
                            ListRow("Due on", "${ordinal(s.rental.dueDay)} of every month")
                            ListRow(
                                "Deposit",
                                if (s.rental.securityDeposit > 0) formatRupees(s.rental.securityDeposit) else "Not added",
                                showDivider = false
                            )
                        }
                    }
                }

                StaggeredItem(2) {
                    Column {
                        SectionHeader("People")
                        ListGroup {
                            ListRow("Tenant", s.rental.tenantName?.takeIf { it.isNotBlank() } ?: "Not added")
                            ListRow("Landlord", s.rental.landlordName)
                            ListRow("Phone", s.rental.landlordPhone ?: "Not added")
                            ListRow("Landlord PAN", s.rental.landlordPan ?: "Not added", showDivider = false)
                        }
                    }
                }

                StaggeredItem(3) {
                    Column {
                        SectionHeader("Documents") {
                            TextButton(onClick = { pickFile.launch(arrayOf("application/pdf", "image/*")) }) { Text("+ Add") }
                        }
                        if (s.documents.isEmpty()) {
                            BouncyCard(
                                onClick = { pickFile.launch(arrayOf("application/pdf", "image/*")) },
                                elevation = 4.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    BadgeCircle("📎", background = MaterialTheme.colorScheme.primaryContainer)
                                    Text(
                                        "Add your rent agreement and move-in photos. They're your proof in a deposit dispute.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(start = 14.dp)
                                    )
                                }
                            }
                        } else {
                            ListGroup {
                                s.documents.forEachIndexed { i, document ->
                                    DocumentRow(
                                        document = document,
                                        showDivider = i < s.documents.lastIndex,
                                        onOpen = { openDocument(context, document.fileUri) },
                                        onLongClick = { documentToDelete = document }
                                    )
                                }
                            }
                            Text(
                                "Tap to open · long-press to remove",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                            )
                        }
                    }
                }

                StaggeredItem(4) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader("Reminders")
                        NotificationPermissionCard()
                        ListGroup {
                            ListRow("Daily check", "Around 9 AM")
                            ListRow("Rent", "3 days, 1 day & on the due date", showDivider = false)
                        }
                        FilledTonalButton(
                            onClick = {
                                viewModel.sendTestReminder()
                                Toast.makeText(context, "Test reminder sent", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) { Text("Send a test reminder") }
                    }
                }

                Spacer(Modifier.height(32.dp))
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

private fun openDocument(context: Context, fileUri: String) {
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

/** Dark "card" for the agreement, with an animated bar showing how much of it has passed. */
@Composable
private fun AgreementCard(rental: Rental, daysLeft: Long?) {
    val end = rental.agreementEnd
    val status = when {
        daysLeft == null -> "No end date"
        daysLeft < 0 -> "Expired ${days(-daysLeft)} ago"
        daysLeft <= 30 -> "${days(daysLeft)} left · renew soon"
        else -> "${days(daysLeft)} left"
    }
    val elapsed = if (end == null) 0f else {
        val total = ChronoUnit.DAYS.between(rental.agreementStart, end).coerceAtLeast(1)
        val passed = ChronoUnit.DAYS.between(rental.agreementStart, LocalDate.now())
        (passed.toFloat() / total).coerceIn(0f, 1f)
    }
    val bar = remember { Animatable(0f) }
    LaunchedEffect(elapsed) { bar.animateTo(elapsed, tween(1100, easing = FastOutSlowInEasing)) }
    val barColor = when {
        daysLeft != null && daysLeft < 0 -> Color(0xFFFB7185)
        daysLeft != null && daysLeft <= 30 -> Color(0xFFFBBF24)
        else -> Color(0xFF5EEAD4)
    }

    BouncyCard(brush = Gradients.agreement, modifier = Modifier.fillMaxWidth()) {
        Text("RENT AGREEMENT", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
        Text(status, style = MaterialTheme.typography.headlineSmall, color = Color.White, modifier = Modifier.padding(top = 4.dp))
        if (end != null) {
            Box(
                Modifier
                    .padding(top = 16.dp, bottom = 8.dp)
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f))
            ) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(bar.value)
                        .clip(CircleShape)
                        .background(barColor)
                )
            }
        }
        Text(
            formatDate(rental.agreementStart) + (end?.let { " → ${formatDate(it)}" } ?: " onwards"),
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.padding(top = if (end == null) 8.dp else 0.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DocumentRow(document: RentalDocument, showDivider: Boolean, onOpen: () -> Unit, onLongClick: () -> Unit) {
    Column(Modifier.combinedClickable(onClick = onOpen, onLongClick = onLongClick)) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BadgeCircle(document.type.emoji, background = MaterialTheme.colorScheme.surfaceVariant, size = 40)
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            ) {
                Text(document.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${document.type.label} · added ${formatDate(document.addedOn)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(Modifier.padding(start = 70.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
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
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Add document", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ChoiceChips(options = documentOptions, selected = type, onSelect = { type = it })
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(60) },
                    label = { Text("Name (optional)") },
                    placeholder = { Text(type.label) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(type, title.ifBlank { type.label }) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
