package com.insurewise.app.feature.documents

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.insurewise.app.core.common.CountryConfigs
import com.insurewise.app.core.common.PdfExporter
import com.insurewise.app.domain.model.DocumentRecord
import com.insurewise.app.domain.model.DocumentType
import com.insurewise.app.domain.model.ReminderRecord
import com.insurewise.app.domain.model.ReminderType
import com.insurewise.app.domain.repository.DocumentRepository
import com.insurewise.app.domain.repository.ReminderRepository
import com.insurewise.app.domain.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

data class DocumentsUiState(
    val documents: List<DocumentRecord> = emptyList(),
    val selectedTypeFilter: DocumentType? = null,
    val localDocTerms: List<String> = emptyList(),
    val statusMessage: String? = null
) {
    val filteredDocuments: List<DocumentRecord>
        get() = if (selectedTypeFilter == null) documents else documents.filter { it.type == selectedTypeFilter }
}

@HiltViewModel
class DocumentsViewModel @Inject constructor(
    private val documentRepository: DocumentRepository,
    private val reminderRepository: ReminderRepository,
    userProfileRepository: UserProfileRepository,
    private val pdfExporter: PdfExporter,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val filter = MutableStateFlow<DocumentType?>(null)
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DocumentsUiState> = combine(
        documentRepository.observeDocuments(),
        userProfileRepository.observeUserProfile(),
        filter,
        statusMessage
    ) { docs, profile, selectedFilter, msg ->
        val config = CountryConfigs.byCode(profile.selectedCountryCode)
        DocumentsUiState(
            documents = docs,
            selectedTypeFilter = selectedFilter,
            localDocTerms = config.documentTerms,
            statusMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DocumentsUiState()
    )

    fun setFilter(type: DocumentType?) {
        filter.value = type
    }

    fun saveDocument(record: DocumentRecord, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            if (record.title.isBlank()) {
                statusMessage.value = "Document title is required."
                return@launch
            }
            var finalRecord = record
            val docId = documentRepository.saveDocument(finalRecord)
            if (record.reminderEnabled && record.expiryDateMillis != null) {
                val triggerAt = (record.expiryDateMillis - TimeUnit.DAYS.toMillis(14))
                    .coerceAtLeast(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(5))
                val reminderId = reminderRepository.saveReminder(
                    ReminderRecord(
                        id = record.reminderId ?: 0L,
                        type = ReminderType.RENEWAL,
                        title = "Review expiring document: ${record.title}",
                        notes = "Insurer: ${record.insurerName.ifBlank { "Saved document" }}",
                        triggerAtMillis = triggerAt,
                        linkedDocumentId = docId
                    )
                )
                finalRecord = record.copy(id = docId, reminderId = reminderId)
                documentRepository.saveDocument(finalRecord)
            }
            statusMessage.value = "Document saved privately on device."
            onSaved()
        }
    }

    fun deleteDocument(doc: DocumentRecord) {
        viewModelScope.launch {
            doc.reminderId?.let { reminderRepository.deleteReminder(it) }
            documentRepository.deleteDocument(doc.id)
            statusMessage.value = "Document deleted from device."
        }
    }

    fun exportDocumentsInventoryPdf() {
        viewModelScope.launch {
            val docs = uiState.value.documents
            pdfExporter.exportDocumentsSummaryPdf(docs)
                .onSuccess { file ->
                    val intent = pdfExporter.createShareIntent(file, "Export Document Inventory PDF")
                    context.startActivity(intent)
                    statusMessage.value = "Local PDF inventory ready."
                }
                .onFailure {
                    statusMessage.value = "Could not export PDF inventory."
                }
        }
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }
}
