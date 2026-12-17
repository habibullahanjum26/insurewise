package com.insurewise.app.feature.comparison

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.insurewise.app.core.common.CountryConfigs
import com.insurewise.app.core.design.DisclaimerBanner
import com.insurewise.app.core.design.EmptyStatePanel
import com.insurewise.app.core.design.InsureWiseCard
import com.insurewise.app.core.design.SectionHeader
import com.insurewise.app.core.design.SemanticTone
import com.insurewise.app.core.design.StatusBadge
import com.insurewise.app.domain.model.ComparisonWeights
import kotlin.math.roundToInt

@Composable
fun ComparisonScreen(
    onAddPolicy: () -> Unit,
    onEditPolicy: (Long) -> Unit,
    viewModel: ComparisonViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showSaveDialog by remember { mutableStateOf(false) }
    var saveTitle by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Policy Comparison", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "Side-by-side differences, missing info & trade-offs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onAddPolicy,
                        modifier = Modifier.testTag("compare_add_policy_button")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Quote")
                    }
                }
            }

            state.statusMessage?.let { msg ->
                item {
                    DisclaimerBanner(text = msg, tone = SemanticTone.SUCCESS)
                }
            }

            if (state.policies.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Outlined.Balance,
                        title = "Enter Quotes to Compare",
                        description = "Add 2 or more car insurance quotes manually to spot coverage gaps, exclusions, and real trade-offs—or load sample quotes to explore.",
                        action = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onAddPolicy,
                                    modifier = Modifier.testTag("compare_empty_add_button")
                                ) {
                                    Text("Enter First Policy Quote")
                                }
                                OutlinedButton(
                                    onClick = viewModel::addSamplePoliciesForExploration,
                                    modifier = Modifier.testTag("compare_load_samples_button")
                                ) {
                                    Text("Load 2 Example Quotes")
                                }
                            }
                        }
                    )
                }
            } else {
                // Policy Selection List
                item {
                    SectionHeader(
                        title = "Saved Policies (${state.policies.size})",
                        subtitle = "Select 2 or more policies to compare side by side"
                    )
                }

                items(state.policies, key = { it.id }, contentType = { "policy_select" }) { policy ->
                    val selected = state.selectedPolicyIds.contains(policy.id)
                    InsureWiseCard(
                        onClick = { viewModel.togglePolicySelection(policy.id) },
                        modifier = Modifier.testTag("policy_select_card_${policy.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = selected,
                                onCheckedChange = { viewModel.togglePolicySelection(policy.id) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${policy.insurerName} — ${policy.policyName}", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${CountryConfigs.formatMoney(policy.annualEquivalent, policy.currencySymbol)}/yr • Deductible: ${policy.deductibleAmount?.let { CountryConfigs.formatMoney(it, policy.currencySymbol) } ?: "Not entered"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onEditPolicy(policy.id) }) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit policy")
                            }
                            IconButton(onClick = { viewModel.deletePolicy(policy.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete policy")
                            }
                        }
                    }
                }

                // Priority Weighting Card
                item {
                    InsureWiseCard {
                        Text("Your Priority Weights", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Adjust how much each factor matters to you (1 = Low, 5 = High)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        WeightSliderRow(
                            label = "Annual Cost",
                            value = state.weights.costWeight,
                            onChange = { viewModel.updateWeights(state.weights.copy(costWeight = it)) }
                        )
                        WeightSliderRow(
                            label = "Liability Protection",
                            value = state.weights.liabilityWeight,
                            onChange = { viewModel.updateWeights(state.weights.copy(liabilityWeight = it)) }
                        )
                        WeightSliderRow(
                            label = "Lower Deductible",
                            value = state.weights.deductibleWeight,
                            onChange = { viewModel.updateWeights(state.weights.copy(deductibleWeight = it)) }
                        )
                        WeightSliderRow(
                            label = "Extra Protections",
                            value = state.weights.extrasWeight,
                            onChange = { viewModel.updateWeights(state.weights.copy(extrasWeight = it)) }
                        )
                    }
                }

                // Comparison Results
                val result = state.comparisonResult
                if (result == null) {
                    item {
                        DisclaimerBanner(
                            text = "Select at least 2 saved policies above to generate a side-by-side comparison.",
                            tone = SemanticTone.INFO
                        )
                    }
                } else {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionHeader(
                                title = "Side-by-Side Analysis",
                                subtitle = "${result.policies.size} policies compared",
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = { showSaveDialog = true },
                                modifier = Modifier.testTag("save_comparison_button")
                            ) {
                                Icon(Icons.Outlined.BookmarkAdded, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save")
                            }
                        }
                    }

                    item {
                        DisclaimerBanner(text = result.guidanceNote, tone = SemanticTone.INFO)
                    }

                    // Priority Alignment & Trade-Off Cards
                    items(result.evaluations, key = { it.policyId }, contentType = { "evaluation" }) { eval ->
                        InsureWiseCard(modifier = Modifier.testTag("evaluation_card_${eval.policyId}")) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(eval.policyTitle, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                StatusBadge(
                                    label = "Priority Fit: ${eval.weightedAlignmentScore}%",
                                    tone = if (eval.weightedAlignmentScore >= 70) SemanticTone.SUCCESS else SemanticTone.INFO
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Strengths:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            eval.strengths.forEach { s ->
                                Text("• $s", style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Trade-Offs to Weigh:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            eval.tradeOffs.forEach { t ->
                                Text("• $t", style = MaterialTheme.typography.bodySmall)
                            }
                            if (eval.missingFields.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                StatusBadge(
                                    label = "${eval.missingFields.size} Missing Detail(s)",
                                    tone = SemanticTone.WARNING
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Missing: ${eval.missingFields.joinToString(", ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Highlighted Differences Table
                    item {
                        SectionHeader(
                            title = "Highlighted Differences",
                            subtitle = "Rows where compared policies differ"
                        )
                    }

                    if (result.differences.isEmpty()) {
                        item {
                            InsureWiseCard {
                                Text(
                                    text = "All entered terms match across the selected policies. Compare exclusions and insurer service wording next.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    } else {
                        items(result.differences, key = { it.attribute }, contentType = { "difference" }) { diff ->
                            InsureWiseCard {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.AutoMirrored.Outlined.CompareArrows, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Text(diff.attribute, style = MaterialTheme.typography.titleSmall)
                                    StatusBadge("Differs", SemanticTone.WARNING)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    result.policies.forEach { policy ->
                                        Column(modifier = Modifier.width(150.dp)) {
                                            Text(
                                                text = policy.insurerName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = diff.valuesByPolicyId[policy.id] ?: "N/A",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = diff.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Exclusions to Review
                    item {
                        InsureWiseCard {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Text("Exclusions to Review", style = MaterialTheme.typography.titleMedium)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            result.policies.forEach { policy ->
                                Text(
                                    text = "${policy.insurerName} (${policy.policyName})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                val excl = result.exclusionsToReview[policy.id].orEmpty()
                                excl.forEach { item ->
                                    Text("• $item", style = MaterialTheme.typography.bodySmall)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }

                // Saved Comparisons History
                if (state.savedComparisons.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Saved Comparisons", subtitle = "Tap to reload a saved comparison")
                    }
                    items(state.savedComparisons, key = { it.id }, contentType = { "saved_comparison" }) { saved ->
                        InsureWiseCard(onClick = { viewModel.loadSavedComparison(saved) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(saved.title, style = MaterialTheme.typography.titleSmall)
                                    Text(saved.summaryNotes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { viewModel.deleteSavedComparison(saved.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete saved comparison")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Comparison") },
            text = {
                OutlinedTextField(
                    value = saveTitle,
                    onValueChange = { saveTitle = it },
                    label = { Text("Comparison label (optional)") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveCurrentComparison(saveTitle)
                    saveTitle = ""
                    showSaveDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun WeightSliderRow(
    label: String,
    value: Int,
    onChange: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text("$value / 5", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.roundToInt().coerceIn(1, 5)) },
            valueRange = 1f..5f,
            steps = 3
        )
    }
}
