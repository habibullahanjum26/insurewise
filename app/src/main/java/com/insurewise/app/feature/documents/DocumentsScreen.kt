package com.insurewise.app.feature.documents

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.insurewise.app.core.design.DisclaimerBanner
import com.insurewise.app.core.design.EmptyStatePanel
import com.insurewise.app.core.design.InsureWiseCard
import com.insurewise.app.core.design.SemanticTone
import com.insurewise.app.core.design.StatusBadge
import com.insurewise.app.domain.model.DocumentRecord
import com.insurewise.app.domain.model.DocumentType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentsScreen(
    onBack: () -> Unit,
    viewModel: DocumentsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingDoc by remember { mutableStateOf<DocumentRecord?>(null) }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Document Organizer") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("documents_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = viewModel::exportDocumentsInventoryPdf,
                        modifier = Modifier.testTag("documents_export_pdf")
                    ) {
                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = "Export PDF inventory")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    DisclaimerBanner(
                        text = "Local encrypted vault only — documents are never uploaded anywhere without your action. Common local docs: ${state.localDocTerms.joinToString(", ")}.",
                        tone = SemanticTone.INFO
                    )
                }

                state.statusMessage?.let { msg ->
                    item { DisclaimerBanner(text = msg, tone = SemanticTone.SUCCESS) }
                }

                item {
                    Button(
                        onClick = {
                            editingDoc = null
                            showAddDialog = true
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("documents_add_button")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Policy Document")
                    }
                }

                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = state.selectedTypeFilter == null,
                            onClick = { viewModel.setFilter(null) },
                            label = { Text("All (${state.documents.size})") }
                        )
                        DocumentType.entries.forEach { type ->
                            FilterChip(
                                selected = state.selectedTypeFilter == type,
                                onClick = { viewModel.setFilter(type) },
                                label = { Text(type.label) }
                            )
                        }
                    }
                }

                if (state.filteredDocuments.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Outlined.Description,
                            title = "No Documents Stored",
                            description = "Save your Policy Schedule, Renewal Notice, Payment Receipts, and Claim Correspondence locally for offline access."
                        )
                    }
                } else {
                    items(state.filteredDocuments, key = { it.id }, contentType = { "document" }) { doc ->
                        InsureWiseCard(
                            onClick = {
                                editingDoc = doc
                                showAddDialog = true
                            },
                            modifier = Modifier.testTag("document_card_${doc.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    StatusBadge(doc.type.label, SemanticTone.INFO)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(doc.title, style = MaterialTheme.typography.titleMedium)
                                    if (doc.insurerName.isNotBlank()) {
                                        Text(doc.insurerName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (doc.policyNumber.isNotBlank()) {
                                        Text("Ref: ${doc.policyNumber}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    doc.expiryDateMillis?.let { exp ->
                                        Text(
                                            text = "Expires: ${dateFormat.format(Date(exp))}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (doc.attachmentName.isNotBlank()) {
                                        Text("Attachment: ${doc.attachmentName}", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                IconButton(onClick = { viewModel.deleteDocument(doc) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete document")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        DocumentEditorDialog(
            initial = editingDoc,
            onDismiss = { showAddDialog = false },
            onSave = { doc ->
                viewModel.saveDocument(doc) { showAddDialog = false }
            }
        )
    }
}

@Composable
private fun DocumentEditorDialog(
    initial: DocumentRecord?,
    onDismiss: () -> Unit,
    onSave: (DocumentRecord) -> Unit
) {
    var type by remember { mutableStateOf(initial?.type ?: DocumentType.POLICY) }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var insurer by remember { mutableStateOf(initial?.insurerName ?: "") }
    var policyNum by remember { mutableStateOf(initial?.policyNumber ?: "") }
    var daysUntilExpiry by remember {
        val diffDays = initial?.expiryDateMillis?.let {
            ((it - System.currentTimeMillis()) / TimeUnit.DAYS.toMillis(1)).coerceAtLeast(1)
        }
        mutableStateOf(diffDays?.toString() ?: "")
    }
    var reminderEnabled by remember { mutableStateOf(initial?.reminderEnabled ?: false) }
    var attachmentUri by remember { mutableStateOf(initial?.attachmentUri ?: "") }
    var attachmentName by remember { mutableStateOf(initial?.attachmentName ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            attachmentUri = uri.toString()
            attachmentName = uri.lastPathSegment ?: "Attached document"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Document" else "Edit Document") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DocumentType.entries.forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text(t.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Document Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("doc_title_input")
                )
                OutlinedTextField(
                    value = insurer,
                    onValueChange = { insurer = it },
                    label = { Text("Insurer Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = policyNum,
                    onValueChange = { policyNum = it },
                    label = { Text("Policy Number (encrypted locally)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = daysUntilExpiry,
                    onValueChange = { daysUntilExpiry = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Days until expiry (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Set expiry reminder (14d prior)", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                }
                OutlinedButton(
                    onClick = { filePicker.launch(arrayOf("application/pdf", "image/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (attachmentName.isBlank()) "Attach File (PDF / Image)" else attachmentName)
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Private Notes") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val expiry = daysUntilExpiry.toLongOrNull()?.let {
                        System.currentTimeMillis() + TimeUnit.DAYS.toMillis(it)
                    }
                    onSave(
                        DocumentRecord(
                            id = initial?.id ?: 0L,
                            type = type,
                            title = title,
                            insurerName = insurer,
                            policyNumber = policyNum,
                            issueDateMillis = initial?.issueDateMillis ?: System.currentTimeMillis(),
                            expiryDateMillis = expiry,
                            reminderEnabled = reminderEnabled,
                            reminderId = initial?.reminderId,
                            attachmentUri = attachmentUri,
                            attachmentName = attachmentName,
                            notes = notes
                        )
                    )
                },
                modifier = Modifier.testTag("doc_save_button")
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
