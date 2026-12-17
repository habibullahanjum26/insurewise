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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.insurewise.app.core.design.SemanticTone
import com.insurewise.app.core.design.StatusBadge
import com.insurewise.app.domain.model.BudgetInput
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetPlannerScreen(
    onBack: () -> Unit,
    viewModel: CalculatorViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var monthlyIncome by remember { mutableStateOf("") }
    var monthlyPremium by remember { mutableStateOf("120") }
    var fuelCost by remember { mutableStateOf("160") }
    var maintenanceCost by remember { mutableStateOf("75") }
    var parkingCost by remember { mutableStateOf("40") }
    var targetBudget by remember { mutableStateOf("140") }

    LaunchedEffect(state.savedBudget) {
        state.savedBudget?.let { saved ->
            monthlyIncome = saved.monthlyIncome?.toString() ?: ""
            monthlyPremium = saved.monthlyPremium.toString()
            fuelCost = saved.monthlyFuelCost.toString()
            maintenanceCost = saved.monthlyMaintenanceCost.toString()
            parkingCost = saved.monthlyParkingTollsCost.toString()
            targetBudget = saved.targetInsuranceBudget.toString()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Insurance Budget Planner") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("budget_back_button")) {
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
                        text = "Private on-device organizer. Optional income is encrypted locally and never shared. Figures show arithmetic comparisons only, not financial advice.",
                        tone = SemanticTone.INFO
                    )
                }

                item {
                    InsureWiseCard {
                        OutlinedTextField(
                            value = monthlyIncome,
                            onValueChange = { monthlyIncome = it },
                            label = { Text("Optional Monthly Income (${state.currencySymbol.trim()})") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth().testTag("budget_income_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = monthlyPremium,
                                onValueChange = { monthlyPremium = it },
                                label = { Text("Monthly Premium") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f).testTag("budget_premium_input")
                            )
                            OutlinedTextField(
                                value = targetBudget,
                                onValueChange = { targetBudget = it },
                                label = { Text("Target Ins. Budget") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f).testTag("budget_target_input")
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = fuelCost,
                                onValueChange = { fuelCost = it },
                                label = { Text("Monthly Fuel") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = maintenanceCost,
                                onValueChange = { maintenanceCost = it },
                                label = { Text("Maintenance") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = parkingCost,
                            onValueChange = { parkingCost = it },
                            label = { Text("Parking & Tolls") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        state.budgetError?.let { err ->
                            Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        Button(
                            onClick = {
                                viewModel.analyzeAndSaveBudget(
                                    BudgetInput(
                                        monthlyIncome = monthlyIncome.toDoubleOrNull(),
                                        monthlyPremium = monthlyPremium.toDoubleOrNull() ?: -1.0,
                                        monthlyFuelCost = fuelCost.toDoubleOrNull() ?: 0.0,
                                        monthlyMaintenanceCost = maintenanceCost.toDoubleOrNull() ?: 0.0,
                                        monthlyParkingTollsCost = parkingCost.toDoubleOrNull() ?: 0.0,
                                        targetInsuranceBudget = targetBudget.toDoubleOrNull() ?: 0.0,
                                        currencySymbol = state.currencySymbol
                                    ),
                                    save = true
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("budget_analyze_button")
                        ) {
                            Text("Analyze & Save Locally")
                        }
                    }
                }

                state.budgetAnalysis?.let { analysis ->
                    item {
                        val sym = analysis.input.currencySymbol
                        InsureWiseCard(modifier = Modifier.testTag("budget_result_card")) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Monthly Summary", style = MaterialTheme.typography.titleMedium)
                                StatusBadge(
                                    label = if (analysis.isWithinBudget) "Within Target" else "Over Target",
                                    tone = if (analysis.isWithinBudget) SemanticTone.SUCCESS else SemanticTone.WARNING
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            BudgetRow("Total Monthly Vehicle Cost", CountryConfigs.formatMoney(analysis.totalMonthlyVehicleCost, sym))
                            BudgetRow("Annual Insurance Spend", CountryConfigs.formatMoney(analysis.annualInsuranceCost, sym))
                            BudgetRow("Annual Total Vehicle Spend", CountryConfigs.formatMoney(analysis.annualTotalVehicleCost, sym))
                            BudgetRow(
                                "Budget Variance",
                                CountryConfigs.formatMoney(analysis.budgetVariance, sym)
                            )
                            BudgetRow(
                                "Insurance Share of Vehicle Spend",
                                String.format(Locale.US, "%.1f%%", analysis.insuranceShareOfVehicleCostPercent)
                            )
                            analysis.insuranceShareOfIncomePercent?.let { share ->
                                BudgetRow("Insurance Share of Income", String.format(Locale.US, "%.1f%%", share))
                            }
                            analysis.vehicleShareOfIncomePercent?.let { vShare ->
                                BudgetRow("Total Vehicle Share of Income", String.format(Locale.US, "%.1f%%", vShare))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
    }
}
