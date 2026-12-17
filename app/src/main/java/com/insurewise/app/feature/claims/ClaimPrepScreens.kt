package com.insurewise.app.feature.claims

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.insurewise.app.core.design.DisclaimerBanner
import com.insurewise.app.core.design.EmptyStatePanel
import com.insurewise.app.core.design.InsureWiseCard
import com.insurewise.app.core.design.SemanticTone
import com.insurewise.app.core.design.StatusBadge
import com.insurewise.app.domain.model.ClaimStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClaimsListScreen(
    onBack: () -> Unit,
    onOpenWizard: (Long?) -> Unit,
    viewModel: ClaimPrepViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Claim Preparation") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("claims_list_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                        text = "Organizational checklist & PDF summary only. InsureWise never submits claims to insurers. Always report directly via your insurer's official channel.",
                        tone = SemanticTone.WARNING
                    )
                }

                item {
                    Button(
                        onClick = {
                            viewModel.startNewClaim()
                            onOpenWizard(null)
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("claims_new_button")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start New Claim Preparation")
                    }
                }

                if (state.claims.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Outlined.ReportProblem,
                            title = "No Saved Claim Checklists",
                            description = "Prepare accident facts, scene photos, witness details, and police references calmly in one offline checklist."
                        )
                    }
                } else {
                    items(state.claims.size) { idx ->
                        val claim = state.claims[idx]
                        InsureWiseCard(
                            onClick = {
                                viewModel.loadClaim(claim.id)
                                onOpenWizard(claim.id)
                            },
                            modifier = Modifier.testTag("claim_card_${claim.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(claim.title.ifBlank { "Incident Draft" }, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Step ${claim.currentStepIndex + 1}/6 • ${claim.locationText.ifBlank { "Location not added" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusBadge(
                                    label = claim.status.label,
                                    tone = if (claim.status == ClaimStatus.READY) SemanticTone.SUCCESS else SemanticTone.INFO
                                )
                                IconButton(onClick = { viewModel.deleteClaim(claim.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete claim draft")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClaimPrepWizardScreen(
    claimId: Long?,
    onBack: () -> Unit,
    viewModel: ClaimPrepViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val draft = state.activeDraft

    LaunchedEffect(claimId) {
        if (claimId != null && claimId > 0L) {
            viewModel.loadClaim(claimId)
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val newUris = (draft.attachmentUris + uris.map { it.toString() }).distinct()
            viewModel.updateDraft { it.copy(attachmentUris = newUris, hasPhotos = true) }
        }
    }

    val stepTitles = listOf(
        "1. Roadside Safety",
        "2. Accident Info",
        "3. Description & Damage",
        "4. Scene Photos",
        "5. Witnesses & References",
        "6. Checklist & Export"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stepTitles[draft.currentStepIndex.coerceIn(0, 5)]) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("claim_wizard_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                    LinearProgressIndicator(
                        progress = { (draft.currentStepIndex + 1) / 6f },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp))
                    )
                }

                state.statusMessage?.let { msg ->
                    item { DisclaimerBanner(text = msg, tone = SemanticTone.SUCCESS) }
                }

                when (draft.currentStepIndex) {
                    0 -> item {
                        InsureWiseCard {
                            Text("Immediate Safety First", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            CheckItemRow("Checked all occupants & bystanders for injuries", draft.everyoneSafe) { v ->
                                viewModel.updateDraft { it.copy(everyoneSafe = v) }
                            }
                            CheckItemRow("Moved to a safe shoulder/area if safe & permitted", draft.movedToSafeArea) { v ->
                                viewModel.updateDraft { it.copy(movedToSafeArea = v) }
                            }
                            CheckItemRow("Contacted emergency or police services if required", draft.emergencyServicesContacted) { v ->
                                viewModel.updateDraft { it.copy(emergencyServicesContacted = v) }
                            }
                        }
                    }

                    1 -> item {
                        InsureWiseCard {
                            OutlinedTextField(
                                value = draft.title,
                                onValueChange = { v -> viewModel.updateDraft { it.copy(title = v) } },
                                label = { Text("Incident Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("claim_title_input")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = draft.incidentDateText,
                                onValueChange = { v -> viewModel.updateDraft { it.copy(incidentDateText = v) } },
                                label = { Text("Date & Time") },
                                placeholder = { Text("e.g., 2026-12-07 14:30") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = draft.locationText,
                                onValueChange = { v -> viewModel.updateDraft { it.copy(locationText = v) } },
                                label = { Text("Location / Intersection") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = draft.vehiclesInvolved,
                                onValueChange = { v -> viewModel.updateDraft { it.copy(vehiclesInvolved = v) } },
                                label = { Text("Vehicles & Plates Involved") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    2 -> item {
                        InsureWiseCard {
                            OutlinedTextField(
                                value = draft.description,
                                onValueChange = { v -> viewModel.updateDraft { it.copy(description = v) } },
                                label = { Text("Factual Description (stored encrypted locally)") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = draft.damageSummary,
                                onValueChange = { v -> viewModel.updateDraft { it.copy(damageSummary = v) } },
                                label = { Text("Visible Damage Summary") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    3 -> item {
                        InsureWiseCard {
                            Text("Evidence & Damage Photos", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Include wide shots of lanes/signage plus close-ups of each vehicle corner. Selected via Android Photo Picker (no broad storage permission needed).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.fillMaxWidth().testTag("claim_pick_photos_button")
                            ) {
                                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Attach Photos (${draft.attachmentUris.size} attached)")
                            }
                        }
                    }

                    4 -> item {
                        InsureWiseCard {
                            OutlinedTextField(
                                value = draft.witnesses,
                                onValueChange = { v -> viewModel.updateDraft { it.copy(witnesses = v) } },
                                label = { Text("Witness Names & Contacts") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = draft.policeReportRef,
                                onValueChange = { v -> viewModel.updateDraft { it.copy(policeReportRef = v) } },
                                label = { Text("Police / Official Report Reference") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = draft.insurerContact,
                                onValueChange = { v -> viewModel.updateDraft { it.copy(insurerContact = v) } },
                                label = { Text("Insurer Claims Line / Reference") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    else -> item {
                        InsureWiseCard {
                            Text("Document Checklist & Summary", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            CheckItemRow("Copy of Policy / Certificate ready", draft.hasPolicyCopy) { v ->
                                viewModel.updateDraft { it.copy(hasPolicyCopy = v) }
                            }
                            CheckItemRow("Scene & vehicle damage photos captured", draft.hasPhotos) { v ->
                                viewModel.updateDraft { it.copy(hasPhotos = v) }
                            }
                            CheckItemRow("Police / incident report reference recorded", draft.hasPoliceReport) { v ->
                                viewModel.updateDraft { it.copy(hasPoliceReport = v) }
                            }
                            CheckItemRow("Independent repair estimate obtained", draft.hasRepairEstimate) { v ->
                                viewModel.updateDraft { it.copy(hasRepairEstimate = v) }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            DisclaimerBanner(
                                text = "Reminder: InsureWise does NOT submit claims. Export this PDF for your own records and contact your insurer directly.",
                                tone = SemanticTone.WARNING
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    viewModel.saveDraft(markReady = true)
                                    viewModel.exportCurrentClaimPdf()
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("claim_export_pdf_button")
                            ) {
                                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Export Claim Summary PDF")
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (draft.currentStepIndex > 0) {
                            OutlinedButton(
                                onClick = { viewModel.setStep(draft.currentStepIndex - 1) },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Back") }
                        }
                        OutlinedButton(
                            onClick = { viewModel.saveDraft(markReady = false) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("claim_save_progress_button")
                        ) { Text("Save Draft") }
                        if (draft.currentStepIndex < 5) {
                            Button(
                                onClick = {
                                    viewModel.saveDraft(markReady = false)
                                    viewModel.setStep(draft.currentStepIndex + 1)
                                },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("claim_next_step_button")
                            ) { Text("Next") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckItemRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}
