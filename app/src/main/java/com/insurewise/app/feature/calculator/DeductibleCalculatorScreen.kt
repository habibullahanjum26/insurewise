package com.insurewise.app.feature.calculator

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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.insurewise.app.core.common.CountryConfigs
import com.insurewise.app.core.design.DisclaimerBanner
import com.insurewise.app.core.design.InsureWiseCard
import com.insurewise.app.core.design.SectionHeader
import com.insurewise.app.core.design.SemanticTone
import com.insurewise.app.domain.model.DeductibleCalculationInput

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeductibleCalculatorScreen(
    onBack: () -> Unit,
    viewModel: CalculatorViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var label by remember { mutableStateOf("") }
    var repairCost by remember { mutableStateOf("3200") }
    var coverageLimit by remember { mutableStateOf("25000") }
    var deductible by remember { mutableStateOf("500") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${state.deductibleTerm.split(" ").first()} Calculator") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("deductible_calc_back")) {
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
                        text = "Educational payout simulation: real claim payouts depend on your policy wording, exclusions, depreciation, and local claim rules.",
                        tone = SemanticTone.WARNING
                    )
                }

                item {
                    InsureWiseCard {
                        Text("Worked Examples", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    label = "Minor Scratch"
                                    repairCost = "420"
                                    coverageLimit = "20000"
                                    deductible = "500"
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Below Ded.") }
                            OutlinedButton(
                                onClick = {
                                    label = "Moderate Crash"
                                    repairCost = "3200"
                                    coverageLimit = "25000"
                                    deductible = "500"
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Standard") }
                            OutlinedButton(
                                onClick = {
                                    label = "Over Limit"
                                    repairCost = "18000"
                                    coverageLimit = "15000"
                                    deductible = "1000"
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Cap Hit") }
                        }
                    }
                }

                item {
                    InsureWiseCard {
                        OutlinedTextField(
                            value = label,
                            onValueChange = { label = it },
                            label = { Text("Scenario Name (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = repairCost,
                            onValueChange = { repairCost = it },
                            label = { Text("Total Repair Cost (${state.currencySymbol.trim()})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("deductible_repair_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = coverageLimit,
                            onValueChange = { coverageLimit = it },
                            label = { Text("Coverage Limit (${state.currencySymbol.trim()})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("deductible_limit_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = deductible,
                            onValueChange = { deductible = it },
                            label = { Text("${state.deductibleTerm} (${state.currencySymbol.trim()})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("deductible_amount_input")
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        state.deductibleError?.let { err ->
                            Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        Button(
                            onClick = {
                                viewModel.calculateDeductible(
                                    DeductibleCalculationInput(
                                        label = label.ifBlank { "Claim Simulation" },
                                        repairCost = repairCost.toDoubleOrNull() ?: -1.0,
                                        coverageLimit = coverageLimit.toDoubleOrNull() ?: -1.0,
                                        deductibleAmount = deductible.toDoubleOrNull() ?: -1.0,
                                        currencySymbol = state.currencySymbol
                                    ),
                                    saveToHistory = true
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("deductible_calculate_button")
                        ) {
                            Text("Calculate Payout Split")
                        }
                    }
                }

                state.deductibleResult?.let { res ->
                    item {
                        val sym = res.input.currencySymbol
                        InsureWiseCard(modifier = Modifier.testTag("deductible_result_card")) {
                            Text("Estimated Split", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            SplitRow("Eligible Loss = min(repair, limit)", CountryConfigs.formatMoney(res.eligibleAmount, sym))
                            SplitRow("Estimated Insurer Payment", CountryConfigs.formatMoney(res.insurerPayment, sym))
                            SplitRow("Your Out-of-Pocket Share", CountryConfigs.formatMoney(res.customerPayment, sym))
                            if (res.uncoveredAboveLimit > 0.0) {
                                SplitRow("Uncovered Above Limit", CountryConfigs.formatMoney(res.uncoveredAboveLimit, sym))
                            }
                        }
                    }
                }

                if (state.deductibleHistory.isNotEmpty()) {
                    item { SectionHeader(title = "Saved Simulations") }
                    items(state.deductibleHistory.size) { idx ->
                        val item = state.deductibleHistory[idx]
                        InsureWiseCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.input.label.ifBlank { "Simulation" }, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Insurer: ${CountryConfigs.formatMoney(item.insurerPayment, item.input.currencySymbol)} • You: ${CountryConfigs.formatMoney(item.customerPayment, item.input.currencySymbol)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteDeductibleHistoryItem(item.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete simulation")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SplitRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
    }
}
