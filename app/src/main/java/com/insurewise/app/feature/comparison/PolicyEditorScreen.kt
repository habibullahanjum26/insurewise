package com.insurewise.app.feature.comparison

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.insurewise.app.core.design.InsureWiseCard
import com.insurewise.app.domain.model.CoverageKey
import com.insurewise.app.domain.model.PolicyCoverageItem
import com.insurewise.app.domain.model.PolicyInput

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PolicyEditorScreen(
    policyId: Long?,
    onBack: () -> Unit,
    viewModel: ComparisonViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var insurerName by remember { mutableStateOf("") }
    var policyName by remember { mutableStateOf("") }
    var premiumText by remember { mutableStateOf("") }
    var isAnnualPremium by remember { mutableStateOf(true) }
    var deductibleText by remember { mutableStateOf("") }
    var durationText by remember { mutableStateOf("12") }
    var exclusionsText by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val coverageIncluded = remember { mutableStateMapOf<CoverageKey, Boolean?>() }
    val coverageLimits = remember { mutableStateMapOf<CoverageKey, String>() }

    LaunchedEffect(policyId) {
        if (policyId != null && policyId > 0L) {
            val loaded = viewModel.loadPolicy(policyId)
            if (loaded != null) {
                insurerName = loaded.insurerName
                policyName = loaded.policyName
                premiumText = loaded.premiumAmount.toString()
                isAnnualPremium = loaded.isAnnualPremium
                deductibleText = loaded.deductibleAmount?.toString() ?: ""
                durationText = loaded.durationMonths.toString()
                exclusionsText = loaded.exclusionsText
                notesText = loaded.notes
                loaded.coverages.forEach { cov ->
                    coverageIncluded[cov.key] = cov.isIncluded
                    coverageLimits[cov.key] = cov.limitAmount?.toString() ?: ""
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (policyId == null || policyId == 0L) "Add Policy Quote" else "Edit Policy Quote") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("policy_editor_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    InsureWiseCard {
                        Text("Basic Quote Details", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = insurerName,
                            onValueChange = { insurerName = it },
                            label = { Text("Insurer Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("policy_insurer_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = policyName,
                            onValueChange = { policyName = it },
                            label = { Text("Policy / Plan Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("policy_name_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = isAnnualPremium,
                                onClick = { isAnnualPremium = true },
                                label = { Text("Annual Premium") }
                            )
                            FilterChip(
                                selected = !isAnnualPremium,
                                onClick = { isAnnualPremium = false },
                                label = { Text("Monthly Premium") }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = premiumText,
                                onValueChange = { premiumText = it },
                                label = { Text("Premium (${state.currencySymbol.trim()}) *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("policy_premium_input")
                            )
                            OutlinedTextField(
                                value = durationText,
                                onValueChange = { durationText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Term (months)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.75f).testTag("policy_duration_input")
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = deductibleText,
                            onValueChange = { deductibleText = it },
                            label = { Text("Deductible / Excess (leave blank if unknown)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("policy_deductible_input")
                        )
                    }
                }

                item {
                    Text("Coverage Lines", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Mark each item Included, Excluded, or Unknown—unconfirmed fields will be flagged in comparison.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(CoverageKey.entries.size) { idx ->
                    val key = CoverageKey.entries[idx]
                    val included = coverageIncluded[key]
                    InsureWiseCard {
                        Text(key.defaultLabel, style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = included == true,
                                onClick = { coverageIncluded[key] = true },
                                label = { Text("Included") }
                            )
                            FilterChip(
                                selected = included == false,
                                onClick = { coverageIncluded[key] = false },
                                label = { Text("Excluded") }
                            )
                            FilterChip(
                                selected = included == null,
                                onClick = { coverageIncluded[key] = null },
                                label = { Text("Unknown") }
                            )
                        }
                        if (included == true) {
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = coverageLimits[key] ?: "",
                                onValueChange = { coverageLimits[key] = it },
                                label = { Text("Coverage Limit (${state.currencySymbol.trim()}, optional)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                item {
                    InsureWiseCard {
                        OutlinedTextField(
                            value = exclusionsText,
                            onValueChange = { exclusionsText = it },
                            label = { Text("Exclusions to Watch (comma or line separated)") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("policy_exclusions_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = notesText,
                            onValueChange = { notesText = it },
                            label = { Text("Personal Notes") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (validationError != null) {
                    item {
                        Text(
                            text = validationError ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                item {
                    Button(
                        onClick = {
                            val prem = premiumText.toDoubleOrNull()
                            val dur = durationText.toIntOrNull() ?: 12
                            if (insurerName.isBlank() || policyName.isBlank()) {
                                validationError = "Please enter both Insurer Name and Policy Name."
                                return@Button
                            }
                            if (prem == null || prem < 0.0) {
                                validationError = "Please enter a valid non-negative premium amount."
                                return@Button
                            }
                            if (dur !in 1..60) {
                                validationError = "Term duration must be between 1 and 60 months."
                                return@Button
                            }
                            validationError = null
                            val policy = PolicyInput(
                                id = policyId ?: 0L,
                                insurerName = insurerName,
                                policyName = policyName,
                                premiumAmount = prem,
                                isAnnualPremium = isAnnualPremium,
                                deductibleAmount = deductibleText.toDoubleOrNull(),
                                durationMonths = dur,
                                currencySymbol = state.currencySymbol,
                                exclusionsText = exclusionsText,
                                notes = notesText,
                                coverages = CoverageKey.entries.map { key ->
                                    PolicyCoverageItem(
                                        key = key,
                                        isIncluded = coverageIncluded[key],
                                        limitAmount = coverageLimits[key]?.toDoubleOrNull()
                                    )
                                }
                            )
                            viewModel.savePolicy(policy, onSaved = onBack)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("policy_save_button")
                    ) {
                        Text("Save Policy Quote")
                    }
                }
            }
        }
    }
}
