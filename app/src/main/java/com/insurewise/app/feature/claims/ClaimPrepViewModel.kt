package com.insurewise.app.feature.claims

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.insurewise.app.core.common.PdfExporter
import com.insurewise.app.domain.model.ClaimDraft
import com.insurewise.app.domain.model.ClaimStatus
import com.insurewise.app.domain.repository.ClaimRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ClaimPrepUiState(
    val claims: List<ClaimDraft> = emptyList(),
    val activeDraft: ClaimDraft = ClaimDraft(),
    val statusMessage: String? = null
)

@HiltViewModel
class ClaimPrepViewModel @Inject constructor(
    private val claimRepository: ClaimRepository,
    private val pdfExporter: PdfExporter,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val activeDraft = MutableStateFlow(ClaimDraft())
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ClaimPrepUiState> = combine(
        claimRepository.observeClaims(),
        activeDraft,
        statusMessage
    ) { claims, draft, msg ->
        ClaimPrepUiState(
            claims = claims,
            activeDraft = draft,
            statusMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ClaimPrepUiState()
    )

    fun startNewClaim() {
        activeDraft.value = ClaimDraft(
            title = "Incident Draft",
            currentStepIndex = 0
        )
    }

    fun loadClaim(claimId: Long) {
        viewModelScope.launch {
            val loaded = claimRepository.getClaim(claimId)
            if (loaded != null) {
                activeDraft.value = loaded
            }
        }
    }

    fun updateDraft(transform: (ClaimDraft) -> ClaimDraft) {
        activeDraft.value = transform(activeDraft.value)
    }

    fun setStep(stepIndex: Int) {
        activeDraft.value = activeDraft.value.copy(currentStepIndex = stepIndex.coerceIn(0, 5))
    }

    fun saveDraft(markReady: Boolean = false) {
        viewModelScope.launch {
            val current = activeDraft.value
            val toSave = current.copy(
                status = if (markReady) ClaimStatus.READY else current.status,
                updatedAtMillis = System.currentTimeMillis()
            )
            val savedId = claimRepository.saveClaim(toSave)
            activeDraft.value = toSave.copy(id = savedId)
            statusMessage.value = if (markReady) {
                "Claim preparation summary marked ready locally."
            } else {
                "Progress saved locally on your device."
            }
        }
    }

    fun exportCurrentClaimPdf() {
        viewModelScope.launch {
            val draft = activeDraft.value
            val id = claimRepository.saveClaim(draft)
            val updated = draft.copy(id = id)
            activeDraft.value = updated
            pdfExporter.exportClaimSummaryPdf(updated)
                .onSuccess { file ->
                    val intent = pdfExporter.createShareIntent(file, "Export Claim Preparation PDF")
                    context.startActivity(intent)
                    statusMessage.value = "PDF summary ready to save or share."
                }
                .onFailure {
                    statusMessage.value = "Unable to generate PDF on this device."
                }
        }
    }

    fun deleteClaim(id: Long) {
        viewModelScope.launch {
            claimRepository.deleteClaim(id)
            if (activeDraft.value.id == id) {
                activeDraft.value = ClaimDraft()
            }
            statusMessage.value = "Claim draft deleted."
        }
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }
}
