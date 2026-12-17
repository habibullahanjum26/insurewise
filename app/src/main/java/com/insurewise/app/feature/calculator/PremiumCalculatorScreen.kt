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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.insurewise.app.domain.model.PremiumCalculationInput

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumCalculatorScreen(
    onBack: () -> Unit,
    viewModel: CalculatorViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var label by remember { mutableStateOf("") }
    var baseAmount by remember { mutableStateOf("1200") }
    var isAnnual by remember { mutableStateOf(true) }
    var durationMonths by remember { mutableStateOf("12") }
    var fees by remember { mutableStateOf("35") }
    var taxPercent by remember { mutableStateOf("8") }
    var discountPercent by remember { mutableStateOf("5") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Premium Calculator") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("premium_calc_back")) {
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
                        text = "Estimate only — not an official insurer quote. Confirm exact taxes, surcharges, and installment fees with the provider.",
                        tone = SemanticTone.WARNING
                    )
                }

                item {
                    InsureWiseCard {
                        OutlinedTextField(
                            value = label,
                            onValueChange = { label = it },
                            label = { Text("Scenario Label (optional)") },
                            placeholder = { Text("e.g., Renewal Quote A") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = isAnnual,
                                onClick = { isAnnual = true },
                                label = { Text("Annual Input") }
                            )
                            FilterChip(
                                selected = !isAnnual,
                                onClick = { isAnnual = false },
                                label = { Text("Monthly Input") }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = baseAmount,
                                onValueChange = { baseAmount = it },
                                label = { Text("Base Amount (${state.currencySymbol.trim()})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("premium_base_input")
                            )
                            OutlinedTextField(
                                value = durationMonths,
                                onValueChange = { durationMonths = it.filter { c -> c.isDigit() } },
                                label = { Text("Duration (mo)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.75f).testTag("premium_duration_input")
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = fees,
                                onValueChange = { fees = it },
                                label = { Text("Fees (${state.currencySymbol.trim()})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("premium_fees_input")
                            )
                            OutlinedTextField(
                                value = taxPercent,
                                onValueChange = { taxPercent = it },
                                label = { Text("Tax %") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("premium_tax_input")
                            )
                            OutlinedTextField(
                                value = discountPercent,
                                onValueChange = { discountPercent = it },
                                label = { Text("Discount %") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("premium_discount_input")
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        state.premiumError?.let { err ->
                            Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        Button(
                            onClick = {
                                viewModel.calculatePremium(
                                    PremiumCalculationInput(
                                        label = label.ifBlank { "Premium Estimate" },
                                        baseAmount = baseAmount.toDoubleOrNull() ?: -1.0,
                                        isAnnualInput = isAnnual,
                                        durationMonths = durationMonths.toIntOrNull() ?: 0,
                                        feesAmount = fees.toDoubleOrNull() ?: 0.0,
                                        taxPercent = taxPercent.toDoubleOrNull() ?: 0.0,
                                        discountPercent = discountPercent.toDoubleOrNull() ?: 0.0,
                                        currencySymbol = state.currencySymbol
                                    ),
                                    saveToHistory = true
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("premium_calculate_button")
                        ) {
                            Text("Calculate & Save Estimate")
                        }
                    }
                }

                state.premiumResult?.let { res ->
                    item {
                        val sym = res.input.currencySymbol
                        InsureWiseCard(modifier = Modifier.testTag("premium_result_card")) {
                            Text("Estimated Cost Breakdown", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            MetricRow("Total Cost (${res.input.durationMonths} mo)", CountryConfigs.formatMoney(res.totalCost, sym))
                            MetricRow("Monthly Equivalent", CountryConfigs.formatMoney(res.monthlyEquivalent, sym))
                            MetricRow("Annual Equivalent", CountryConfigs.formatMoney(res.annualEquivalent, sym))
                            MetricRow("Discount Applied", "-" + CountryConfigs.formatMoney(res.discountAmount, sym))
                            MetricRow("Taxes Applied", CountryConfigs.formatMoney(res.taxAmount, sym))
                        }
                    }
                }

                if (state.premiumHistory.isNotEmpty()) {
                    item { SectionHeader(title = "Saved Estimates") }
                    items(state.premiumHistory.size) { idx ->
                        val item = state.premiumHistory[idx]
                        InsureWiseCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.input.label.ifBlank { "Premium Estimate" }, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Total: ${CountryConfigs.formatMoney(item.totalCost, item.input.currencySymbol)} (${CountryConfigs.formatMoney(item.monthlyEquivalent, item.input.currencySymbol)}/mo)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { viewModel.deletePremiumHistoryItem(item.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete estimate")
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
private fun MetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
    }
}
